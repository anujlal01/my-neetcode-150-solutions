package org.example.miscDSA;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MinObstacleTest {

    @Test
    void test_minimumObstacles_basicCase() {
        int[][] grid = {{0,1,1},{1,1,0},{1,1,0}};
        assertEquals(2, new MinObstacle().minimumObstacles(grid));
    }

    @Test
    void test_minimumObstacles_noObstacles() {
        int[][] grid = {{0,0,0},{0,0,0},{0,0,0}};
        assertEquals(0, new MinObstacle().minimumObstacles(grid));
    }

    @Test
    void test_minimumObstacles_singleCell() {
        assertEquals(0, new MinObstacle().minimumObstacles(new int[][]{{0}}));
    }
}
