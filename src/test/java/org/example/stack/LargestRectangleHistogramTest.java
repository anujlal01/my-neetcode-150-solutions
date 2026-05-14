package org.example.stack;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LargestRectangleHistogramTest {

    @Test
    void test_largestRectangleArea_typicalCase() {
        LargestRectangleHistogram solution = new LargestRectangleHistogram();
        assertEquals(10, solution.largestRectangleArea(new int[]{2, 1, 5, 6, 2, 3}));
    }

    @Test
    void test_largestRectangleArea_twoElements() {
        LargestRectangleHistogram solution = new LargestRectangleHistogram();
        assertEquals(4, solution.largestRectangleArea(new int[]{2, 4}));
    }

    @Test
    void test_largestRectangleArea_singleBar() {
        LargestRectangleHistogram solution = new LargestRectangleHistogram();
        assertEquals(5, solution.largestRectangleArea(new int[]{5}));
    }
}
