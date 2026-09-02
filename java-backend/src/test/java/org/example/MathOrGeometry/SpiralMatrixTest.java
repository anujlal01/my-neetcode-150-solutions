package org.example.MathOrGeometry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

class SpiralMatrixTest {

    @Test
    void test_spiralOrder_basicCase() {
        int[][] matrix = {{1,2,3},{4,5,6},{7,8,9}};
        assertEquals(Arrays.asList(1,2,3,6,9,8,7,4,5), SpiralMatrix.spiralOrder(matrix));
    }

    @Test
    void test_spiralOrder_singleRow() {
        assertEquals(Arrays.asList(1,2,3), SpiralMatrix.spiralOrder(new int[][]{{1,2,3}}));
    }

    @Test
    void test_spiralOrder_singleCell() {
        assertEquals(List.of(1), SpiralMatrix.spiralOrder(new int[][]{{1}}));
    }
}
