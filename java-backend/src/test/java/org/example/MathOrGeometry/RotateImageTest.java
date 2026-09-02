package org.example.MathOrGeometry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RotateImageTest {

    @Test
    void test_rotate_twoByTwo() {
        int[][] matrix = {{1,2},{3,4}};
        RotateImage.rotate(matrix);
        assertArrayEquals(new int[]{3,1}, matrix[0]);
        assertArrayEquals(new int[]{4,2}, matrix[1]);
    }

    @Test
    void test_rotate_threeByThree() {
        int[][] matrix = {{1,2,3},{4,5,6},{7,8,9}};
        RotateImage.rotate(matrix);
        assertArrayEquals(new int[]{7,4,1}, matrix[0]);
    }

    @Test
    void test_rotate_singleCell() {
        int[][] matrix = {{42}};
        RotateImage.rotate(matrix);
        assertEquals(42, matrix[0][0]);
    }
}
