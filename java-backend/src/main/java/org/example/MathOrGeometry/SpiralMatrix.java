package org.example.MathOrGeometry;

/*
Given an m x n matrix, return all elements of the matrix in spiral order.

Example 1:

Input: matrix = [[1,2,3],[4,5,6],[7,8,9]]
Output: [1,2,3,6,9,8,7,4,5]
Example 2:

Input: matrix = [[1,2,3,4],[5,6,7,8],[9,10,11,12]]
Output: [1,2,3,4,8,12,11,10,9,5,6,7]

 */

import java.util.ArrayList;
import java.util.List;

public class SpiralMatrix {
    /*
 1  →  2  →  3  →  4  →  5
                         ↓
 6  -> 7 ->  8  ->  9    10
 ^                  ↓    ↓
 11   12 -> 13 ->  14   15
 ^    ^             ↓    ↓
 16   17 <- 18 <-  19   20
 ^                       ↓
 21 ←  22 ← 23  ← 24  ←  25

The 5×5 spiral has 3 laps,
Lap 1 — outer ring: 16 elements going right → down → left → up along the border.
 ie 1,2,3,4,5,10,15,20,25,24,23,22,21,16,11,6
 LAP 1 — outer ring
  1→2→3→4→5        move RIGHT along top row
  5→10→15→20→25    move DOWN along right col
  25→24→23→22→21   move LEFT along bottom row
  21→16→11→6       move UP along left col

Lap 2 — middle ring: 8 elements peeling inward one layer. ie
7,8,9,14,19,18,17,12
  7→8→9            move RIGHT along 2nd row
  9→14→19          move DOWN along 4th col
  19→18→17         move LEFT along 4th row
  17→12            move UP along 2nd col

Lap 3  — innermost ring: just the single center element 13.
13               single cell, no movement
 [1,2,3,4,5,10,15,20,25,24,23,22,21,16,11,6,7,8,9,14,19,18,17,12,13]
     */

    //algorithm


    public static List<Integer> spiralOrder(int[][] matrix) {
        List<Integer> result = new ArrayList<>();

        if (matrix == null || matrix.length == 0) return result;

        // ── Boundary pointers ─────────────────────────────────────
        int toprow = 0;
        int bottomRow = matrix.length - 1;
        int leftColumn = 0;
        int rightColumn = matrix[0].length - 1;

        while (toprow <= bottomRow && leftColumn <= rightColumn) {

            // ── Step 1: Move LEFT to RIGHT along toprow row ──────────
            // Horizontal movement: col goes from leftColumn → rightColumn
            // Row is fixed at 'toprow'
            for (int col = leftColumn; col <= rightColumn; col++) {
                result.add(matrix[toprow][col]);
            }
            toprow++;   // toprow row is done, shrink downward


            // ── Step 2: Move TOP to BOTTOM along rightColumn column ─────
            // Vertical movement: row goes from toprow → bottomRow
            // Column is fixed at 'rightColumn'
            for (int row = toprow; row <= bottomRow; row++) {
                result.add(matrix[row][rightColumn]);
            }
            rightColumn--;  // rightColumn column is done, shrink leftward


            // ── Step 3: Move RIGHT to LEFT along bottomRow row ───────
            // Horizontal movement: col goes from rightColumn → leftColumn
            // Row is fixed at 'bottomRow'
            // Guard: only if a valid bottomRow row still exists
            if (toprow <= bottomRow) {
                for (int col = rightColumn; col >= leftColumn; col--) {
                    result.add(matrix[bottomRow][col]);
                }
                bottomRow--;  // bottomRow row is done, shrink upward
            }


            // ── Step 4: Move BOTTOM to TOP along leftColumn column ──────
            // Vertical movement: row goes from bottomRow → toprow
            // Column is fixed at 'leftColumn'
            // Guard: only if a valid leftColumn column still exists
            if (leftColumn <= rightColumn) {
                for (int row = bottomRow; row >= toprow; row--) {
                    result.add(matrix[row][leftColumn]);
                }
                leftColumn++;  // leftColumn column is done, shrink rightward
            }
        }

        return result;
    }

    // ── Helper: print matrix ──────────────────────────────────────
    public static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            for (int val : row) {
                System.out.printf("%4d", val);
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {

        // ── Test 1: 5x5 ───────────────────────────────────────────
        System.out.println("===== Test 1: 5x5 =====");
        int[][] matrix1 = {
                {1, 2, 3, 4, 5},
                {6, 7, 8, 9, 10},
                {11, 12, 13, 14, 15},
                {16, 17, 18, 19, 20},
                {21, 22, 23, 24, 25}
        };
        System.out.println("Matrix:");
        printMatrix(matrix1);
        System.out.println("Spiral Order: " + spiralOrder(matrix1));
        // Expected: [1,2,3,4,5,10,15,20,25,24,23,22,21,16,11,6,7,8,9,14,19,18,17,12,13]
        System.out.println();

        // ── Test 2: 3x3 ───────────────────────────────────────────
        System.out.println("===== Test 2: 3x3 =====");
        int[][] matrix2 = {
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 9}
        };
        System.out.println("Matrix:");
        printMatrix(matrix2);
        System.out.println("Spiral Order: " + spiralOrder(matrix2));
        // Expected: [1,2,3,6,9,8,7,4,5]
        System.out.println();

        // ── Test 3: 3x4 ───────────────────────────────────────────
        System.out.println("===== Test 3: 3x4 =====");
        int[][] matrix3 = {
                {1, 2, 3, 4},
                {5, 6, 7, 8},
                {9, 10, 11, 12}
        };
        System.out.println("Matrix:");
        printMatrix(matrix3);
        System.out.println("Spiral Order: " + spiralOrder(matrix3));
        // Expected: [1,2,3,4,8,12,11,10,9,5,6,7]
        System.out.println();

        // ── Test 4: single row ────────────────────────────────────
        System.out.println("===== Test 4: 1x5 (single row) =====");
        int[][] matrix4 = {{1, 2, 3, 4, 5}};
        System.out.println("Matrix:");
        printMatrix(matrix4);
        System.out.println("Spiral Order: " + spiralOrder(matrix4));
        // Expected: [1,2,3,4,5]
        System.out.println();

        // ── Test 5: single column ─────────────────────────────────
        System.out.println("===== Test 5: 5x1 (single column) =====");
        int[][] matrix5 = {{1}, {2}, {3}, {4}, {5}};
        System.out.println("Matrix:");
        printMatrix(matrix5);
        System.out.println("Spiral Order: " + spiralOrder(matrix5));
        // Expected: [1,2,3,4,5]
        System.out.println();

        // ── Test 6: single cell ───────────────────────────────────
        System.out.println("===== Test 6: 1x1 (single cell) =====");
        int[][] matrix6 = {{42}};
        System.out.println("Matrix:");
        printMatrix(matrix6);
        System.out.println("Spiral Order: " + spiralOrder(matrix6));
        // Expected: [42]
    }
}


