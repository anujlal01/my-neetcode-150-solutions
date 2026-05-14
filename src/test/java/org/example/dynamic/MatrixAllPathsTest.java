package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class MatrixAllPathsTest {

    @Test
    void test_allPaths_twoByTwo() {
        List<?> result = MatrixAllPaths.allPaths(2, 2, 0, 0, 1, 1);
        assertEquals(2, result.size());
    }

    @Test
    void test_allPaths_singleCell() {
        List<?> result = MatrixAllPaths.allPaths(1, 1, 0, 0, 0, 0);
        assertEquals(1, result.size());
    }

    @Test
    void test_allPaths_threeByThree() {
        List<?> result = MatrixAllPaths.allPaths(3, 3, 0, 0, 2, 2);
        assertEquals(6, result.size());
    }
}
