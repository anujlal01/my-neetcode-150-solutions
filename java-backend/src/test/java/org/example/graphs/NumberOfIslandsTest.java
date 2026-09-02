package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NumberOfIslandsTest {

    @Test
    void test_numIslands_threeIslands() {
        char[][] grid = {
            {'1','1','0','0','0'},
            {'1','1','0','0','0'},
            {'0','0','1','0','0'},
            {'0','0','0','1','1'}
        };
        assertEquals(3, new NumberOfIslands().numIslands(grid));
    }

    @Test
    void test_numIslands_oneIsland() {
        char[][] grid = {
            {'1','1','1'},
            {'0','1','0'},
            {'1','1','1'}
        };
        assertEquals(1, new NumberOfIslands().numIslands(grid));
    }

    @Test
    void test_numIslands_noIsland() {
        char[][] grid = {{'0','0'},{'0','0'}};
        assertEquals(0, new NumberOfIslands().numIslands(grid));
    }
}
