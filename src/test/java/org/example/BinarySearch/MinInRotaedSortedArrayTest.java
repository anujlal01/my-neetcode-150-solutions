package org.example.BinarySearch;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MinInRotaedSortedArrayTest {

    @Test
    void test_findMin_rotated() {
        MinInRotaedSortedArray solution = new MinInRotaedSortedArray();
        assertEquals(1, solution.findMin(new int[]{3, 4, 5, 1, 2}));
    }

    @Test
    void test_findMin_rotatedMore() {
        MinInRotaedSortedArray solution = new MinInRotaedSortedArray();
        assertEquals(0, solution.findMin(new int[]{4, 5, 6, 7, 0, 1, 2}));
    }

    @Test
    void test_findMin_singleElement() {
        MinInRotaedSortedArray solution = new MinInRotaedSortedArray();
        assertEquals(1, solution.findMin(new int[]{1}));
    }
}
