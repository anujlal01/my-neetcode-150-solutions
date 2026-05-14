package org.example.heap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KclosestPointToOriginTest {

    @Test
    void test_kClosest_kEqualOne() {
        KclosestPointToOrigin solution = new KclosestPointToOrigin();
        int[][] result = solution.kClosest(new int[][]{{1, 3}, {-2, 2}}, 1);
        assertEquals(1, result.length);
        assertArrayEquals(new int[]{-2, 2}, result[0]);
    }

    @Test
    void test_kClosest_kEqualTwo() {
        KclosestPointToOrigin solution = new KclosestPointToOrigin();
        int[][] result = solution.kClosest(new int[][]{{3, 3}, {5, -1}, {-2, 4}}, 2);
        assertEquals(2, result.length);
    }

    @Test
    void test_kClosest_singlePoint() {
        KclosestPointToOrigin solution = new KclosestPointToOrigin();
        int[][] result = solution.kClosest(new int[][]{{1, 1}}, 1);
        assertArrayEquals(new int[]{1, 1}, result[0]);
    }
}
