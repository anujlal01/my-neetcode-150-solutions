package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MatrixPathTest {

    @Test
    void test_getTotalCountOfPaths_twoByTwo() {
        assertEquals(2, MatrixPath.getTotalCountOfPaths(2, 2, 0, 0, 1, 1));
    }

    @Test
    void test_getTotalCountOfPaths_singleCell() {
        assertEquals(1, MatrixPath.getTotalCountOfPaths(1, 1, 0, 0, 0, 0));
    }

    @Test
    void test_getTotalCountOfPaths_threeByThree() {
        assertEquals(6, MatrixPath.getTotalCountOfPaths(3, 3, 0, 0, 2, 2));
    }
}
