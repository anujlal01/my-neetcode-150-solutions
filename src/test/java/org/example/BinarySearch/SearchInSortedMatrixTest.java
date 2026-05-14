package org.example.BinarySearch;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SearchInSortedMatrixTest {

    @Test
    void test_searchMatrix_targetFound() {
        SearchInSortedMatrix solution = new SearchInSortedMatrix();
        assertTrue(solution.searchMatrix(
                new int[][]{{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}}, 3));
    }

    @Test
    void test_searchMatrix_targetNotFound() {
        SearchInSortedMatrix solution = new SearchInSortedMatrix();
        assertFalse(solution.searchMatrix(
                new int[][]{{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}}, 13));
    }

    @Test
    void test_searchMatrix_singleCell() {
        SearchInSortedMatrix solution = new SearchInSortedMatrix();
        assertTrue(solution.searchMatrix(new int[][]{{5}}, 5));
    }
}
