/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.bsp;

import java.util.ArrayList;
import java.util.List;

import net.mtrop.doom.bsp.data.XNODBSPNode;
import net.mtrop.doom.bsp.data.XNODBSPSegment;
import net.mtrop.doom.bsp.data.XNODBSPSubsector;
import net.mtrop.doom.bsp.data.XNODBSPVertex;

/**
 * XNOD BSP Tree Abstraction.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public class XNODBSPTree implements XBSPTree<XNODBSPNode, XNODBSPSegment, XNODBSPSubsector>
{
	/** Nodes: List of Vertices. */
	private List<XNODBSPVertex> vertices;
	/** Nodes: List of Segments. */
	private List<XNODBSPSegment> segments;
	/** Nodes: List of Subsectors. */
	private List<XNODBSPSubsector> subsectors;
	/** Nodes: List of Nodes. */
	private List<XNODBSPNode> nodes;
	
	public XNODBSPTree()
	{
		vertices = new ArrayList<>(2048);
		segments = new ArrayList<>(1024);
		subsectors = new ArrayList<>(1024);
		nodes = new ArrayList<>(512);
	}

	/**
	 * @return the underlying list of vertices.
	 */
	public List<XNODBSPVertex> getVertices()
	{
		return vertices;
	}
	
	/**
	 * Replaces the list of vertices in the tree.
	 * Input objects are copied to the underlying list.
	 * @param vertices the new list of vertices.
	 */
	public void setVertices(Iterable<XNODBSPVertex> vertices)
	{
		this.vertices.clear();
		for (XNODBSPVertex obj : vertices)
			this.vertices.add(obj);
	}

	/**
	 * Adds a vertex to this tree.
	 * @param vertex the vertex to add.
	 */
	public void addVertex(XNODBSPVertex vertex)
	{
		vertices.add(vertex);
	}

	/**
	 * @return the amount of vertices in this tree.
	 */
	public int getVertexCount()
	{
		return vertices.size();
	}

	/**
	 * Gets the vertex at a specific index.
	 * @param i the desired index.
	 * @return the vertex at the index, or null if the index is out of range.
	 */
	public XNODBSPVertex getVertex(int i)
	{
		return vertices.get(i);
	}

	/**
	 * @return the underlying list of segments.
	 */
	public List<XNODBSPSegment> getSegments()
	{
		return segments;
	}

	/**
	 * Replaces the list of segments in the tree.
	 * Input objects are copied to the underlying list.
	 * @param segments the new list of segments.
	 */
	public void setSegments(Iterable<XNODBSPSegment> segments)
	{
		this.segments.clear();
		for (XNODBSPSegment obj : segments)
			this.segments.add(obj);
	}

	/**
	 * Adds a segment to this tree.
	 * @param segment the segment to add.
	 */
	public void addSegment(XNODBSPSegment segment)
	{
		segments.add(segment);
	}

	/**
	 * @return the amount of segments in this tree.
	 */
	public int getSegmentCount()
	{
		return segments.size();
	}

	/**
	 * Gets the segment at a specific index.
	 * @param i the desired index.
	 * @return the segment at the index, or null if the index is out of range.
	 */
	public XNODBSPSegment getSegment(int i)
	{
		return segments.get(i);
	}

	/**
	 * @return the underlying list of subsectors.
	 */
	public List<XNODBSPSubsector> getSubsectors()
	{
		return subsectors;
	}

	/**
	 * Replaces the list of subsectors in the tree.
	 * Input objects are copied to the underlying list.
	 * @param subsectors the new list of subsectors.
	 */
	public void setSubsectors(Iterable<XNODBSPSubsector> subsectors)
	{
		this.subsectors.clear();
		for (XNODBSPSubsector obj : subsectors)
			this.subsectors.add(obj);
	}

	/**
	 * Adds a subsector to this tree.
	 * @param subsector the subsector to add.
	 */
	public void addSubsector(XNODBSPSubsector subsector)
	{
		subsectors.add(subsector);
	}

	/**
	 * @return the amount of subsectors in this tree.
	 */
	public int getSubsectorCount()
	{
		return subsectors.size();
	}

	/**
	 * Gets the subsector at a specific index.
	 * @param i the desired index.
	 * @return the subsector at the index, or null if the index is out of range.
	 */
	public XNODBSPSubsector getSubsector(int i)
	{
		return subsectors.get(i);
	}

	/**
	 * @return the underlying list of nodes.
	 */
	public List<XNODBSPNode> getNodes()
	{
		return nodes;
	}

	/**
	 * Replaces the list of nodes in the tree.
	 * Input objects are copied to the underlying list.
	 * @param nodes the new list of nodes.
	 */
	public void setNodes(Iterable<XNODBSPNode> nodes)
	{
		this.nodes.clear();
		for (XNODBSPNode obj : nodes)
			this.nodes.add(obj);
	}

	/**
	 * Adds a node to this tree.
	 * @param node the node to add.
	 */
	public void addNode(XNODBSPNode node)
	{
		nodes.add(node);
	}

	/**
	 * @return the amount of nodes in this tree.
	 */
	public int getNodeCount()
	{
		return nodes.size();
	}

	/**
	 * Gets the node at a specific index.
	 * @param i the desired index.
	 * @return the node at the index, or null if the index is out of range.
	 */
	public XNODBSPNode getNode(int i)
	{
		return nodes.get(i);
	}

}
