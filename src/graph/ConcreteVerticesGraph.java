/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with String vertex labels, represented
 * as a list of mutable Vertex objects, each holding its outgoing edges.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {
    
    private final List<Vertex> vertices = new ArrayList<>();
    
    // Abstraction function:
    //   represents the weighted directed graph whose vertex labels are the
    //   labels of the Vertex objects in vertices, with an edge from vertex v
    //   to label t of weight w whenever v's outgoing map contains t -> w
    // Representation invariant:
    //   - vertices is non-null and has no null elements
    //   - vertex labels are distinct
    //   - every outgoing edge's target label is the label of a vertex in vertices
    //     (Vertex itself guarantees weights > 0)
    // Safety from rep exposure:
    //   - vertices is private and final
    //   - Vertex objects are never returned to clients
    //   - vertices(), sources() and targets() return fresh copies
    
    /**
     * Create an empty graph, with no vertices and no edges.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }
    
    /**
     * Check the rep invariant.
     * 
     * @throws AssertionError if the rep invariant is violated
     *         (only when assertions are enabled with -ea)
     */
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            assert labels.add(v.getLabel());
        }
        for (Vertex v : vertices) {
            for (String t : v.targets().keySet()) {
                assert labels.contains(t);
            }
        }
    }
    
    /**
     * Look up a vertex by label.
     * 
     * @param label - a vertex label
     * @return the Vertex with this label, or null if the graph has none
     */
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }
    
    /**
     * Add a vertex to this graph.
     * 
     * @param vertex - label of the new vertex
     * @return true if the graph did not already include this label (the
     *         vertex is now in the graph); false otherwise (graph unchanged)
     */
    @Override public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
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
        if (weight == 0) {
            Vertex s = find(source);
            return s == null ? 0 : s.setTarget(target, 0);
        }
        add(source);
        add(target);
        int previous = find(source).setTarget(target, weight);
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
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0);
        }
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
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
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
        for (Vertex v : vertices) {
            Integer w = v.targets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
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
        Vertex v = find(source);
        return v == null ? new HashMap<>() : v.targets();
    }
    
    /**
     * Describe this graph.
     * 
     * @return one line per vertex, sorted by label, e.g. "a -> {b=3}"
     */
    @Override public String toString() {
        List<Vertex> sorted = new ArrayList<>(vertices);
        sorted.sort((x, y) -> x.getLabel().compareTo(y.getLabel()));
        StringBuilder sb = new StringBuilder();
        for (Vertex v : sorted) {
            sb.append(v).append("\n");
        }
        return sb.toString();
    }
    
}

/**
 * A vertex together with its outgoing weighted edges.
 * Mutable.
 * This class is internal to the rep of ConcreteVerticesGraph.
 */
class Vertex {
    
    private final String label;
    private final Map<String, Integer> outgoing = new HashMap<>();
    
    // Abstraction function:
    //   represents a vertex named label, with an edge to each key t in
    //   outgoing, whose weight is outgoing.get(t)
    // Representation invariant:
    //   label is non-null; outgoing has non-null keys and weights > 0
    // Safety from rep exposure:
    //   label is private, final and immutable; outgoing is private and final
    //   and targets() returns a copy
    
    /**
     * Make a vertex with no outgoing edges.
     * 
     * @param label - non-null label of this vertex
     */
    public Vertex(String label) {
        this.label = label;
        checkRep();
    }
    
    /**
     * Check the rep invariant.
     * 
     * @throws AssertionError if the rep invariant is violated
     *         (only when assertions are enabled with -ea)
     */
    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : outgoing.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() > 0;
        }
    }
    
    /**
     * Get the label.
     * 
     * @return the label of this vertex
     */
    public String getLabel() { return label; }
    
    /**
     * Add, update or remove an outgoing edge.
     * 
     * @param target - label of the target vertex
     * @param weight - nonnegative; if zero, the edge to target is removed
     * @return the previous weight of the edge, or 0 if there was none
     */
    public int setTarget(String target, int weight) {
        Integer previous = weight == 0 ? outgoing.remove(target)
                                       : outgoing.put(target, weight);
        checkRep();
        return previous == null ? 0 : previous;
    }
    
    /**
     * Get the outgoing edges.
     * 
     * @return a new map from target labels to edge weights; changing it
     *         does not change this vertex
     */
    public Map<String, Integer> targets() {
        return new HashMap<>(outgoing);
    }
    
    /**
     * Describe this vertex.
     * 
     * @return the label and its outgoing edges, e.g. "a -> {b=3, c=1}"
     */
    @Override public String toString() {
        return label + " -> " + outgoing;
    }
    
}
