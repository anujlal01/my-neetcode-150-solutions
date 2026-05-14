package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class rottenOrangesMinuteTest {

    @Test
    void test_orangesRotting_basicCase() {
        int[][] grid = {{2,1,1},{1,1,0},{0,1,1}};
        assertEquals(5, new rottenOrangesMinute().orangesRotting(grid));
    }

    @Test
    void test_orangesRotting_impossible() {
        int[][] grid = {{2,1,1},{0,1,1},{1,0,1}};
        assertEquals(-1, new rottenOrangesMinute().orangesRotting(grid));
    }

    @Test
    void test_orangesRotting_noFresh() {
        assertEquals(0, new rottenOrangesMinute().orangesRotting(new int[][]{{0,2}}));
    }
}
