package net.mtrop.doom.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.InflaterInputStream;

import net.mtrop.doom.Wad;
import net.mtrop.doom.WadEntry;
import net.mtrop.doom.bsp.BSPFormat;
import net.mtrop.doom.bsp.BSPTree;
import net.mtrop.doom.bsp.DeepBSPTree;
import net.mtrop.doom.bsp.XGL2BSPTree;
import net.mtrop.doom.bsp.XGL3BSPTree;
import net.mtrop.doom.bsp.XGLNBSPTree;
import net.mtrop.doom.bsp.XNODBSPTree;
import net.mtrop.doom.bsp.data.BSPNode;
import net.mtrop.doom.bsp.data.BSPSegment;
import net.mtrop.doom.bsp.data.BSPSubsector;
import net.mtrop.doom.bsp.data.DeepBSPNode;
import net.mtrop.doom.bsp.data.DeepBSPSegment;
import net.mtrop.doom.bsp.data.DeepBSPSubsector;
import net.mtrop.doom.bsp.data.XGL2BSPSegment;
import net.mtrop.doom.bsp.data.XGL3BSPNode;
import net.mtrop.doom.bsp.data.XGLNBSPSegment;
import net.mtrop.doom.bsp.data.XNODBSPNode;
import net.mtrop.doom.bsp.data.XNODBSPSegment;
import net.mtrop.doom.bsp.data.XNODBSPSubsector;
import net.mtrop.doom.bsp.data.XNODBSPVertex;
import net.mtrop.doom.exception.MapException;
import net.mtrop.doom.map.data.DoomVertex;
import net.mtrop.doom.map.udmf.UDMFObject;
import net.mtrop.doom.map.udmf.UDMFScanner;
import net.mtrop.doom.map.udmf.UDMFScanner.ElementType;
import net.mtrop.doom.map.udmf.attributes.UDMFObjectTypes;
import net.mtrop.doom.object.BinaryObject;
import net.mtrop.doom.struct.io.IOUtils;
import net.mtrop.doom.struct.io.SerialReader;

/**
 * BSP utility methods and functions.
 * @author Matthew Tropiano
 * @since [NOW]
 */
public final class BSPUtils
{
	private static final byte[] BSPNODE_DEEP = BSPFormat.DEEP.getMagicNumberBytes();
	private static final byte[] BSPNODE_XNOD = BSPFormat.XNOD.getMagicNumberBytes();
	private static final byte[] BSPNODE_XGLN = BSPFormat.XGLN.getMagicNumberBytes();
	private static final byte[] BSPNODE_XGL2 = BSPFormat.XGL2.getMagicNumberBytes();
	private static final byte[] BSPNODE_XGL3 = BSPFormat.XGL3.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZNOD = BSPFormat.ZNOD.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZGLN = BSPFormat.ZGLN.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZGL2 = BSPFormat.ZGL2.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZGL3 = BSPFormat.ZGL3.getMagicNumberBytes();
	
	private BSPUtils() {}

	/**
	 * Figures out a map's primary BSP format by its entry listing.
	 * This will pick the dominant type - if the map contains a <code>SSECTORS</code> entry
	 * with node data, that will be preferred over the tree in <code>NODES</code>.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a {@link BSPFormat} that details the map BSP format type, or null if it cannot be figured out.
	 * @throws IOException if the Wad's data could not be read.
	 */
	public static BSPFormat getBSPFormat(Wad wad, int index) throws IOException
	{
		int count = MapUtils.getMapEntryCount(wad, index);
	
		BSPFormat out = null;
		
		for (int i = 0; i < count; i++)
		{
			WadEntry e = wad.getEntry(i + index);
			String name = e.getName();
			
			if (name.equals(MapUtils.LUMP_SEGS))
			{
				if (e.getSize() > 0)
				{
					out = BSPFormat.DOOM;
				}
			}
			else if (name.equals(MapUtils.LUMP_ZNODES))
			{
				byte[] nodes8 = wad.getContent(e.getOffset(), 8);
				byte[] nodes4 = new byte[4]; 
				System.arraycopy(nodes8, 0, nodes4, 0, 4);
				
				if (Arrays.equals(BSPNODE_DEEP, nodes8))
					return BSPFormat.DEEP;
				else if (Arrays.equals(BSPNODE_XNOD, nodes4))
					return BSPFormat.XNOD;
				else if (Arrays.equals(BSPNODE_ZNOD, nodes4))
					return BSPFormat.ZNOD;
				else if (Arrays.equals(BSPNODE_XGLN, nodes4))
					return BSPFormat.XGLN;
				else if (Arrays.equals(BSPNODE_XGL2, nodes4))
					return BSPFormat.XGL2;
				else if (Arrays.equals(BSPNODE_XGL3, nodes4))
					return BSPFormat.XGL3;
				else if (Arrays.equals(BSPNODE_ZGLN, nodes4))
					return BSPFormat.ZGLN;
				else if (Arrays.equals(BSPNODE_ZGL2, nodes4))
					return BSPFormat.ZGL2;
				else if (Arrays.equals(BSPNODE_ZGL3, nodes4))
					return BSPFormat.ZGL3;
				else
					return BSPFormat.DOOM;
			}
			else if (name.equals(MapUtils.LUMP_SSECTORS))
			{
				if (e.getSize() >= 4)
				{
					byte[] ssect4 = wad.getContent(e.getOffset(), 4);
					
					if (Arrays.equals(BSPNODE_XGLN, ssect4))
						return BSPFormat.XGLN;
					else if (Arrays.equals(BSPNODE_XGL2, ssect4))
						return BSPFormat.XGL2;
					else if (Arrays.equals(BSPNODE_XGL3, ssect4))
						return BSPFormat.XGL3;
					else if (Arrays.equals(BSPNODE_ZGLN, ssect4))
						return BSPFormat.ZGLN;
					else if (Arrays.equals(BSPNODE_ZGL2, ssect4))
						return BSPFormat.ZGL2;
					else if (Arrays.equals(BSPNODE_ZGL3, ssect4))
						return BSPFormat.ZGL3;
				}
			}
			else if (name.equals(MapUtils.LUMP_NODES))
			{
				if (e.getSize() >= 8)
				{
					byte[] nodes8 = wad.getContent(e.getOffset(), 8);
					byte[] nodes4 = new byte[4]; 
					System.arraycopy(nodes8, 0, nodes4, 0, 4);
					
					if (Arrays.equals(BSPNODE_DEEP, nodes8))
						return BSPFormat.DEEP;
					else if (Arrays.equals(BSPNODE_XNOD, nodes4))
						return BSPFormat.XNOD;
					else if (Arrays.equals(BSPNODE_ZNOD, nodes4))
						return BSPFormat.ZNOD;
					else if (Arrays.equals(BSPNODE_XGLN, nodes4))
						return BSPFormat.XGLN;
					else if (Arrays.equals(BSPNODE_XGL2, nodes4))
						return BSPFormat.XGL2;
					else if (Arrays.equals(BSPNODE_XGL3, nodes4))
						return BSPFormat.XGL3;
					else if (Arrays.equals(BSPNODE_ZGLN, nodes4))
						return BSPFormat.ZGLN;
					else if (Arrays.equals(BSPNODE_ZGL2, nodes4))
						return BSPFormat.ZGL2;
					else if (Arrays.equals(BSPNODE_ZGL3, nodes4))
						return BSPFormat.ZGL3;
				}
			}
		}
	
		return out;
	}

	/**
	 * Figures out a map's primary BSP format by its entry listing.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a {@link BSPFormat} that details the map BSP format type, or null if it cannot be figured out, nor if the header can be found.
	 * @throws IOException if the Wad's data could not be read.
	 */
	public static BSPFormat getBSPFormat(Wad wad, String headerName) throws IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			return null;
	
		return getBSPFormat(wad, index);
	}

	/**
	 * Creates a {@link BSPTree} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static BSPTree createBSPTree(Wad wad, int index) throws MapException, IOException
	{
		int count = MapUtils.getMapEntryCount(wad, index);
		
		WadEntry ssectors = null;
		WadEntry segs = null;
		WadEntry nodes = null;
		
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			if (name.equals(MapUtils.LUMP_SSECTORS))
				ssectors = entry;
			else if (name.equals(MapUtils.LUMP_SEGS))
				segs = entry;
			else if (name.equals(MapUtils.LUMP_NODES))
				nodes = entry;
		}
		
		if (segs == null)
			throw new MapException("BSP Tree information is incomplete. Missing SEGS.");
		if (ssectors == null)
			throw new MapException("BSP Tree information is incomplete. Missing SSECTORS.");
		if (nodes == null)
			throw new MapException("BSP Tree information is incomplete. Missing NODES.");
		
		BSPTree out = new BSPTree();
		out.setSegments(wad.getDataAsList(segs, BSPSegment.class, BSPSegment.LENGTH));
		out.setSubsectors(wad.getDataAsList(ssectors, BSPSubsector.class, BSPSubsector.LENGTH));
		out.setNodes(wad.getDataAsList(nodes, BSPNode.class, BSPNode.LENGTH));
		
		return out;
	}

	/**
	 * Creates a {@link BSPTree} from a starting map entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static BSPTree createBSPTree(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createBSPTree(wad, index);
	}
	
	/**
	 * Creates a {@link DeepBSPTree} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static DeepBSPTree createDeepBSPTree(Wad wad, int index) throws MapException, IOException
	{
		int count = MapUtils.getMapEntryCount(wad, index);
	
		WadEntry ssectors = null;
		WadEntry segs = null;
		WadEntry nodes = null;
		
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			if (name.equals(MapUtils.LUMP_SSECTORS))
				ssectors = entry;
			else if (name.equals(MapUtils.LUMP_SEGS))
				segs = entry;
			else if (name.equals(MapUtils.LUMP_NODES))
				nodes = entry;
		}
		
		if (segs == null)
			throw new MapException("DeepBSP Tree information is incomplete. Missing SEGS.");
		if (ssectors == null)
			throw new MapException("DeepBSP Tree information is incomplete. Missing SSECTORS.");
		if (nodes == null)
			throw new MapException("DeepBSP Tree information is incomplete. Missing NODES.");
	
		DeepBSPTree out = new DeepBSPTree();
	
		try (InputStream in = wad.getInputStream(nodes))
		{
			byte[] mnum = new byte[BSPNODE_DEEP.length];
			if (in.read(mnum) < mnum.length)
				throw new IOException("Not enough bytes for NODES - missing Deep NODES descriptor.");
			if (!Arrays.equals(mnum, BSPNODE_DEEP))
				throw new IOException("Deep NODES descriptor mismatch - not Deep NODES.");
			
			out.setNodes(Arrays.asList(BinaryObject.read(DeepBSPNode.class, in, (nodes.getSize() - BSPNODE_DEEP.length) / DeepBSPNode.LENGTH)));
		}
		
		out.setSegments(wad.getDataAsList(segs, DeepBSPSegment.class, DeepBSPSegment.LENGTH));
		out.setSubsectors(wad.getDataAsList(ssectors, DeepBSPSubsector.class, DeepBSPSubsector.LENGTH));
	
		return out;
	}

	/**
	 * Creates a {@link DeepBSPTree} from a starting map entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static DeepBSPTree createDeepBSPTree(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createDeepBSPTree(wad, index);
	}

	// Get common entry sets for X/Z* node trees.
	private static XNodeEntrySet getXNodeEntrySet(Wad wad, int index) throws MapException, IOException
	{
		int count = MapUtils.getMapEntryCount(wad, index);
	
		XNodeEntrySet out = new XNodeEntrySet();
	
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			if (name.equals(MapUtils.LUMP_SSECTORS))
				out.ssectors = entry;
			else if (name.equals(MapUtils.LUMP_SEGS))
				out.segs = entry;
			else if (name.equals(MapUtils.LUMP_NODES))
				out.nodes = entry;
			else if (name.equals(MapUtils.LUMP_ZNODES))
				out.znodes = entry;
			else if (name.equals(MapUtils.LUMP_VERTICES))
				out.vertexes = entry;
			else if (name.equals(MapUtils.LUMP_TEXTMAP))
				out.textmap = entry;
		}
		
		if (out.znodes == null)
		{
			if (out.segs == null)
				throw new MapException("XNOD BSP Tree information is incomplete. Missing SEGS.");
			if (out.ssectors == null)
				throw new MapException("XNOD BSP Tree information is incomplete. Missing SSECTORS.");
			if (out.nodes == null)
				throw new MapException("XNOD BSP Tree information is incomplete. Missing NODES/ZNODES.");
		}
	
		// Grab vertex info.
		if (out.vertexes != null)
		{
			out.doomVerts = Arrays.asList(BinaryObject.create(DoomVertex.class, wad.getData(out.vertexes), out.vertexes.getSize() / DoomVertex.LENGTH));
		}
		else if (out.textmap != null)
		{
			out.udmfVerts = new ArrayList<>(512);
			
			UDMFScanner udmfScanner = UDMFScanner.createScanner(wad.getInputStream(out.textmap));
			while (udmfScanner.hasNext())
			{
				UDMFScanner.Element elem = udmfScanner.next();
				if (elem.isType(ElementType.OBJECT) && elem.hasName(UDMFObjectTypes.TYPE_VERTEX))
				{
					out.udmfVerts.add(elem.getUDMFObject());
				}
			}
		}
		else
		{
			throw new MapException("XNOD BSP Tree information requires vertices. Missing VERTEXES or TEXTMAP.");
		}
		
		return out;
	}

	private static InputStream pickNodeData(Wad wad, WadEntry entry, byte[] sig, byte[] compressedSig) throws MapException, IOException
	{
		ByteArrayOutputStream outStream = new ByteArrayOutputStream(16384);
		
		try (InputStream in = wad.getInputStream(entry)) 
		{
			byte[] mnum = new byte[4];
			if (in.read(mnum) < mnum.length)
				throw new IOException("Not enough bytes - missing NODES descriptor.");
			
			if (Arrays.equals(mnum, compressedSig)) // if compressed
			{
				// must decompress fully - a stream wrap does not work, here
				try (InputStream inflater = new InflaterInputStream(in))
				{
					IOUtils.relay(inflater, outStream);
				}
			}
			else if (Arrays.equals(mnum, sig))
			{
				IOUtils.relay(in, outStream);
			}
			else
			{
				String name = new String(sig, StandardCharsets.US_ASCII);
				throw new IOException(name + " NODES descriptor mismatch - not " + name);
			}
		}
		
		return new ByteArrayInputStream(outStream.toByteArray());
	}

	/**
	 * Creates a {@link XNODBSPTree} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a XNODBSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XNODBSPTree createXNODBSPTree(Wad wad, int index) throws MapException, IOException
	{
		XNodeEntrySet entrySet = getXNodeEntrySet(wad, index);
		
		XNODBSPTree out = new XNODBSPTree();
		
		InputStream in = null;
	
		try {
			
			in = pickNodeData(wad, entrySet.znodes != null ? entrySet.znodes : entrySet.nodes, BSPNODE_XNOD, BSPNODE_ZNOD);
			
			SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
			int oldVerts = sr.readInt(in);
			int newVerts = sr.readInt(in);
			
			for (int i = 0; i < oldVerts; i++)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				if (entrySet.doomVerts != null)
				{
					v.setXFixed(entrySet.doomVerts.get(i).getX() << 16);
					v.setYFixed(entrySet.doomVerts.get(i).getY() << 16);
				}
				else
				{
					v.setX(entrySet.udmfVerts.get(i).getFloat("x"));
					v.setY(entrySet.udmfVerts.get(i).getFloat("y"));
				}
				out.addVertex(v);
			}
	
			while (newVerts-- > 0)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				v.readBytes(in);
				out.addVertex(v);
			}
			
			int ssects = sr.readInt(in);
			while (ssects-- > 0)
			{
				XNODBSPSubsector s = new XNODBSPSubsector();
				s.readBytes(in);
				out.addSubsector(s);
			}
			
			int segments = sr.readInt(in);
			while (segments-- > 0)
			{
				XNODBSPSegment s = new XNODBSPSegment();
				s.readBytes(in);
				out.addSegment(s);
			}
	
			int nodeCount = sr.readInt(in);
			while (nodeCount-- > 0)
			{
				XNODBSPNode n = new XNODBSPNode();
				n.readBytes(in);
				out.addNode(n);
			}
	
		} finally {
			IOUtils.close(in);
		}
		
		return out;
	}

	/**
	 * Creates a {@link XNODBSPTree} from a starting map entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a XNODBSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XNODBSPTree createXNODBSPTree(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createXNODBSPTree(wad, index);
	}

	/**
	 * Creates a {@link XGLNBSPTree} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a XGLNBSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XGLNBSPTree createXGLNBSPTree(Wad wad, int index) throws MapException, IOException
	{
		XNodeEntrySet entrySet = getXNodeEntrySet(wad, index);
		
		XGLNBSPTree out = new XGLNBSPTree();
		
		InputStream in = null;
		try {
			
			in = pickNodeData(wad, entrySet.znodes != null ? entrySet.znodes : entrySet.ssectors, BSPNODE_XGLN, BSPNODE_ZGLN);
			
			SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
			int oldVerts = sr.readInt(in);
			int newVerts = sr.readInt(in);
			
			for (int i = 0; i < oldVerts; i++)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				if (entrySet.doomVerts != null)
				{
					v.setXFixed(entrySet.doomVerts.get(i).getX() << 16);
					v.setYFixed(entrySet.doomVerts.get(i).getY() << 16);
				}
				else
				{
					v.setX(entrySet.udmfVerts.get(i).getFloat("x"));
					v.setY(entrySet.udmfVerts.get(i).getFloat("y"));
				}
				out.addVertex(v);
			}
	
			while (newVerts-- > 0)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				v.readBytes(in);
				out.addVertex(v);
			}
			
			int ssects = sr.readInt(in);
			while (ssects-- > 0)
			{
				XNODBSPSubsector s = new XNODBSPSubsector();
				s.readBytes(in);
				out.addSubsector(s);
			}
			
			int segments = sr.readInt(in);
			while (segments-- > 0)
			{
				XGLNBSPSegment s = new XGLNBSPSegment();
				s.readBytes(in);
				out.addSegment(s);
			}
	
			int nodeCount = sr.readInt(in);
			while (nodeCount-- > 0)
			{
				XNODBSPNode n = new XNODBSPNode();
				n.readBytes(in);
				out.addNode(n);
			}
	
		} finally {
			IOUtils.close(in);
		}
		
		return out;
	}

	/**
	 * Creates a {@link XGLNBSPTree} from a starting map entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a XGLNBSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XGLNBSPTree createXGLNBSPTree(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createXGLNBSPTree(wad, index);
	}

	/**
	 * Creates a {@link XGL2BSPTree} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a XGL2BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XGL2BSPTree createXGL2BSPTree(Wad wad, int index) throws MapException, IOException
	{
		XNodeEntrySet entrySet = getXNodeEntrySet(wad, index);
		
		XGL2BSPTree out = new XGL2BSPTree();
		
		InputStream in = null;
		try {
	
			in = pickNodeData(wad, entrySet.znodes != null ? entrySet.znodes : entrySet.ssectors, BSPNODE_XGL2, BSPNODE_ZGL2);
			
			SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
			int oldVerts = sr.readInt(in);
			int newVerts = sr.readInt(in);
			
			for (int i = 0; i < oldVerts; i++)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				if (entrySet.doomVerts != null)
				{
					v.setXFixed(entrySet.doomVerts.get(i).getX() << 16);
					v.setYFixed(entrySet.doomVerts.get(i).getY() << 16);
				}
				else
				{
					v.setX(entrySet.udmfVerts.get(i).getFloat("x"));
					v.setY(entrySet.udmfVerts.get(i).getFloat("y"));
				}
				out.addVertex(v);
			}
	
			while (newVerts-- > 0)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				v.readBytes(in);
				out.addVertex(v);
			}
			
			int ssects = sr.readInt(in);
			while (ssects-- > 0)
			{
				XNODBSPSubsector s = new XNODBSPSubsector();
				s.readBytes(in);
				out.addSubsector(s);
			}
			
			int segments = sr.readInt(in);
			while (segments-- > 0)
			{
				XGL2BSPSegment s = new XGL2BSPSegment();
				s.readBytes(in);
				out.addSegment(s);
			}
	
			int nodeCount = sr.readInt(in);
			while (nodeCount-- > 0)
			{
				XNODBSPNode n = new XNODBSPNode();
				n.readBytes(in);
				out.addNode(n);
			}
	
		} finally {
			IOUtils.close(in);
		}
		
		return out;
	}

	/**
	 * Creates a {@link XGL2BSPTree} from a starting map entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a XGL2BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XGL2BSPTree createXGL2BSPTree(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createXGL2BSPTree(wad, index);
	}

	/**
	 * Creates a {@link XGL3BSPTree} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a XGL3BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XGL3BSPTree createXGL3BSPTree(Wad wad, int index) throws MapException, IOException
	{
		XNodeEntrySet entrySet = getXNodeEntrySet(wad, index);
		
		XGL3BSPTree out = new XGL3BSPTree();
		
		InputStream in = null;
		try {
	
			in = pickNodeData(wad, entrySet.znodes != null ? entrySet.znodes : entrySet.ssectors, BSPNODE_XGL3, BSPNODE_ZGL3);
			
			SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
			int oldVerts = sr.readInt(in);
			int newVerts = sr.readInt(in);
			
			for (int i = 0; i < oldVerts; i++)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				if (entrySet.doomVerts != null)
				{
					v.setXFixed(entrySet.doomVerts.get(i).getX() << 16);
					v.setYFixed(entrySet.doomVerts.get(i).getY() << 16);
				}
				else
				{
					v.setX(entrySet.udmfVerts.get(i).getFloat("x"));
					v.setY(entrySet.udmfVerts.get(i).getFloat("y"));
				}
				out.addVertex(v);
			}
	
			while (newVerts-- > 0)
			{
				XNODBSPVertex v = new XNODBSPVertex();
				v.readBytes(in);
				out.addVertex(v);
			}
			
			int ssects = sr.readInt(in);
			while (ssects-- > 0)
			{
				XNODBSPSubsector s = new XNODBSPSubsector();
				s.readBytes(in);
				out.addSubsector(s);
			}
			
			int segments = sr.readInt(in);
			while (segments-- > 0)
			{
				XGL2BSPSegment s = new XGL2BSPSegment();
				s.readBytes(in);
				out.addSegment(s);
			}
	
			int nodeCount = sr.readInt(in);
			while (nodeCount-- > 0)
			{
				XGL3BSPNode n = new XGL3BSPNode();
				n.readBytes(in);
				out.addNode(n);
			}
	
		} finally {
			IOUtils.close(in);
		}
		
		return out;
	}

	/**
	 * Creates a {@link XGL3BSPTree} from a starting map entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a XGL3BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static XGL3BSPTree createXGL3BSPTree(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createXGL3BSPTree(wad, index);
	}

	private static class XNodeEntrySet
	{
		WadEntry vertexes;
		WadEntry textmap;
		WadEntry ssectors;
		WadEntry segs;
		WadEntry nodes;
		WadEntry znodes;
		List<DoomVertex> doomVerts;
		List<UDMFObject> udmfVerts;
		
		private XNodeEntrySet()
		{
			this.vertexes = null;
			this.textmap = null;
			this.ssectors = null;
			this.segs = null;
			this.nodes = null;
			this.znodes = null;
			this.doomVerts = null;
			this.udmfVerts = null;
		}
		
	}
	
}
