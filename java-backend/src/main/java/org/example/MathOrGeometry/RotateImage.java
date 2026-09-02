package org.example.MathOrGeometry;

/*
You are given an n x n 2D matrix representing an image, rotate the image by 90 degrees (clockwise).

You have to rotate the image in-place, which means you have to modify the input 2D matrix directly. DO NOT allocate another 2D matrix and do the rotation.

Example 1:

Input: matrix = [[1,2,3],[4,5,6],[7,8,9]]
Output: [[7,4,1],[8,5,2],[9,6,3]]
Example 2:

Input: matrix = [[5,1,9,11],[2,4,8,10],[13,3,6,7],[15,14,12,16]]
Output: [[15,13,2,5],[14,3,4,1],[12,6,8,9],[16,7,10,11]]
 */
public class RotateImage {

    /*
    Step 1: Transpose the Matrix
    ie row becomes column and column become row
    Swap every element across the main diagonal — meaning matrix[i][j] swaps with matrix[j][i]
     (1,j) -> (j,i)
     Only swap the UPPER triangle to avoid double-swapping:

        (0,1)↔(1,0)  →  swap 2 and 4
        (0,2)↔(2,0)  →  swap 3 and 7
        (1,2)↔(2,1)  →  swap 6 and 8

     Step 2: Reverse Each Row
     Row 0:  5   2  13  15  ──▶  15  13   2   5
     Row 1:  1   4   3  14  ──▶  14   3   4   1
     Row 2:  9   8   6  12  ──▶  12   6   8   9
     Row 3: 11  10   7  16  ──▶  16   7  10  11


 STEP 0 (Original)      STEP 1 (Transpose)     STEP 2 (Reverse Rows)

 5   1   9  11          5   2  13  15          15  13   2   5
 2   4   8  10   ──▶    1   4   3  14   ──▶    14   3   4   1
 13   3   6   7         9   8   6  12          12   6   8   9
 15  14  12  16         11  10   7  16         16   7  10  11

 Complexity
TimeO(n²) — visit every cell twice
SpaceO(1) — no extra matrix, just temp variable for swap
     */


    // Step 1: Transpose the matrix
    // Step 2: Reverse each row
    public static void rotate(int[][] matrix) {
        int n = matrix.length;

        // ── Step 1: Transpose ──────────────────────────────────────
        // Swap matrix[i][j] with matrix[j][i]
        // Only iterate upper triangle (j starts from i+1) to avoid double swapping
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                int temp = matrix[i][j];
                matrix[i][j] = matrix[j][i];
                matrix[j][i] = temp;
            }
        }

        // ── Step 2: Reverse each row ───────────────────────────────
        for (int i = 0; i < n; i++) {
            int left = 0;
            int right = n - 1;
            while (left < right) {
                int temp = matrix[i][left];
                matrix[i][left] = matrix[i][right];
                matrix[i][right] = temp;
                left++;
                right--;
            }
        }
    }

    // Helper: Print the matrix in grid format
    public static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            for (int val : row) {
                System.out.printf("%4d", val);
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {

        // ── Test 1: 3x3 matrix ─────────────────────────────────────
        System.out.println("===== Test 1: 3x3 =====");
        int[][] matrix1 = {
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 9}
        };
        System.out.println("Before:");
        printMatrix(matrix1);

        rotate(matrix1);

        System.out.println("After 90° Clockwise Rotation:");
        printMatrix(matrix1);
        // Expected: [[7,4,1],[8,5,2],[9,6,3]]

        System.out.println();

        // ── Test 2: 4x4 matrix ─────────────────────────────────────
        System.out.println("===== Test 2: 4x4 =====");
        int[][] matrix2 = {
                {5, 1, 9, 11},
                {2, 4, 8, 10},
                {13, 3, 6, 7},
                {15, 14, 12, 16}
        };
        System.out.println("Before:");
        printMatrix(matrix2);

        rotate(matrix2);

        System.out.println("After 90° Clockwise Rotation:");
        printMatrix(matrix2);
        // Expected: [[15,13,2,5],[14,3,4,1],[12,6,8,9],[16,7,10,11]]

        System.out.println();

        // ── Test 3: 1x1 matrix (edge case) ─────────────────────────
        System.out.println("===== Test 3: 1x1 (Edge Case) =====");
        int[][] matrix3 = {{42}};
        System.out.println("Before:");
        printMatrix(matrix3);

        rotate(matrix3);

        System.out.println("After 90° Clockwise Rotation:");
        printMatrix(matrix3);
        // Expected: [[42]]

        System.out.println();

        // ── Test 4: 2x2 matrix ─────────────────────────────────────
        System.out.println("===== Test 4: 2x2 =====");
        int[][] matrix4 = {
                {1, 2},
                {3, 4}
        };
        System.out.println("Before:");
        printMatrix(matrix4);

        rotate(matrix4);

        System.out.println("After 90° Clockwise Rotation:");
        printMatrix(matrix4);
        // Expected: [[3,1],[4,2]]
    }
}


