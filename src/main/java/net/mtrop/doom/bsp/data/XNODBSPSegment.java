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

import net.mtrop.doom.struct.io.SerialReader;
import net.mtrop.doom.struct.io.SerialWriter;
import net.mtrop.doom.util.RangeUtils;

/**
 * A single segment for the XNOD BSP format.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class XNODBSPSegment implements XNODSegment
{
	/** Byte length of this object. */
	public static final int LENGTH = 11;

	/** This Seg's start vertex index reference. */
	protected int vertexStartIndex;
	/** This Seg's end vertex index reference. */
	protected int vertexEndIndex;

	/** This Seg's linedef index. */
	protected int linedefIndex;
	/** If this Seg's direction is flipped. */
	protected boolean direction;

	/**
	 * Creates a new XNODBSPSegment.
	 */
	public XNODBSPSegment()
	{
		this.vertexStartIndex = 0;
		this.vertexEndIndex = 0;
		this.linedefIndex = 0;
		this.direction = false;
	}
	
	@Override
	public int getVertexStartIndex()
	{
		return vertexStartIndex;
	}

	@Override
	public void setVertexStartIndex(int vertexStartIndex)
	{
		RangeUtils.checkRange("Vertex Start Index", 0, Integer.MAX_VALUE, linedefIndex);
		this.vertexStartIndex = vertexStartIndex;
	}

	@Override
	public int getVertexEndIndex()
	{
		return vertexEndIndex;
	}

	@Override
	public void setVertexEndIndex(int vertexEndIndex)
	{
		RangeUtils.checkRange("Vertex End Index", 0, Integer.MAX_VALUE, linedefIndex);
		this.vertexEndIndex = vertexEndIndex;
	}

	@Override
	public int getLinedefIndex()
	{
		return linedefIndex;
	}

	@Override
	public void setLinedefIndex(int linedefIndex)
	{
		RangeUtils.checkShortUnsigned("Linedef index", linedefIndex);
		this.linedefIndex = linedefIndex;
	}

	@Override
	public boolean getDirection() 
	{
		return direction;
	}

	@Override
	public void setDirection(boolean flipDirection)
	{
		this.direction = flipDirection;
	}

	@Override
	public void readBytes(InputStream in) throws IOException
	{
		SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
		vertexStartIndex = sr.readInt(in);
		vertexEndIndex = sr.readInt(in);
		linedefIndex = sr.readUnsignedShort(in);
		direction = sr.readByte(in) != 0;
	}

	@Override
	public void writeBytes(OutputStream out) throws IOException
	{
		SerialWriter sw = new SerialWriter(SerialWriter.LITTLE_ENDIAN);
		sw.writeInt(out, vertexStartIndex);
		sw.writeInt(out, vertexEndIndex);
		sw.writeUnsignedShort(out, linedefIndex);
		sw.writeByte(out, direction ? (byte)-1 : 0);
	}

}
