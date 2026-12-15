/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp;

import java.util.List;

import net.mtrop.doom.bsp.data.BSPNode;
import net.mtrop.doom.bsp.data.CommonSegment;
import net.mtrop.doom.bsp.data.CommonSubsector;

/**
 * BSP Tree Abstraction.
 * <p>If you are looking for the base implementation, look for {@link DoomBSPTree}. 
 * @param <N> a {@link BSPNode} type.
 * @param <G> a {@link CommonSegment} type. 
 * @param <S> a {@link CommonSubsector} type.
 * @author Matthew Tropiano
 * @since 2.23.0, this is now an interface.
 */
public interface BSPTree<N extends BSPNode, G extends CommonSegment, S extends CommonSubsector>
{
	/**
	 * @return the underlying list of segments.
	 */
	List<G> getSegments();

	/**
	 * Replaces the list of segments in the tree.
	 * Input objects are copied to the underlying list.
	 * @param segments the new list of segments.
	 */
	void setSegments(Iterable<G> segments);

	/**
	 * Adds a segment to this tree.
	 * @param segment the segment to add.
	 */
	void addSegment(G segment);

	/**
	 * @return the amount of segments in this tree.
	 */
	int getSegmentCount();	

	/**
	 * Gets the segment at a specific index.
	 * @param i the desired index.
	 * @return the segment at the index, or null if the index is out of range.
	 */
	G getSegment(int i);

	/**
	 * @return the underlying list of subsectors.
	 */
	List<S> getSubsectors();

	/**
	 * Replaces the list of subsectors in the tree.
	 * Input objects are copied to the underlying list.
	 * @param subsectors the new list of subsectors.
	 */
	void setSubsectors(Iterable<S> subsectors);

	/**
	 * Adds a subsector to this tree.
	 * @param subsector the subsector to add.
	 */
	void addSubsector(S subsector);

	/**
	 * @return the amount of subsectors in this tree.
	 */
	int getSubsectorCount();

	/**
	 * Gets the subsector at a specific index.
	 * @param i the desired index.
	 * @return the subsector at the index, or null if the index is out of range.
	 */
	S getSubsector(int i);

	/**
	 * @return the underlying list of nodes.
	 */
	List<N> getNodes();

	/**
	 * Replaces the list of nodes in the tree.
	 * Input objects are copied to the underlying list.
	 * @param nodes the new list of nodes.
	 */
	void setNodes(Iterable<N> nodes);

	/**
	 * Adds a node to this tree.
	 * @param node the node to add.
	 */
	void addNode(N node);

	/**
	 * @return the amount of nodes in this tree.
	 */
	int getNodeCount();

	/**
	 * Gets the node at a specific index.
	 * @param i the desired index.
	 * @return the node at the index, or null if the index is out of range.
	 */
	N getNode(int i);

}
