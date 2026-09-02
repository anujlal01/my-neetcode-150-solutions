package org.example.heap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LastStoneWeightTest {

    @Test
    void test_lastStoneWeightII_basicCase() {
        LastStoneWeight solution = new LastStoneWeight();
        assertEquals(1, solution.lastStoneWeightII(new int[]{2, 7, 4, 1, 8, 1}));
    }

    @Test
    void test_lastStoneWeightII_singleStone() {
        LastStoneWeight solution = new LastStoneWeight();
        assertEquals(1, solution.lastStoneWeightII(new int[]{1}));
    }

    @Test
    void test_lastStoneWeightII_equalStones() {
        LastStoneWeight solution = new LastStoneWeight();
        assertEquals(0, solution.lastStoneWeightII(new int[]{3, 3}));
    }
}
