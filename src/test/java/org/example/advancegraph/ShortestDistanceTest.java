package org.example.advancegraph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShortestDistanceTest {

    @Test
    void test_networkDelayTime_basicCase() {
        int[][] times = {{2,1,1},{2,3,1},{3,4,1}};
        assertEquals(2, ShortestDistance.networkDelayTime(times, 4, 2));
    }

    @Test
    void test_networkDelayTime_unreachable() {
        int[][] times = {{1,2,1}};
        assertEquals(-1, ShortestDistance.networkDelayTime(times, 2, 2));
    }

    @Test
    void test_networkDelayTime_singleNode() {
        assertEquals(0, ShortestDistance.networkDelayTime(new int[][]{}, 1, 1));
    }
}
