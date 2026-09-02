package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CloneGraphTest {

    @Test
    void test_cloneGraph_nullNode() {
        CloneGraph solution = new CloneGraph();
        assertNull(solution.cloneGraph(null));
    }

    @Test
    void test_cloneGraph_singleNode() {
        CloneGraph solution = new CloneGraph();
        CloneGraph.Node node = new CloneGraph.Node(1);
        CloneGraph.Node clone = solution.cloneGraph(node);
        assertNotSame(node, clone);
        assertEquals(1, clone.val);
    }

    @Test
    void test_cloneGraph_twoNodes() {
        CloneGraph solution = new CloneGraph();
        CloneGraph.Node n1 = new CloneGraph.Node(1);
        CloneGraph.Node n2 = new CloneGraph.Node(2);
        n1.neighbors.add(n2);
        n2.neighbors.add(n1);
        CloneGraph.Node clone = solution.cloneGraph(n1);
        assertNotSame(n1, clone);
        assertEquals(1, clone.val);
        assertEquals(2, clone.neighbors.get(0).val);
    }
}
