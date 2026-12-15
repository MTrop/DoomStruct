/*******************************************************************************
 * Copyright (c) 2026 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp.data;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import net.mtrop.doom.object.BinaryObject;
import net.mtrop.doom.struct.io.SerialReader;
import net.mtrop.doom.struct.io.SerialWriter;
import net.mtrop.doom.util.RangeUtils;

/**
 * A single segment for the XGLN BSP format.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class XGL2BSPSegment implements BinaryObject
{
	/** Byte length of this object. */
	public static final int LENGTH = 13;

	/** This Seg's start vertex index reference. */
	protected int vertexStartIndex;
	/** This Seg's partner segment index reference. */
	protected int partnerSegIndex;

	/** This Seg's linedef index. */
	protected int linedefIndex;
	/** If this Seg's direction is flipped. */
	protected boolean flipDirection;

	public XGL2BSPSegment()
	{
		this.vertexStartIndex = 0;
		this.partnerSegIndex = 0;
		this.linedefIndex = 0;
		this.flipDirection = false;
	}
	
	/** 
	 * @return this Seg's start vertex index reference. 
	 */
	public int getVertexStartIndex()
	{
		return vertexStartIndex;
	}

	/** 
	 * Sets this Seg's start vertex index reference. 
	 * @param vertexStartIndex the index.
	 * @throws IllegalArgumentException if the index is out of range (0 to Integer.MAX_VALUE).
	 */
	public void setVertexStartIndex(int vertexStartIndex)
	{
		RangeUtils.checkRange("Vertex Start Index", 0, Integer.MAX_VALUE, linedefIndex);
		this.vertexStartIndex = vertexStartIndex;
	}

	/** 
	 * @return this Seg's partner segment index reference. 
	 */
	public int getPartnerSegmentIndex()
	{
		return partnerSegIndex;
	}

	/** 
	 * Sets this Seg's partner segment index reference. 
	 * @param partnerSegIndex the index (unsigned).
	 * @throws IllegalArgumentException if the index is out of range (0 to Integer.MAX_VALUE).
	 */
	public void setPartnerSegmentIndex(int partnerSegIndex)
	{
		RangeUtils.checkRange("Partner Segment Index", 0, Integer.MAX_VALUE, linedefIndex);
		this.partnerSegIndex = partnerSegIndex;
	}

	/** 
	 * @return this Seg's linedef index reference. 
	 */
	public int getLinedefIndex()
	{
		return linedefIndex;
	}

	/** 
	 * Sets this Seg's linedef index reference. 
	 * @param linedefIndex the linedef index (unsigned).
	 * @throws IllegalArgumentException if the index is out of range (0 to Integer.MAX_VALUE).
	 */
	public void setLinedefIndex(int linedefIndex)
	{
		RangeUtils.checkRange("Linedef Index", 0, Integer.MAX_VALUE, linedefIndex);
		this.linedefIndex = linedefIndex;
	}

	/**
	 * @return true if this seg's direction is flipped.
	 */
	public boolean isDirectionFlipped() 
	{
		return flipDirection;
	}

	/**
	 * Check if this seg's direction is flipped.
	 * @param flipDirection true if so, false if not.
	 */
	public void setDirectionFlipped(boolean flipDirection)
	{
		this.flipDirection = flipDirection;
	}

	@Override
	public void readBytes(InputStream in) throws IOException
	{
		SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
		vertexStartIndex = sr.readInt(in);
		partnerSegIndex = sr.readInt(in);
		linedefIndex = sr.readInt(in);
		flipDirection = sr.readByte(in) != 0;
	}

	@Override
	public void writeBytes(OutputStream out) throws IOException
	{
		SerialWriter sw = new SerialWriter(SerialWriter.LITTLE_ENDIAN);
		sw.writeInt(out, vertexStartIndex);
		sw.writeInt(out, partnerSegIndex);
		sw.writeInt(out, linedefIndex);
		sw.writeByte(out, flipDirection ? (byte)-1 : 0);
	}

}
