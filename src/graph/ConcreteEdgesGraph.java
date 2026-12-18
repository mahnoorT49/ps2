/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with String vertex labels, represented
 * as a set of vertex labels plus a list of immutable edges.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {
    
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();
    
    // Abstraction function:
    //   represents the weighted directed graph whose vertex labels are the
    //   strings in vertices, and which has an edge from e.getSource() to
    //   e.getTarget() with weight e.getWeight() for every Edge e in edges
    // Representation invariant:
    //   - vertices and edges are non-null, and contain no null elements
    //   - every edge's source and target are in vertices
    //   - every edge has weight > 0
    //   - no two edges have the same (source, target) pair
    // Safety from rep exposure:
    //   - vertices and edges are private and final
    //   - Edge is immutable, and String is immutable
    //   - vertices(), sources() and targets() return fresh copies
    //     (vertices() as an unmodifiable view of a copy)
    
    /**
     * Create an empty graph, with no vertices and no edges.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }
    
    /**
     * Check the rep invariant.
     * 
     * @throws AssertionError if the rep invariant is violated
     *         (only when assertions are enabled with -ea)
     */
    private void checkRep() {
        assert vertices != null && edges != null;
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            assert seenPairs.add(e.getSource() + "\u0000" + e.getTarget());
        }
    }
    
    /**
     * Add a vertex to this graph.
     * 
     * @param vertex - label of the new vertex
     * @return true if the graph did not already include this label (the
     *         vertex is now in the graph); false otherwise (graph unchanged)
     */
    @Override public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    /**
     * Add, change or remove the edge from source to target.
     * 
     * @param source - label of the source vertex
     * @param target - label of the target vertex
     * @param weight - nonnegative; if nonzero the edge exists afterwards with
     *        this weight (and both vertices are added if missing); if zero
     *        the edge no longer exists afterwards and vertices are kept
     * @return the previous weight of the edge, or 0 if there was none
     * @throws IllegalArgumentException if weight is negative
     */
    @Override public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }
        if (weight != 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }
    
    /**
     * Remove a vertex and every edge to or from it.
     * 
     * @param vertex - label of the vertex to remove
     * @return true if the graph included the vertex; false otherwise
     *         (graph unchanged)
     */
    @Override public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }
    
    /**
     * Get all the vertices of this graph.
     * 
     * @return an unmodifiable set of all vertex labels; later changes to
     *         the graph do not affect it
     */
    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    /**
     * Get the sources of edges into a vertex.
     * 
     * @param target - a label
     * @return a new map from each source label with an edge to target to the
     *         (positive) weight of that edge; empty if there are none
     */
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }
    
    /**
     * Get the targets of edges out of a vertex.
     * 
     * @param source - a label
     * @return a new map from each target label with an edge from source to
     *         the (positive) weight of that edge; empty if there are none
     */
    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }
    
    /**
     * Describe this graph.
     * 
     * @return the sorted vertex labels and the edges, e.g.
     *         "vertices: [a, b], edges: [a -> b (3)]"
     */
    @Override public String toString() {
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);
        return "vertices: " + sortedVertices + ", edges: " + edges;
    }
    
}

/**
 * A weighted directed edge between two vertices.
 * Immutable.
 * This class is internal to the rep of ConcreteEdgesGraph.
 */
class Edge {
    
    private final String source;
    private final String target;
    private final int weight;
    
    // Abstraction function:
    //   represents a directed edge from source to target with the given weight
    // Representation invariant:
    //   source and target are non-null, weight >= 0
    // Safety from rep exposure:
    //   all fields are private, final and immutable (String, int)
    
    /**
     * Make an edge.
     * 
     * @param source - label of the source vertex, non-null
     * @param target - label of the target vertex, non-null
     * @param weight - nonnegative weight of the edge
     * @throws IllegalArgumentException if source or target is null, or
     *         weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    /**
     * Check the rep invariant.
     * 
     * @throws AssertionError if the rep invariant is violated
     *         (only when assertions are enabled with -ea)
     */
    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }
    
    /**
     * Get the source.
     * 
     * @return the label of the source vertex of this edge
     */
    public String getSource() { return source; }
    
    /**
     * Get the target.
     * 
     * @return the label of the target vertex of this edge
     */
    public String getTarget() { return target; }
    
    /**
     * Get the weight.
     * 
     * @return the weight of this edge
     */
    public int getWeight() { return weight; }
    
    /**
     * Describe this edge.
     * 
     * @return "source -> target (weight)", e.g. "a -> b (3)"
     */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
    
}
