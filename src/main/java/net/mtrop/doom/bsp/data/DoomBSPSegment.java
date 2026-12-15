/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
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
 * 12-byte BSP Segment information for a BSP tree in Doom.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class DoomBSPSegment implements BSPSegment
{
	/** Byte length of this object. */
	public static final int LENGTH = 12;

	/** Binary angle. */
	public final static int ANGLE_EAST = 0;
	/** Binary angle. */
	public final static int ANGLE_NORTH = 16384;
	/** Binary angle. */
	public final static int ANGLE_SOUTH = -16384;
	/** Binary angle. */
	public final static int ANGLE_WEST = -32768;

	/** This Seg's start vertex index reference. */
	protected int vertexStartIndex;
	/** This Seg's end vertex index reference. */
	protected int vertexEndIndex;
	/** This Seg's angle. */
	protected int angle;
	/** This Seg's linedef index. */
	protected int linedefIndex;
	/** This Seg's direction. */
	protected boolean direction;
	/** This Seg's offset along linedef. */
	protected int offset;

	/**
	 * Creates a new BSP Segment.
	 */
	public DoomBSPSegment()
	{
		vertexStartIndex = -1;
		vertexEndIndex = -1;
		angle = 0;
		linedefIndex = -1;
		direction = false;
		offset = 0;
	}

	@Override
	public int getVertexStartIndex()
	{
		return vertexStartIndex;
	}

	@Override
	public void setVertexStartIndex(int val)
	{
		RangeUtils.checkShort("Vertex Start Index", vertexStartIndex);
		vertexStartIndex = val;
	}

	@Override
	public int getVertexEndIndex()
	{
		return vertexEndIndex;
	}

	@Override
	public void setVertexEndIndex(int val)
	{
		RangeUtils.checkShort("Vertex End Index", vertexEndIndex);
		vertexEndIndex = val;
	}

	@Override
	public int getAngle()
	{
		return angle;
	}

	@Override
	public void setAngle(int val)
	{
		RangeUtils.checkShort("Angle", angle);
		angle = val;
	}

	@Override
	public int getLinedefIndex()
	{
		return linedefIndex;
	}

	@Override
	public void setLinedefIndex(int val)
	{
		RangeUtils.checkShort("Linedef Index", linedefIndex);
		linedefIndex = val;
	}

	@Override
	public boolean getDirection()
	{
		return direction;
	}

	@Override
	public void setDirection(boolean val)
	{
		direction = val;
	}

	@Override
	public int getOffset()
	{
		return offset;
	}

	@Override
	public void setOffset(int val)
	{
		RangeUtils.checkShort("Offset", offset);
		offset = val;
	}

	@Override
	public void readBytes(InputStream in) throws IOException
	{
		SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
		vertexStartIndex = sr.readUnsignedShort(in);
		vertexEndIndex = sr.readUnsignedShort(in);
		angle = sr.readUnsignedShort(in);
		linedefIndex = sr.readUnsignedShort(in);
		direction = sr.readUnsignedShort(in) != 0 ? true : false;
		offset = sr.readUnsignedShort(in);
	}

	@Override
	public void writeBytes(OutputStream out) throws IOException
	{
		SerialWriter sw = new SerialWriter(SerialWriter.LITTLE_ENDIAN);
		sw.writeUnsignedShort(out, vertexStartIndex);
		sw.writeUnsignedShort(out, vertexEndIndex);
		sw.writeUnsignedShort(out, angle);
		sw.writeUnsignedShort(out, linedefIndex);
		sw.writeUnsignedShort(out, direction ? 1 : 0);
		sw.writeUnsignedShort(out, offset);
	}

}
