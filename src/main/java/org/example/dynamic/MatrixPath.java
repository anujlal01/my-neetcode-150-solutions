package org.example.dynamic;

public class MatrixPath {
    /*
    The robot can only move either down or right at any point in time.
    The number of ways to reach any cell (i, j) =
      ways to reach the cell above it (i-1, j) + ways to reach the cell to its left (i, j-1)

      cell(1,1) = down(1,0) + left(0,1) = 1 + 1 = 2

     */

    public static void main(String[] args) {
        // Same as original (0,0) to (m-1, n-1)
        System.out.println(getTotalCountOfPaths(3, 7, 0, 0, 2, 6)); // 28
        System.out.println(getTotalCountOfPaths(3, 2, 0, 0, 2, 1)); // 3
        System.out.println(getTotalCountOfPaths(3, 3, 0, 0, 2, 2)); // 6

        // Start from (1,1) to (2,2) on a 3x3 grid
        System.out.println(getTotalCountOfPaths(3, 3, 1, 1, 2, 2)); // 2
    }


    public static int getTotalCountOfPaths(int m, int n,
                                           int startRow, int startColumn,
                                           int endRow, int endColumn) {

        int[][] matrix = new int[m][n];


        //initialize first columns of all rows to 1
        for (int row = startRow; row <= endRow; row++) {
            matrix[row][startColumn] = 1;
        }

        //initialize all rows first column to 1
        for (int column = startColumn; column <= endColumn; column++) {
            matrix[startRow][column] = 1;
        }

        //we will travers all columns a row then rest of the row 1 by 1
        for (int row = startRow+1; row <= endRow; row++) {
            for (int column = startColumn+1; column <= endColumn; column++) {
                matrix[row][column] = matrix[row][column - 1] + matrix[row - 1][column];
            }
        }

        return matrix[endRow][endColumn];

    }

}



