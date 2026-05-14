package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GraphValidTreeTest {

    @Test
    void test_validTree_isValid() {
        assertTrue(GraphValidTree.validTree(5, new int[][]{{0,1},{0,2},{0,3},{1,4}}));
    }

    @Test
    void test_validTree_hasCycle() {
        assertFalse(GraphValidTree.validTree(5, new int[][]{{0,1},{1,2},{2,3},{1,3},{1,4}}));
    }

    @Test
    void test_validTree_singleNode() {
        assertTrue(GraphValidTree.validTree(1, new int[][]{}));
    }
}
