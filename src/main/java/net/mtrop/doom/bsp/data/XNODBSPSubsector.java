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
 * A single extended vertex for XNOD node format.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class XNODBSPSubsector implements BinaryObject
{
	/** Byte length of this object. */
	public static final int LENGTH = 4;

	/** Segment count. */
	private int segCount;
	
	/**
	 * Creates a new vertex.
	 */
	public XNODBSPSubsector()
	{
		segCount = 0;
	}

	/**
	 * Sets the segment count for this subsector.
	 * @param segCount the new segment count.
	 * @throws IllegalArgumentException if the count is out of range (0 to Integer.MAX_VALUE).
	 */
	public void setSegmentCount(int segCount)
	{
		RangeUtils.checkRange("Segment Count", 0, Integer.MAX_VALUE, segCount);
		this.segCount = segCount;
	}

	/**
	 * @return the segment count for this subsector.
	 */
	public int getSegmentCount()
	{
		return segCount;
	}
	
	@Override
	public void readBytes(InputStream in) throws IOException
	{
		SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
		segCount = sr.readInt(in);
	}

	@Override
	public void writeBytes(OutputStream out) throws IOException
	{
		SerialWriter sw = new SerialWriter(SerialWriter.LITTLE_ENDIAN);
		sw.writeInt(out, segCount);
	}

}
