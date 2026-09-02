package org.example.BinarySearch;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MedianOfTwoSortedArrayTest {

    @Test
    void test_findMedianSortedArrays_oddTotal() {
        MedianOfTwoSortedArray solution = new MedianOfTwoSortedArray();
        assertEquals(2.0, solution.findMedianSortedArrays(new int[]{1, 3}, new int[]{2}));
    }

    @Test
    void test_findMedianSortedArrays_evenTotal() {
        MedianOfTwoSortedArray solution = new MedianOfTwoSortedArray();
        assertEquals(2.5, solution.findMedianSortedArrays(new int[]{1, 2}, new int[]{3, 4}));
    }

    @Test
    void test_findMedianSortedArrays_emptyFirst() {
        MedianOfTwoSortedArray solution = new MedianOfTwoSortedArray();
        assertEquals(1.0, solution.findMedianSortedArrays(new int[]{}, new int[]{1}));
    }
}
