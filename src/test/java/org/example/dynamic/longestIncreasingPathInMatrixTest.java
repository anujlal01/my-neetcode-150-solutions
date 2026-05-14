package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class longestIncreasingPathInMatrixTest {

    @Test
    void test_longestIncreasingPath_basicCase() {
        int[][] matrix = {{9,9,4},{6,6,8},{2,1,1}};
        assertEquals(4, new longestIncreasingPathInMatrix().longestIncreasingPath(matrix));
    }

    @Test
    void test_longestIncreasingPath_singleCell() {
        assertEquals(1, new longestIncreasingPathInMatrix().longestIncreasingPath(new int[][]{{1}}));
    }

    @Test
    void test_longestIncreasingPath_strictlyIncreasing() {
        int[][] matrix = {{1,2,3},{4,5,6},{7,8,9}};
        assertEquals(5, new longestIncreasingPathInMatrix().longestIncreasingPath(matrix));
    }
}
