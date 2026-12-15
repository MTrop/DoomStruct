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
import net.mtrop.doom.bsp.data.CommonSubsector;
import net.mtrop.doom.bsp.data.XNODBSPVertex;
import net.mtrop.doom.bsp.data.XNODSegment;

/**
 * X-BSP Tree Abstraction.
 * @param <N> a {@link BSPNode} type.
 * @param <G> a {@link XNODSegment} type. 
 * @param <S> a {@link CommonSubsector} type.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public interface XBSPTree<N extends BSPNode, G extends XNODSegment, S extends CommonSubsector> extends BSPTree<N, G, S>
{
	/**
	 * @return the underlying list of vertices.
	 */
	List<XNODBSPVertex> getVertices();

	/**
	 * Replaces the list of vertices in the tree.
	 * Input objects are copied to the underlying list.
	 * @param vertices the new list of vertices.
	 */
	void setVertices(Iterable<XNODBSPVertex> vertices);

	/**
	 * Adds a vertex to this tree.
	 * @param vertex the vertex to add.
	 */
	void addVertex(XNODBSPVertex vertex);

	/**
	 * @return the amount of vertices in this tree.
	 */
	int getVertexCount();

	/**
	 * Gets the vertex at a specific index.
	 * @param i the desired index.
	 * @return the vertex at the index, or null if the index is out of range.
	 */
	XNODBSPVertex getVertex(int i);
	
}
