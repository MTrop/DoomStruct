/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp.data;

import net.mtrop.doom.object.BinaryObject;

/**
 * Common Segment information for a BSP tree in Doom.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public interface CommonSegment extends BinaryObject
{
	/** Direction along linedef (same). */
	public final static boolean DIRECTION_SAME_AS_LINEDEF = false;
	/** Direction along linedef (flipped). */
	public final static boolean DIRECTION_OPPOSITE_LINEDEF = true;

	/** 
	 * @return this Seg's start vertex index reference. 
	 */
	public int getVertexStartIndex();

	/** 
	 * Sets this Seg's start vertex index. 
	 * @param val the new starting vertex. 
	 * @throws IllegalArgumentException if the provided value is outside the range 0 to 65535.
	 */
	public void setVertexStartIndex(int val);

	/** 
	 * @return this Seg's linedef index. 
	 */
	public int getLinedefIndex();

	/** 
	 * Sets this Seg's linedef index. 
	 * @param val the new linedef index. 
	 * @throws IllegalArgumentException if the provided value is outside the range -32768 to 32767.
	 */
	public void setLinedefIndex(int val);

	/**
	 * @return true if this seg's direction is flipped.
	 */
	public boolean getDirection();

	/**
	 * Check if this seg's direction is flipped.
	 * @param flipDirection true if so, false if not.
	 */
	public void setDirection(boolean flipDirection);

}
