package org.example.MathOrGeometry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class setMatrixZerosTest {

    @Test
    void test_setZeroes_basicCase() {
        int[][] matrix = {{1,1,1},{1,0,1},{1,1,1}};
        setMatrixZeros.setZeroes(matrix);
        assertArrayEquals(new int[]{1,0,1}, matrix[0]);
        assertArrayEquals(new int[]{0,0,0}, matrix[1]);
    }

    @Test
    void test_setZeroes_noZero() {
        int[][] matrix = {{1,2},{3,4}};
        setMatrixZeros.setZeroes(matrix);
        assertArrayEquals(new int[]{1,2}, matrix[0]);
    }

    @Test
    void test_setZeroes_cornerZero() {
        int[][] matrix = {{0,1},{1,1}};
        setMatrixZeros.setZeroes(matrix);
        assertArrayEquals(new int[]{0,0}, matrix[0]);
        assertEquals(0, matrix[1][0]);
    }
}
