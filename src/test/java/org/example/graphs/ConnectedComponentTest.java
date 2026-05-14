package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConnectedComponentTest {

    @Test
    void test_countComponents_twoComponents() {
        assertEquals(2, ConnectedComponent.countComponents(5, new int[][]{{0,1},{1,2},{3,4}}));
    }

    @Test
    void test_countComponents_oneComponent() {
        assertEquals(1, ConnectedComponent.countComponents(4, new int[][]{{0,1},{1,2},{2,3}}));
    }

    @Test
    void test_countComponents_noEdges() {
        assertEquals(3, ConnectedComponent.countComponents(3, new int[][]{}));
    }
}
