package org.example.twopointers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class containeWithMostWaterTest {

    @Test
    void test_maxArea_typicalCase() {
        assertEquals(49, containeWithMostWater.maxArea(new int[]{1, 8, 6, 2, 5, 4, 8, 3, 7}));
    }

    @Test
    void test_maxArea_twoElements() {
        assertEquals(1, containeWithMostWater.maxArea(new int[]{1, 1}));
    }

    @Test
    void test_maxArea_increasingHeights() {
        assertEquals(4, containeWithMostWater.maxArea(new int[]{1, 2, 3, 4}));
    }
}
