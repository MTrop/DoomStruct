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
 * This contains the DeepBSP tree information for a single 32-byte node in the tree.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class DeepBSPNode implements BSPNode
{
	/** Byte length of this object. */
	public static final int LENGTH = 32;

	/** Leaf node mask. */
	public static final int LEAF_NODE_MASK = 0x80000000;
	
	/** This node's partition line's X-coordinate. */
	protected int partitionLineX;
	/** This node's partition line's Y-coordinate. */
	protected int partitionLineY;
	/** This node's partition line's change in X to the end of the line. */
	protected int partitionDeltaX;
	/** This node's partition line's change in Y to the end of the line. */
	protected int partitionDeltaY;
	/** This node's right bounding box coordinates. */
	protected int[] rightRect;
	/** This node's left bounding box coordinates. */
	protected int[] leftRect;

	/** This node's right child index or subsector index. */
	protected int rightNodeIndex;
	/** This node's left child index or subsector index. */
	protected int leftNodeIndex;

	/**
	 * Creates a new DeepBSP Node.
	 */
	public DeepBSPNode()
	{
		partitionLineX = 0;
		partitionLineY = 0;
		partitionDeltaX = 0;
		partitionDeltaY = 0;
		rightRect = new int[4];
		leftRect = new int[4];
		rightNodeIndex = 0;
		leftNodeIndex = 0;
	}

	@Override
	public int getPartitionLineX()
	{
		return partitionLineX;
	}

	@Override
	public void setPartitionLineX(int val)
	{
		RangeUtils.checkShort("Partition Line X", partitionLineX);
		partitionLineX = val;
	}

	@Override
	public int getPartitionLineY()
	{
		return partitionLineY;
	}

	@Override
	public void setPartitionLineY(int val)
	{
		RangeUtils.checkShort("Partition Line Y", partitionLineY);
		partitionLineY = val;
	}

	@Override
	public int getPartitionDeltaX()
	{
		return partitionDeltaX;
	}

	@Override
	public void setPartitionDeltaX(int val)
	{
		RangeUtils.checkShort("Partition Delta X", partitionDeltaX);
		partitionDeltaX = val;
	}

	@Override
	public int getPartitionDeltaY()
	{
		return partitionDeltaY;
	}

	@Override
	public void setPartitionDeltaY(int val)
	{
		RangeUtils.checkShort("Partition Delta Y", partitionDeltaY);
		partitionDeltaY = val;
	}

	@Override
	public int[] getRightRect()
	{
		return rightRect;
	}

	@Override
	public void setRightRect(int top, int bottom, int left, int right)
	{
		RangeUtils.checkShort("Right Box Top", rightRect[0]);
		RangeUtils.checkShort("Right Box Bottom", rightRect[1]);
		RangeUtils.checkShort("Right Box Left", rightRect[2]);
		RangeUtils.checkShort("Right Box Right", rightRect[3]);
		rightRect[0] = top;
		rightRect[1] = bottom;
		rightRect[2] = left;
		rightRect[3] = right;
	}

	/**
	 * @return this node's left bounding box coordinates (top, bottom, left, right).
	 */
	public int[] getLeftRect()
	{
		return leftRect;
	}

	@Override
	public void setLeftRect(int top, int bottom, int left, int right)
	{
		RangeUtils.checkShort("Left Box Top", leftRect[0]);
		RangeUtils.checkShort("Left Box Bottom", leftRect[1]);
		RangeUtils.checkShort("Left Box Left", leftRect[2]);
		RangeUtils.checkShort("Left Box Right", leftRect[3]);
		leftRect[0] = top;
		leftRect[1] = bottom;
		leftRect[2] = left;
		leftRect[3] = right;
	}

	@Override
	public boolean isRightChildSubsector()
	{
		return (rightNodeIndex & LEAF_NODE_MASK) != 0;
	}

	@Override
	public int getRightNodeIndex() 
	{
		return rightNodeIndex;
	}
	
	@Override
	public int getRightSubsectorIndex()
	{
		return rightNodeIndex & (~LEAF_NODE_MASK);
	}

	@Override
	public void setRightNodeIndex(int val)
	{
		if ((val & LEAF_NODE_MASK) != 0)
			rightNodeIndex = val;
		else
		{
			RangeUtils.checkRange("Right Node Index", 0, 0x7fffffff, rightNodeIndex);
			rightNodeIndex = val;
		}
	}

	@Override
	public int getLeftNodeIndex() 
	{
		return leftNodeIndex;
	}
	
	@Override
	public int getLeftSubsectorIndex()
	{
		return leftNodeIndex & (~LEAF_NODE_MASK);
	}

	@Override
	public boolean isLeftChildSubsector()
	{
		return (leftNodeIndex & LEAF_NODE_MASK) != 0;
	}

	@Override
	public void setLeftNodeIndex(int val)
	{
		if ((val & LEAF_NODE_MASK) != 0)
			leftNodeIndex = val;
		else
		{
			RangeUtils.checkRange("Left Node Index", 0, 0x7fffffff, leftNodeIndex);
			leftNodeIndex = val;
		}
	}

	@Override
	public void readBytes(InputStream in) throws IOException
	{
		SerialReader sr = new SerialReader(SerialReader.LITTLE_ENDIAN);
		partitionLineX = sr.readShort(in);
		partitionLineY = sr.readShort(in);
		partitionDeltaX = sr.readShort(in);
		partitionDeltaY = sr.readShort(in);
		for (int i = 0; i < 4; i++)
			rightRect[i] = sr.readShort(in);
		for (int i = 0; i < 4; i++)
			leftRect[i] = sr.readShort(in);
		rightNodeIndex = sr.readInt(in);
		leftNodeIndex = sr.readInt(in);
	}

	@Override
	public void writeBytes(OutputStream out) throws IOException
	{
		SerialWriter sw = new SerialWriter(SerialWriter.LITTLE_ENDIAN);
		sw.writeShort(out, (short)partitionLineX);
		sw.writeShort(out, (short)partitionLineY);
		sw.writeShort(out, (short)partitionDeltaX);
		sw.writeShort(out, (short)partitionDeltaY);
		for (int i = 0; i < 4; i++)
			sw.writeShort(out, (short)rightRect[i]);
		for (int i = 0; i < 4; i++)
			sw.writeShort(out, (short)leftRect[i]);
		sw.writeInt(out, rightNodeIndex);
		sw.writeInt(out, leftNodeIndex);
	}

}
