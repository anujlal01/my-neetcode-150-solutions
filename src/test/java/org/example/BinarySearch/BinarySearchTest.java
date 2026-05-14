package org.example.BinarySearch;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BinarySearchTest {

    @Test
    void test_search_targetFound() {
        BinarySearch solution = new BinarySearch();
        assertEquals(4, solution.search(new int[]{-1, 0, 3, 5, 9, 12}, 9));
    }

    @Test
    void test_search_targetNotFound() {
        BinarySearch solution = new BinarySearch();
        assertEquals(-1, solution.search(new int[]{-1, 0, 3, 5, 9, 12}, 2));
    }

    @Test
    void test_search_emptyArray() {
        BinarySearch solution = new BinarySearch();
        assertEquals(-1, solution.search(new int[]{}, 5));
    }
}
