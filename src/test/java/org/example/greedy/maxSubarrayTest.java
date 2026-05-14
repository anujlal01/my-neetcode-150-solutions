package org.example.greedy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class maxSubarrayTest {

    @Test
    void test_maxSubArray_basicCase() {
        assertEquals(6, maxSubarray.maxSubArray(new int[]{-2,1,-3,4,-1,2,1,-5,4}));
    }

    @Test
    void test_maxSubArray_allNegative() {
        assertEquals(-1, maxSubarray.maxSubArray(new int[]{-5,-3,-1,-4}));
    }

    @Test
    void test_maxSubArray_singleElement() {
        assertEquals(42, maxSubarray.maxSubArray(new int[]{42}));
    }
}
