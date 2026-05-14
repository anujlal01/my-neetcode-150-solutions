package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MaxAreaOfIslandTest {

    @Test
    void test_maxAreaOfIsland_basicCase() {
        int[][] grid = {
            {0,0,1,0,0,0,0,1,0,0,0,0,0},
            {0,0,0,0,0,0,0,1,1,1,0,0,0},
            {0,1,1,0,1,0,0,0,0,0,0,0,0},
            {0,1,0,0,1,1,0,0,1,0,1,0,0},
            {0,1,0,0,1,1,0,0,1,1,1,0,0},
            {0,0,0,0,0,0,0,0,0,0,1,0,0},
            {0,0,0,0,0,0,0,1,1,1,0,0,0},
            {0,0,0,0,0,0,0,1,1,0,0,0,0}
        };
        assertEquals(6, new MaxAreaOfIsland().maxAreaOfIsland(grid));
    }

    @Test
    void test_maxAreaOfIsland_noIsland() {
        assertEquals(0, new MaxAreaOfIsland().maxAreaOfIsland(new int[][]{{0,0,0},{0,0,0}}));
    }

    @Test
    void test_maxAreaOfIsland_singleCell() {
        assertEquals(1, new MaxAreaOfIsland().maxAreaOfIsland(new int[][]{{1}}));
    }
}
