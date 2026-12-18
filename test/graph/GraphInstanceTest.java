/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {
    
    // Testing strategy (black box, from the Graph spec only)
    //
    // add(vertex):
    //   partition on graph before the call:
    //     empty; non-empty without vertex; already contains vertex;
    //     already contains vertex and that vertex has edges
    //   partition on return value: true, false
    //   boundary: empty-string label
    //
    // set(source, target, weight):
    //   partition on weight: 0; 1 (smallest positive); > 1; Integer.MAX_VALUE
    //   partition on edge source->target before the call: absent, present
    //   partition on vertices before the call:
    //     neither exists; only source exists; only target exists; both exist
    //   partition on source/target: source != target; source == target
    //   partition on other edges: none; some exist (must be unaffected)
    //   cover the product of {weight = 0, weight > 0} x {edge absent, present}
    //
    // remove(vertex):
    //   partition on vertex: absent; present with no edges;
    //     present with only outgoing edges; only incoming edges;
    //     both incoming and outgoing edges; with a self-loop
    //   partition on return value: true, false
    //   partition on other edges: unaffected by the removal
    //
    // vertices():
    //   partition on number of vertices: 0, 1, > 1
    //   partition on modification of result: unmodifiable
    //
    // sources(target) and targets(source):
    //   partition on argument vertex: absent; present with 0 edges;
    //     1 edge; > 1 edges (in the relevant direction)
    //   partition on direction: edge into the vertex; edge out of the vertex
    //   partition on history: edge added; weight updated; edge removed
    //     by weight 0; vertex at the other end removed
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    // ---- add() ----
    
    @Test
    public void testAddCoversEmptyGraphReturnsTrue() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("a"));
        assertEquals(Set.of("a"), g.vertices());
    }
    
    @Test
    public void testAddCoversNonEmptyGraphNewVertexReturnsTrue() {
        Graph<String> g = emptyInstance();
        g.add("a");
        assertTrue(g.add("b"));
        assertEquals(Set.of("a", "b"), g.vertices());
    }
    
    @Test
    public void testAddCoversExistingVertexReturnsFalse() {
        Graph<String> g = emptyInstance();
        g.add("a");
        assertFalse(g.add("a"));
        assertEquals(Set.of("a"), g.vertices());
    }
    
    @Test
    public void testAddCoversExistingVertexWithEdgesKeepsEdges() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 3);
        assertFalse(g.add("a"));
        assertEquals(Map.of("b", 3), g.targets("a"));
    }
    
    @Test
    public void testAddCoversEmptyStringLabel() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add(""));
        assertFalse(g.add(""));
        assertEquals(Set.of(""), g.vertices());
    }
    
    // ---- set() ----
    
    @Test
    public void testSetCoversWeightPositiveEdgeAbsentNeitherVertexExists() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("a", "b", 3));
        assertEquals(Set.of("a", "b"), g.vertices());
        assertEquals(Map.of("b", 3), g.targets("a"));
        assertEquals(Map.of("a", 3), g.sources("b"));
    }
    
    @Test
    public void testSetCoversOnlySourceExists() {
        Graph<String> g = emptyInstance();
        g.add("a");
        assertEquals(0, g.set("a", "b", 2));
        assertEquals(Set.of("a", "b"), g.vertices());
        assertEquals(Map.of("b", 2), g.targets("a"));
    }
    
    @Test
    public void testSetCoversOnlyTargetExists() {
        Graph<String> g = emptyInstance();
        g.add("b");
        assertEquals(0, g.set("a", "b", 2));
        assertEquals(Set.of("a", "b"), g.vertices());
        assertEquals(Map.of("a", 2), g.sources("b"));
    }
    
    @Test
    public void testSetCoversBothVerticesExist() {
        Graph<String> g = emptyInstance();
        g.add("a");
        g.add("b");
        assertEquals(0, g.set("a", "b", 2));
        assertEquals(Set.of("a", "b"), g.vertices());
        assertEquals(Map.of("b", 2), g.targets("a"));
    }
    
    @Test
    public void testSetCoversWeightPositiveEdgePresentUpdatesWeight() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 3);
        assertEquals(3, g.set("a", "b", 5));
        assertEquals(Map.of("b", 5), g.targets("a"));
        assertEquals(Map.of("a", 5), g.sources("b"));
    }
    
    @Test
    public void testSetCoversWeightZeroEdgePresentRemovesEdgeKeepsVertices() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 3);
        assertEquals(3, g.set("a", "b", 0));
        assertEquals(Set.of("a", "b"), g.vertices());
        assertEquals(Collections.emptyMap(), g.targets("a"));
        assertEquals(Collections.emptyMap(), g.sources("b"));
    }
    
    @Test
    public void testSetCoversWeightZeroEdgeAbsentLeavesGraphUnchanged() {
        Graph<String> g = emptyInstance();
        g.add("a");
        assertEquals(0, g.set("a", "b", 0));
        assertEquals(Set.of("a"), g.vertices());
        assertEquals(Collections.emptyMap(), g.targets("a"));
    }
    
    @Test
    public void testSetCoversWeightBoundaries() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("a", "b", 1));
        assertEquals(Map.of("b", 1), g.targets("a"));
        assertEquals(1, g.set("a", "b", Integer.MAX_VALUE));
        assertEquals(Map.of("b", Integer.MAX_VALUE), g.targets("a"));
    }
    
    @Test
    public void testSetCoversSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("a", "a", 4));
        assertEquals(Set.of("a"), g.vertices());
        assertEquals(Map.of("a", 4), g.targets("a"));
        assertEquals(Map.of("a", 4), g.sources("a"));
    }
    
    @Test
    public void testSetCoversDirectionMattersAndOtherEdgesUnaffected() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        g.set("b", "a", 2);
        g.set("a", "c", 3);
        assertEquals(1, g.set("a", "b", 7));
        assertEquals(Map.of("b", 7, "c", 3), g.targets("a"));
        assertEquals(Map.of("a", 2), g.targets("b"));
    }
    
    // ---- remove() ----
    
    @Test
    public void testRemoveCoversAbsentVertexReturnsFalse() {
        Graph<String> g = emptyInstance();
        g.add("a");
        assertFalse(g.remove("z"));
        assertEquals(Set.of("a"), g.vertices());
    }
    
    @Test
    public void testRemoveCoversVertexWithNoEdges() {
        Graph<String> g = emptyInstance();
        g.add("a");
        g.add("b");
        assertTrue(g.remove("a"));
        assertEquals(Set.of("b"), g.vertices());
    }
    
    @Test
    public void testRemoveCoversOnlyOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        assertTrue(g.remove("a"));
        assertEquals(Set.of("b"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("b"));
    }
    
    @Test
    public void testRemoveCoversOnlyIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        assertTrue(g.remove("b"));
        assertEquals(Set.of("a"), g.vertices());
        assertEquals(Collections.emptyMap(), g.targets("a"));
    }
    
    @Test
    public void testRemoveCoversIncomingAndOutgoingEdgesOtherEdgesUnaffected() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        g.set("b", "c", 2);
        g.set("c", "a", 3);
        assertTrue(g.remove("b"));
        assertEquals(Set.of("a", "c"), g.vertices());
        assertEquals(Collections.emptyMap(), g.targets("a"));
        assertEquals(Collections.emptyMap(), g.sources("c"));
        assertEquals(Map.of("a", 3), g.targets("c"));
    }
    
    @Test
    public void testRemoveCoversSelfLoop() {
        Graph<String> g = emptyInstance();
        g.set("a", "a", 1);
        assertTrue(g.remove("a"));
        assertEquals(Collections.emptySet(), g.vertices());
    }
    
    // ---- vertices() ----
    
    @Test
    public void testVerticesCoversOneVertex() {
        Graph<String> g = emptyInstance();
        g.add("a");
        assertEquals(Set.of("a"), g.vertices());
    }
    
    @Test
    public void testVerticesCoversManyVertices() {
        Graph<String> g = emptyInstance();
        g.add("a");
        g.add("b");
        g.set("c", "d", 1);
        assertEquals(Set.of("a", "b", "c", "d"), g.vertices());
    }
    
    @Test(expected=UnsupportedOperationException.class)
    public void testVerticesCoversUnmodifiableResult() {
        Graph<String> g = emptyInstance();
        g.add("a");
        g.vertices().add("b");
    }
    
    // ---- sources() and targets() ----
    
    @Test
    public void testSourcesAndTargetsCoverAbsentVertex() {
        Graph<String> g = emptyInstance();
        assertEquals(Collections.emptyMap(), g.sources("x"));
        assertEquals(Collections.emptyMap(), g.targets("x"));
    }
    
    @Test
    public void testSourcesAndTargetsCoverVertexWithZeroEdges() {
        Graph<String> g = emptyInstance();
        g.add("a");
        assertEquals(Collections.emptyMap(), g.sources("a"));
        assertEquals(Collections.emptyMap(), g.targets("a"));
    }
    
    @Test
    public void testSourcesAndTargetsCoverOneEdgeDirectionMatters() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        assertEquals(Map.of("b", 1), g.targets("a"));
        assertEquals(Map.of("a", 1), g.sources("b"));
        assertEquals(Collections.emptyMap(), g.sources("a"));
        assertEquals(Collections.emptyMap(), g.targets("b"));
    }
    
    @Test
    public void testSourcesCoversManyEdges() {
        Graph<String> g = emptyInstance();
        g.set("a", "c", 1);
        g.set("b", "c", 2);
        assertEquals(Map.of("a", 1, "b", 2), g.sources("c"));
    }
    
    @Test
    public void testTargetsCoversManyEdges() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        g.set("a", "c", 2);
        assertEquals(Map.of("b", 1, "c", 2), g.targets("a"));
    }
    
    @Test
    public void testSourcesAndTargetsCoverEdgeRemovedByWeightZero() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        g.set("a", "c", 2);
        g.set("a", "b", 0);
        assertEquals(Map.of("c", 2), g.targets("a"));
        assertEquals(Collections.emptyMap(), g.sources("b"));
    }
    
    @Test
    public void testSourcesAndTargetsCoverOtherEndVertexRemoved() {
        Graph<String> g = emptyInstance();
        g.set("a", "b", 1);
        g.set("a", "c", 2);
        g.remove("b");
        assertEquals(Map.of("c", 2), g.targets("a"));
    }
    
}
