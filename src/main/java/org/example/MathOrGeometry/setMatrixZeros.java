package org.example.MathOrGeometry;

/*
Given an m x n integer matrix matrix, if an element is 0, set its entire row and column to 0's.

You must do it in place.

Example 1:

Input:              Output:
1  1  1             1  0  1
1  0  1    ──▶      0  0  0
1  1  1             1  0  1

The 0 was at position (row=1, col=1)
So entire row 1 → zeroed out
So entire col 1 → zeroed out
 */
public class setMatrixZeros {

    /*
    The Trap — Why You Cannot Zero Immediately
If you find a 0 and immediately zero its row and column, those new zeros will be mistaken as original zeros and cause a chain reaction:
1  1  1           1  1  1           0  0  0
1  0  1   find 0  0  0  0   new 0   0  0  0   WRONG!
1  1  1   zero →  1  1  1   found → 0  0  0
          row+col           zero
                            again

The Correct Approach — 2 Pass Strategy
Pass 1 — Record which rows and columns need zeroing
Pass 2 — Actually apply the zeros
Use two boolean arrays to remember:
rowZero[i] = true   means row i has a 0
colZero[j] = true   means col j has a 0

Walkthrough — Example 1
Input:
1  1  1
1  0  1
1  1  1

rowZero = [false, false, false]
colZero = [false, false, false]


Pass 1 — Scan for zeros:
(0,0)=1  (0,1)=1  (0,2)=1   → no zeros in row 0
(1,0)=1  (1,1)=0  (1,2)=1   → zero found at (1,1)!
(2,0)=1  (2,1)=1  (2,2)=1   → no zeros in row 2

rowZero = [false, true,  false]   ← row 1 has zero
colZero = [false, true,  false]   ← col 1 has zero
Pass 2 — Apply zeros:
For every cell (i, j):
  if rowZero[i] == true  OR  colZero[j] == true
     → set matrix[i][j] = 0



     */


    public static void setZeroes(int[][] matrix) {
        int m = matrix.length;
        int n = matrix[0].length;

        // ── Step 1: Create marker arrays ──────────────────────────
        boolean[] rowZero = new boolean[m];   // rowZero[i] = true means row i needs zeroing
        boolean[] colZero = new boolean[n];   // colZero[j] = true means col j needs zeroing

        // ── Step 2: Pass 1 — scan and record zeros ────────────────
        for (int row = 0; row < m; row++) {
            for (int col = 0; col < n; col++) {
                if (matrix[row][col] == 0) {
                    rowZero[row] = true;   // mark this row
                    colZero[col] = true;   // mark this col
                }
            }
        }

        // ── Step 3: Pass 2 — apply zeros ──────────────────────────
        for (int row = 0; row < m; row++) {
            for (int col = 0; col < n; col++) {
                if (rowZero[row] || colZero[col]) {
                    matrix[row][col] = 0;
                }
            }
        }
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

        // ── Test 1 ────────────────────────────────────────────────
        System.out.println("===== Test 1 =====");
        int[][] matrix1 = {
                {1, 1, 1},
                {1, 0, 1},
                {1, 1, 1}
        };
        System.out.println("Before:");
        printMatrix(matrix1);
        setZeroes(matrix1);
        System.out.println("After:");
        printMatrix(matrix1);
        // Expected: [[1,0,1],[0,0,0],[1,0,1]]
        System.out.println();

        // ── Test 2 ────────────────────────────────────────────────
        System.out.println("===== Test 2 =====");
        int[][] matrix2 = {
                {0, 1, 2, 0},
                {3, 4, 5, 2},
                {1, 3, 1, 5}
        };
        System.out.println("Before:");
        printMatrix(matrix2);
        setZeroes(matrix2);
        System.out.println("After:");
        printMatrix(matrix2);
        // Expected: [[0,0,0,0],[0,4,5,0],[0,3,1,0]]
        System.out.println();

        // ── Test 3: no zeros ──────────────────────────────────────
        System.out.println("===== Test 3: no zeros =====");
        int[][] matrix3 = {
                {1, 2, 3},
                {4, 5, 6},
                {7, 8, 9}
        };
        System.out.println("Before:");
        printMatrix(matrix3);
        setZeroes(matrix3);
        System.out.println("After:");
        printMatrix(matrix3);
        // Expected: unchanged
        System.out.println();

        // ── Test 4: multiple zeros ────────────────────────────────
        System.out.println("===== Test 4: multiple zeros =====");
        int[][] matrix4 = {
                {1, 0, 3},
                {4, 5, 6},
                {0, 8, 9}
        };
        System.out.println("Before:");
        printMatrix(matrix4);
        setZeroes(matrix4);
        System.out.println("After:");
        printMatrix(matrix4);
        // Expected: [[0,0,0],[0,0,6],[0,0,0]]
    }
}

