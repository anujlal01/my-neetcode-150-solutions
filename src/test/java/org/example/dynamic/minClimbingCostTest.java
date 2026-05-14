package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class minClimbingCostTest {

    @Test
    void test_minCost_basicCase() {
        assertEquals(15, minClimbingCost.minCost(new int[]{10,15,20}));
    }

    @Test
    void test_minCost_longerCase() {
        assertEquals(6, minClimbingCost.minCost(new int[]{1,100,1,1,1,100,1,1,100,1}));
    }

    @Test
    void test_minCost_twoSteps() {
        assertEquals(1, minClimbingCost.minCost(new int[]{1,2}));
    }
}
