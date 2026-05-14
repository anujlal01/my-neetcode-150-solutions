package org.example.advancegraph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MinCostToConnectAllPointsTest {

    @Test
    void test_minCostConnectPoints_basicCase() {
        int[][] points = {{0,0},{2,2},{3,10},{5,2},{7,0}};
        assertEquals(20, MinCostToConnectAllPoints.minCostConnectPoints(points));
    }

    @Test
    void test_minCostConnectPoints_singlePoint() {
        assertEquals(0, MinCostToConnectAllPoints.minCostConnectPoints(new int[][]{{0,0}}));
    }

    @Test
    void test_minCostConnectPoints_twoPoints() {
        assertEquals(4, MinCostToConnectAllPoints.minCostConnectPoints(new int[][]{{0,0},{2,2}}));
    }
}
