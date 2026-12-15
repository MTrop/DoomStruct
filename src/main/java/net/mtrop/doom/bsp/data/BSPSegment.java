/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp.data;

/**
 * BSP Segment information for a BSP tree in Doom.
 * @author Matthew Tropiano
 * @since 2.23.0, this is now an interface.
 */
public interface BSPSegment extends CommonSegment
{
	/** 
	 * @return this Seg's end vertex index. 
	 */
	public int getVertexEndIndex();

	/** 
	 * Sets this Seg's end vertex index. 
	 * @param val the new ending vertex. 
	 * @throws IllegalArgumentException if the provided value is outside the range 0 to 65535.
	 */
	public void setVertexEndIndex(int val);

	/** 
	 * @return this Seg's angle in degrees. 
	 */
	public int getAngle();

	/** 
	 * Sets this Seg's binary angle. 
	 * @param val the new binary angle. 
	 * @throws IllegalArgumentException if the provided value is outside the range -32768 to 32767.
	 */
	public void setAngle(int val);

	/** 
	 * @return this Seg's linedef offset. 
	 */
	public int getOffset();

	/** 
	 * Sets this Seg's linedef offset (distance along line until start of seg). 
	 * @param val the linedef offset. 
	 * @throws IllegalArgumentException if the provided value is outside the range 0 to 65535.
	 */
	public void setOffset(int val);
	
}
