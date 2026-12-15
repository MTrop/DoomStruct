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
 * The DeepBSP v4 Subsector type.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class DeepBSPSubsector implements BSPSubsector
{
	/** Byte length of this object. */
	public static final int LENGTH = 6;

	/** This Subsector's BSP Segment count. */
	protected int segCount;
	/** This Subsector's starting segment index. */
	protected int segStartIndex;

	/**
	 * Creates a new DeepBSP Subsector.
	 */
	public DeepBSPSubsector()
	{
		segCount = 0;
		segStartIndex = 0;
	}
	
	@Override
	public int getSegmentCount()
	{
		return segCount;
	}

	@Override
	public void setSegmentCount(int segCount)
	{
		RangeUtils.checkShortUnsigned("Seg count", segCount);
		this.segCount = segCount;
	}

	@Override
	public int getSegmentStartIndex() 
	{
		return segStartIndex;
	}

	@Override
	public void setSegmentStartIndex(int segStartIndex) 
	{
		this.segStartIndex = segStartIndex;
	}

	@Override
	public void readBytes(InputStream in) throws IOException
	{
		SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
		segCount = sr.readUnsignedShort(in);
		segStartIndex = sr.readInt(in);
	}

	@Override
	public void writeBytes(OutputStream out) throws IOException
	{
		SerialWriter sw = new SerialWriter(SerialWriter.LITTLE_ENDIAN);
		sw.writeUnsignedShort(out, segCount);
		sw.writeInt(out, segStartIndex);
	}

}
