package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class climbingStairsTest {

    @Test
    void test_climbStairsDP_twoSteps() {
        assertEquals(2, climbingStairs.climbStairsDP(2));
    }

    @Test
    void test_climbStairsDP_threeSteps() {
        assertEquals(3, climbingStairs.climbStairsDP(3));
    }

    @Test
    void test_climbStairsDP_oneStep() {
        assertEquals(1, climbingStairs.climbStairsDP(1));
    }
}
