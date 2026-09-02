package org.example.BinarySearch;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class rotatedArraySearchTest {

    @Test
    void test_search_targetInLeftHalf() {
        rotatedArraySearch solution = new rotatedArraySearch();
        assertEquals(4, solution.search(new int[]{4, 5, 6, 7, 0, 1, 2}, 0));
    }

    @Test
    void test_search_targetNotFound() {
        rotatedArraySearch solution = new rotatedArraySearch();
        assertEquals(-1, solution.search(new int[]{4, 5, 6, 7, 0, 1, 2}, 3));
    }

    @Test
    void test_search_singleElement() {
        rotatedArraySearch solution = new rotatedArraySearch();
        assertEquals(0, solution.search(new int[]{1}, 1));
    }
}
