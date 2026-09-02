package org.example.heap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class laststoneweightwithHeapTest {

    @Test
    void test_lastStoneWeightII_basicCase() {
        laststoneweightwithHeap solution = new laststoneweightwithHeap();
        assertEquals(1, solution.lastStoneWeightII(new int[]{2, 7, 4, 1, 8, 1}));
    }

    @Test
    void test_lastStoneWeightII_singleStone() {
        laststoneweightwithHeap solution = new laststoneweightwithHeap();
        assertEquals(1, solution.lastStoneWeightII(new int[]{1}));
    }

    @Test
    void test_lastStoneWeightII_twoEqualStones() {
        laststoneweightwithHeap solution = new laststoneweightwithHeap();
        assertEquals(0, solution.lastStoneWeightII(new int[]{5, 5}));
    }
}
