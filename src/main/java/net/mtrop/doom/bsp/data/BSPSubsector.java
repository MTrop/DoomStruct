/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp.data;

/**
 * BSP Subsector information that lists all of the BSP segment indices for a sector.
 * These are essentially the treepings of Nodes to other nodes.
 * @author Matthew Tropiano
 * @since 2.23.0, this is now an interface.
 */
public interface BSPSubsector extends CommonSubsector
{
	
	/**
	 * @return the starting offset index of this subsector's BSPSegments in the Segs lump.
	 */
	public int getSegmentStartIndex();

	/**
	 * Sets the starting offset index of this subsector's BSPSegments in the Segs lump.
	 * @param segStartIndex the starting index.
	 * @throws IllegalArgumentException if the provided value is outside a valid range.
	 */
	public void setSegmentStartIndex(int segStartIndex);

}
