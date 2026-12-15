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
 * A single DeepBSP v4 Segment.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class DeepBSPSegment implements BSPSegment 
{
	/** Byte length of this object. */
	public static final int LENGTH = 16;

	/** Binary angle. */
	public final static int ANGLE_EAST = 0;
	/** Binary angle. */
	public final static int ANGLE_NORTH = 16384;
	/** Binary angle. */
	public final static int ANGLE_WEST = 32768;
	/** Binary angle. */
	public final static int ANGLE_SOUTH = 49152;

	/** This Seg's start vertex index reference. */
	protected int vertexStartIndex;
	/** This Seg's end vertex index reference. */
	protected int vertexEndIndex;
	
	/** This Seg's angle. */
	protected int angle;
	/** This Seg's linedef index. */
	protected int linedefIndex;
	/** If this Seg's direction is flipped. */
	protected boolean flipDirection;
	/** This Seg's offset along linedef. */
	protected int offset;

	/**
	 * Creates a new DeepBSP Segment.
	 */
	public DeepBSPSegment()
	{
		this.vertexStartIndex = -1;
		this.vertexEndIndex = -1;
		this.angle = 0;
		this.linedefIndex = -1;
		this.flipDirection = false;
		this.offset = 0;
	}

	@Override
	public int getVertexStartIndex()
	{
		return vertexStartIndex;
	}

	@Override
	public void setVertexStartIndex(int vertexStartIndex)
	{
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
		this.vertexEndIndex = vertexEndIndex;
	}

	@Override
	public int getAngle() 
	{
		return angle;
	}

	@Override
	public void setAngle(int angle)
	{
		RangeUtils.checkShortUnsigned("Angle", angle);
		this.angle = angle;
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
		return flipDirection;
	}

	@Override
	public void setDirection(boolean flipDirection)
	{
		this.flipDirection = flipDirection;
	}

	@Override
	public int getOffset()
	{
		return offset;
	}

	@Override
	public void setOffset(int offset)
	{
		RangeUtils.checkShortUnsigned("Offset", offset);
		this.offset = offset;
	}

	@Override
	public void readBytes(InputStream in) throws IOException
	{
		SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
		vertexStartIndex = sr.readInt(in);
		vertexEndIndex = sr.readInt(in);
		angle = sr.readUnsignedShort(in);
		linedefIndex = sr.readUnsignedShort(in);
		flipDirection = sr.readUnsignedShort(in) != 0;
		offset = sr.readUnsignedShort(in);
	}

	@Override
	public void writeBytes(OutputStream out) throws IOException
	{
		SerialWriter sw = new SerialWriter(SerialWriter.LITTLE_ENDIAN);
		sw.writeInt(out, vertexStartIndex);
		sw.writeInt(out, vertexEndIndex);
		sw.writeUnsignedShort(out, angle);
		sw.writeUnsignedShort(out, linedefIndex);
		sw.writeUnsignedShort(out, flipDirection ? -1 : 0);
		sw.writeUnsignedShort(out, offset);
	}
	
}
