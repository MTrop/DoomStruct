/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp.data;

import net.mtrop.doom.object.BinaryObject;

/**
 * This contains the BSP tree information for a single node in the tree.
 * @author Matthew Tropiano
 * @since 2.23.0, this is now an interface.
 */
public interface BSPNode extends BinaryObject
{
	/** @return this node's partition line's X-coordinate. */
	int getPartitionLineX();

	/** 
	 * Sets this node's partition line's X-coordinate. 
	 * @param val the new partition line x-coordinate.
	 * @throws IllegalArgumentException if the value is out of range. 
	 */
	void setPartitionLineX(int val);

	/** @return this node's partition line's Y-coordinate. */
	int getPartitionLineY();

	/** 
	 * Sets this node's partition line's Y-coordinate. 
	 * @param val the new partition line y-coordinate.
	 * @throws IllegalArgumentException if the value is out of range. 
	 */
	void setPartitionLineY(int val);

	/** @return this node's partition line's change in X to the end of the line. */
	int getPartitionDeltaX();

	/** 
	 * Sets this node's partition line's change in X to the end of the line. 
	 * @param val the new partition line delta X.
	 * @throws IllegalArgumentException if the value is out of range. 
	 */
	void setPartitionDeltaX(int val);

	/** @return this node's partition line's change in Y to the end of the line. */
	int getPartitionDeltaY();

	/** 
	 * Sets this node's partition line's change in Y to the end of the line. 
	 * @param val the new partition line delta Y.
	 * @throws IllegalArgumentException if the value is out of range. 
	 */
	void setPartitionDeltaY(int val);

	/**
	 * @return this node's right bounding box coordinates (top, bottom, left, right).
	 */
	int[] getRightRect();

	/**
	 * Sets this node's right bounding box coordinates (top, bottom, left, right).
	 * @param top the top of the box.
	 * @param bottom the bottom of the box.
	 * @param left the left side of the box.
	 * @param right the right side of the box.
	 * @throws IllegalArgumentException if the value is out of range. 
	 */
	void setRightRect(int top, int bottom, int left, int right);

	/**
	 * @return this node's left bounding box coordinates (top, bottom, left, right).
	 */
	int[] getLeftRect();

	/**
	 * Sets this node's left bounding box coordinates (top, bottom, left, right).
	 * @param top the top of the box.
	 * @param bottom the bottom of the box.
	 * @param left the left side of the box.
	 * @param right the right side of the box.
	 * @throws IllegalArgumentException if the value is out of range. 
	 */
	void setLeftRect(int top, int bottom, int left, int right);

	/** 
	 * @return true, if this node's right node is a leaf (subsector), false if not. 
	 */
	boolean isRightChildSubsector();

	/** 
	 * @return this node's right node index. 
	 */
	int getRightNodeIndex();

	/** 
	 * @return this node's right subsector index. 
	 */
	int getRightSubsectorIndex();

	/** 
	 * Sets this node's right object index. 
	 * @param val the new right object index.
	 * @throws IllegalArgumentException if the value is outside the valid range, or doesn't have a mask bit set. 
	 */
	void setRightNodeIndex(int val);

	/** 
	 * @return true, if this node's left node is a leaf (subsector), false if not.  
	 */
	boolean isLeftChildSubsector();

	/** 
	 * @return this node's left node index. 
	 */
	int getLeftNodeIndex();

	/** 
	 * @return this node's left subsector index. 
	 */
	int getLeftSubsectorIndex();

	/** 
	 * Sets this node's left object index. 
	 * @param val the new left object index.
	 * @throws IllegalArgumentException if the value is outside the valid range, or doesn't have a mask bit set. 
	 */
	void setLeftNodeIndex(int val);

}
