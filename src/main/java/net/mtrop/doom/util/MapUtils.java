/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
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
import net.mtrop.doom.map.DoomMap;
import net.mtrop.doom.map.HexenMap;
import net.mtrop.doom.map.MapFormat;
import net.mtrop.doom.map.UDMFMap;
import net.mtrop.doom.map.data.DoomLinedef;
import net.mtrop.doom.map.data.DoomSector;
import net.mtrop.doom.map.data.DoomSidedef;
import net.mtrop.doom.map.data.DoomThing;
import net.mtrop.doom.map.data.DoomVertex;
import net.mtrop.doom.map.data.HexenLinedef;
import net.mtrop.doom.map.data.HexenThing;
import net.mtrop.doom.map.udmf.UDMFObject;
import net.mtrop.doom.map.udmf.UDMFScanner;
import net.mtrop.doom.map.udmf.UDMFScanner.ElementType;
import net.mtrop.doom.map.udmf.attributes.UDMFObjectTypes;
import net.mtrop.doom.object.BinaryObject;
import net.mtrop.doom.struct.io.IOUtils;
import net.mtrop.doom.struct.io.SerialReader;

/**
 * Map utility methods and functions.
 * @author Matthew Tropiano
 */
public final class MapUtils
{
	private static final WadEntry[] NO_ENTRIES = new WadEntry[0];

	public static final String LUMP_THINGS = "THINGS";
	public static final String LUMP_SECTORS = "SECTORS";
	public static final String LUMP_VERTICES = "VERTEXES";
	public static final String LUMP_SIDEDEFS = "SIDEDEFS";
	public static final String LUMP_LINEDEFS = "LINEDEFS";

	public static final String LUMP_TEXTMAP = "TEXTMAP";

	public static final String LUMP_SSECTORS = "SSECTORS";
	public static final String LUMP_NODES = "NODES";
	public static final String LUMP_SEGS = "SEGS";
	public static final String LUMP_REJECT = "REJECT";
	public static final String LUMP_BLOCKMAP = "BLOCKMAP";
	
	public static final String LUMP_ZNODES = "ZNODES";

	public static final String LUMP_GL_VERT = "GL_VERT";
	public static final String LUMP_GL_SEGS = "GL_SEGS";
	public static final String LUMP_GL_SSECT = "GL_SSECT";
	public static final String LUMP_GL_NODES = "GL_NODES";
	public static final String LUMP_GL_PVS = "GL_PVS";
	
	public static final String LUMP_BEHAVIOR = "BEHAVIOR";
	public static final String LUMP_SCRIPTS = "SCRIPTS";
	
	public static final String LUMP_DIALOGUE = "DIALOGUE";
	public static final String LUMP_PWADINFO = "PWADINFO";

	public static final String LUMP_LIGHTMAP = "LIGHTMAP";

	public static final String LUMP_ENDMAP = "ENDMAP";
	
	public static final Set<String> MAP_SPECIAL = new HashSet<String>(20) 
	{
		{
			add("THINGS");
			add("LINEDEFS");
			add("SIDEDEFS");
			add("VERTEXES");
			add("SECTORS");
			add("SSECTORS");
			add("NODES");
			add("SEGS");
			add("REJECT");
			add("BLOCKMAP");
			add("BEHAVIOR");
			add("SCRIPTS");
			add("TEXTMAP");
			add("ENDMAP");
			add("ZNODES");
			add("DIALOGUE");
			add("GL_VERT");
			add("GL_SEGS");
			add("GL_SSECT");
			add("GL_NODES");
			add("GL_PVS");
			add("PWADINFO");
			add("LIGHTMAP");
			add("LM_CELLS");
			add("LM_SUN");
			add("LM_TXCRD");
			add("LM_LMAPS");
		}
	};

	private static final byte[] BSPNODE_DEEP = BSPFormat.DEEP.getMagicNumberBytes();
	private static final byte[] BSPNODE_XNOD = BSPFormat.XNOD.getMagicNumberBytes();
	private static final byte[] BSPNODE_XGLN = BSPFormat.XGLN.getMagicNumberBytes();
	private static final byte[] BSPNODE_XGL2 = BSPFormat.XGL2.getMagicNumberBytes();
	private static final byte[] BSPNODE_XGL3 = BSPFormat.XGL3.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZNOD = BSPFormat.ZNOD.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZGLN = BSPFormat.ZGLN.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZGL2 = BSPFormat.ZGL2.getMagicNumberBytes();
	private static final byte[] BSPNODE_ZGL3 = BSPFormat.ZGL3.getMagicNumberBytes();
	
	private MapUtils() {}

	/**
	 * Creates a {@link DoomMap} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a DoomMap with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static DoomMap createDoomMap(Wad wad, int index) throws MapException, IOException
	{
		int count = getMapEntryCount(wad, index);
		
		for (int i = 0; i < count; i++)
		{
			String name = wad.getEntry(i + index).getName();
			if (name.equals(LUMP_BEHAVIOR))
				throw new MapException("Map is not a Doom-formatted map.");
			else if (name.equals(LUMP_TEXTMAP))
				throw new MapException("Map is not a Doom-formatted map. Format is UDMF.");
			else if (name.equals(LUMP_ENDMAP))
				throw new MapException("Map is not a Doom-formatted map. Format is UDMF.");
		}

		DoomMap map = new DoomMap();

		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			switch (name)
			{
				case LUMP_THINGS:
					map.setThings(wad.getDataAsList(entry, DoomThing.class, DoomThing.LENGTH));
					break;

				case LUMP_SECTORS:
					map.setSectors(wad.getDataAsList(entry, DoomSector.class, DoomSector.LENGTH));
					break;

				case LUMP_VERTICES:
					map.setVertices(wad.getDataAsList(entry, DoomVertex.class, DoomVertex.LENGTH));
					break;

				case LUMP_SIDEDEFS:
					map.setSidedefs(wad.getDataAsList(entry, DoomSidedef.class, DoomSidedef.LENGTH));
					break;

				case LUMP_LINEDEFS:
					map.setLinedefs(wad.getDataAsList(entry, DoomLinedef.class, DoomLinedef.LENGTH));
					break;
			}
		}
		
		return map;
	}
	
		/**
	 * Creates a {@link DoomMap} from a starting entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a DoomMap with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static DoomMap createDoomMap(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createDoomMap(wad, index);
	}
	
	/**
	 * Creates a {@link HexenMap} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a HexenMap with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static HexenMap createHexenMap(Wad wad, int index) throws MapException, IOException
	{
		int count = getMapEntryCount(wad, index);

		boolean hasBehavior = false;
		for (int i = 0; i < count; i++)
		{
			String name = wad.getEntry(i + index).getName();
			if (name.equals(LUMP_BEHAVIOR))
				hasBehavior = true;
			else if (name.equals(LUMP_TEXTMAP))
				throw new MapException("Map is not a Hexen-formatted map. Format is UDMF.");
			else if (name.equals(LUMP_ENDMAP))
				throw new MapException("Map is not a Hexen-formatted map. Format is UDMF.");
		}
		
		if (!hasBehavior)
			throw new MapException("Map is not a Hexen-formatted map. Format is Doom.");
		
		HexenMap map = new HexenMap();
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			switch (name)
			{
				case LUMP_THINGS:
					map.setThings(wad.getDataAsList(entry, HexenThing.class, HexenThing.LENGTH));
					break;
	
				case LUMP_SECTORS:
					map.setSectors(wad.getDataAsList(entry, DoomSector.class, DoomSector.LENGTH));
					break;
	
				case LUMP_VERTICES:
					map.setVertices(wad.getDataAsList(entry, DoomVertex.class, DoomVertex.LENGTH));
					break;
	
				case LUMP_SIDEDEFS:
					map.setSidedefs(wad.getDataAsList(entry, DoomSidedef.class, DoomSidedef.LENGTH));
					break;
	
				case LUMP_LINEDEFS:
					map.setLinedefs(wad.getDataAsList(entry, HexenLinedef.class, HexenLinedef.LENGTH));
					break;
			}
		}
		
		return map;
	}
	
	/**
	 * Creates a {@link HexenMap} from a starting entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a HexenMap with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static HexenMap createHexenMap(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createHexenMap(wad, index);
	}

	/**
	 * Creates a {@link UDMFMap} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a UDMFMap with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static UDMFMap createUDMFMap(Wad wad, int index) throws MapException, IOException
	{
		int count = getMapEntryCount(wad, index);

		boolean hasTextMap = false;
		boolean hasEndMap = false;
		for (int i = 0; i < count; i++)
		{
			String name = wad.getEntry(i + index).getName();
			if (name.equals(LUMP_TEXTMAP))
				hasTextMap = true;
			else if (name.equals(LUMP_ENDMAP))
				hasEndMap = true;
		}
		
		if (!hasTextMap)
			throw new MapException("Map is not a UDMF-formatted map. Missing TEXTMAP.");
		if (!hasEndMap)
			throw new MapException("Map is not a UDMF-formatted map. Missing ENDMAP.");
		
		UDMFMap map = new UDMFMap();
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			switch (name)
			{
				case LUMP_TEXTMAP:
					map = wad.getTextDataAs(entry, TextUtils.UTF8, UDMFMap.class);
					break;
			}
		}
		
		return map;
	}
	
	/**
	 * Creates a {@link UDMFMap} from a starting entry in a {@link Wad}.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a UDMFMap with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 */
	public static UDMFMap createUDMFMap(Wad wad, String headerName) throws MapException, IOException
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			throw new MapException("Cannot find map by header name "+headerName);
		
		return createUDMFMap(wad, index);
	}

	/**
	 * Creates a {@link BSPTree} from an entry index in a {@link Wad} that denotes a map header.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a BSPTree with all objects set.
	 * @throws MapException if map information is incomplete, or can't be found.
	 * @throws IOException if the WAD can't be read from.
	 * @throws UnsupportedOperationException if attempting to read from a {@link Wad} type that does not contain data.
	 * @since [NOW]
	 */
	public static BSPTree createBSPTree(Wad wad, int index) throws MapException, IOException
	{
		int count = getMapEntryCount(wad, index);
		
		WadEntry ssectors = null;
		WadEntry segs = null;
		WadEntry nodes = null;
		
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			if (name.equals(LUMP_SSECTORS))
				ssectors = entry;
			else if (name.equals(LUMP_SEGS))
				segs = entry;
			else if (name.equals(LUMP_NODES))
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
	 * @since [NOW]
	 */
	public static DeepBSPTree createDeepBSPTree(Wad wad, int index) throws MapException, IOException
	{
		int count = getMapEntryCount(wad, index);

		WadEntry ssectors = null;
		WadEntry segs = null;
		WadEntry nodes = null;
		
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			if (name.equals(LUMP_SSECTORS))
				ssectors = entry;
			else if (name.equals(LUMP_SEGS))
				segs = entry;
			else if (name.equals(LUMP_NODES))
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
		int count = getMapEntryCount(wad, index);
	
		XNodeEntrySet out = new XNodeEntrySet();
	
		for (int i = 0; i < count; i++)
		{
			WadEntry entry = wad.getEntry(i + index);
			String name = entry.getName();
			if (name.equals(LUMP_SSECTORS))
				out.ssectors = entry;
			else if (name.equals(LUMP_SEGS))
				out.segs = entry;
			else if (name.equals(LUMP_NODES))
				out.nodes = entry;
			else if (name.equals(LUMP_ZNODES))
				out.znodes = entry;
			else if (name.equals(LUMP_VERTICES))
				out.vertexes = entry;
			else if (name.equals(LUMP_TEXTMAP))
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
	 * @since [NOW]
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
	 * @since [NOW]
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
	 * @since [NOW]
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
	 * @since [NOW]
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
	
	/**
	 * Returns all of the indices of every map in the wad.
	 * This algorithm scans for map entry names. If it finds one, the previous entry is the probably the header.
	 * This algorithm is not perfect, and may return false positives in case some outlying entries are named the same as some map entries.
	 * @param wad the {@link Wad} to search inside.
	 * @return an array of all of the entry indices of maps. 
	 */
	public static int[] getAllMapIndices(Wad wad)
	{
		Deque<Integer> indices = new LinkedList<Integer>();
		int z = 0;
		
		boolean map = false;
		boolean sawThings = false;
		boolean sawTextMap = false;
		
		for (WadEntry e : wad)
		{
			String name = e.getName();
			if (isMapDataLump(name) && z > 0)
			{
				if (!map)
				{
					indices.add(z - 1);
					map = true;
				}
				
				if (name.equals(LUMP_THINGS))
					sawThings = true;
				else if (name.equals(LUMP_TEXTMAP))
					sawTextMap = true;
			}
			else // stopped seeing map lumps
			{
				if (map)
				{
					if (!sawThings && !sawTextMap)
					{
						indices.removeLast();
					}
				}
				
				map = false;
				sawThings = false;
				sawTextMap = false;
			}
			
			z++;
		}
		
		int[] out = new int[indices.size()];
		int x = 0;
		for (Integer i : indices)
			out[x++] = i;
		return out;
	}

	/**
	 * Returns all of the entry names of every map in the wad.
	 * This algorithm scans for map entry names. If it finds one, the previous entry is the probably the header.
	 * @param wad the Wad to search in.
	 * @return an array of all of the entry indices of maps. 
	 */
	public static String[] getAllMapHeaders(Wad wad)
	{
		int[] entryIndices = getAllMapIndices(wad);
		String[] out = new String[entryIndices.length];
		int i = 0;
		for (int index : entryIndices)
			out[i++] = wad.getEntry(index).getName();
		return out;
	}

	/**
	 * Figures out a map's format by its entry listing.
	 * @param wad the WAD to read from.
	 * @param index the index of the map header entry.
	 * @return a {@link MapFormat} that details the map format type, or null if it cannot be figured out.
	 */
	public static MapFormat getMapFormat(Wad wad, int index)
	{
		int count = getMapEntryCount(wad, index);

		if (count <= 1)
			return null;
		
		MapFormat out = MapFormat.DOOM;
		
		for (int i = 0; i < count; i++)
		{
			String name = wad.getEntry(i + index).getName();
			if (name.equals(LUMP_BEHAVIOR))
				out = MapFormat.HEXEN;
			else if (name.equals(LUMP_TEXTMAP))
				return MapFormat.UDMF;
			else if (name.equals(LUMP_ENDMAP))
				return MapFormat.UDMF;
		}

		return out;
	}

	/**
	 * Figures out a map's format by its entry listing.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to read from.
	 * @param headerName the map header name to search for.
	 * @return a {@link MapFormat} that details the map format type, or null if it cannot be figured out, nor if the header can be found.
	 */
	public static MapFormat getMapFormat(Wad wad, String headerName)
	{
		int index = wad.lastIndexOf(headerName);
		if (index < 0)
			return null;
	
		return getMapFormat(wad, index);
	}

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
		int count = getMapEntryCount(wad, index);
	
		BSPFormat out = null;
		
		for (int i = 0; i < count; i++)
		{
			WadEntry e = wad.getEntry(i + index);
			String name = e.getName();
			
			if (name.equals(LUMP_SEGS))
			{
				if (e.getSize() > 0)
				{
					out = BSPFormat.DOOM;
				}
			}
			else if (name.equals(LUMP_ZNODES))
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
			else if (name.equals(LUMP_SSECTORS))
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
			else if (name.equals(LUMP_NODES))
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
	 * Returns the amount of entries in a map, including the header.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to inspect.
	 * @param headerName the map header name.
	 * @return the length, in entries, of the contiguous map data.
	 */
	public static int getMapEntryCount(Wad wad, String headerName)
	{
		int start = wad.lastIndexOf(headerName);
		if (start < 0)
			return 0;
		else
			return getMapEntryCount(wad, start);
	}
	
	/**
	 * Returns the amount of entries in a map, including the header.
	 * @param wad the WAD to inspect.
	 * @param startIndex the starting index.
	 * @return the length, in entries, of the contiguous map data.
	 */
	public static int getMapEntryCount(Wad wad, int startIndex)
	{
		int i = startIndex + 1;
		while (i < wad.getEntryCount() && isMapDataLump(wad.getEntry(i).getName()))
			i++;
		return i - startIndex;
	}
	
	/**
	 * Returns the entries in a map, including the header.
	 * The entry at the index is assumed to be the header.
	 * @param wad the WAD to inspect.
	 * @param startIndex the starting index.
	 * @return the list of map entries for the map data.
	 * @since 2.1.0
	 */
	public static WadEntry[] getMapEntries(Wad wad, int startIndex)
	{
		return wad.mapEntries(startIndex, getMapEntryCount(wad, startIndex));
	}
	
	/**
	 * Returns the entries in a map, including the header, if the map is found.
	 * If there is more than one header in the WAD that matches the provided header, the last one is found.
	 * @param wad the WAD to inspect.
	 * @param header the starting entry name to find.
	 * @return the list of map entries for the map data, or an empty array if the map header is not found.
	 * @since 2.1.0
	 */
	public static WadEntry[] getMapEntries(Wad wad, String header)
	{
		int index = wad.lastIndexOf(header);
		return index >= 0 ? wad.mapEntries(index, getMapEntryCount(wad, index)) : NO_ENTRIES;
	}
	
	/**
	 * Tests if the entry name provided is a valid part of a map.
	 * @param name the lump name to test.
	 * @return if this is the name of a map data lump.
	 */
	public static boolean isMapDataLump(String name)
	{
		return NameUtils.isValidEntryName(name) 
			&& (
				name.startsWith("GX_") 
				|| name.startsWith("GL_") 
				|| name.startsWith("LM_") 
				|| name.startsWith("SCRIPT") 
				|| MAP_SPECIAL.contains(name.toUpperCase())
			);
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
