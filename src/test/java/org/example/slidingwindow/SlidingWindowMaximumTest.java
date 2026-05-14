package org.example.slidingwindow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SlidingWindowMaximumTest {

    @Test
    void test_maxSlidingWindow_typicalCase() {
        SlidingWindowMaximum solution = new SlidingWindowMaximum();
        assertArrayEquals(new int[]{3, 3, 5, 5, 6, 7},
                solution.maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3));
    }

    @Test
    void test_maxSlidingWindow_kEqualsOne() {
        SlidingWindowMaximum solution = new SlidingWindowMaximum();
        assertArrayEquals(new int[]{1, 3, -1},
                solution.maxSlidingWindow(new int[]{1, 3, -1}, 1));
    }

    @Test
    void test_maxSlidingWindow_kEqualsLength() {
        SlidingWindowMaximum solution = new SlidingWindowMaximum();
        assertArrayEquals(new int[]{3},
                solution.maxSlidingWindow(new int[]{1, 3, 2}, 3));
    }
}
