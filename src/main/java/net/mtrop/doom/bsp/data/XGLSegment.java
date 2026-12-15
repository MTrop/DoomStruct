/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp.data;

/**
 * XGL Segment information for a BSP tree in Doom.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public interface XGLSegment extends CommonSegment
{
	/** 
	 * @return this Seg's partner segment index reference. 
	 */
	int getPartnerSegmentIndex();

	/** 
	 * Sets this Seg's partner segment index reference. 
	 * @param partnerSegIndex the index (unsigned).
	 * @throws IllegalArgumentException if the index is out of range (0 to Integer.MAX_VALUE).
	 */
	void setPartnerSegmentIndex(int partnerSegIndex);
	
}
