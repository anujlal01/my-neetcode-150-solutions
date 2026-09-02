package org.example.BinarySearch;

/**
 * Write an efficient algorithm that searches for a value target in an m x n integer matrix matrix.
 * This matrix has the following properties:
 * <p>
 * Integers in each row are sorted from left to right. The first integer of each row is
 * greater than the last integer of the previous row.
 * <p>
 * Example 1:
 * <p>
 * Input: matrix = [[1,3,5,7],[10,11,16,20],[23,30,34,60]], target = 3
 * Output: true
 * Example 2:
 * <p>
 * Input: matrix = [[1,3,5,7],[10,11,16,20],[23,30,34,60]], target = 13
 * Output: false
 */
public class SearchInSortedMatrix {

    /*
    This matrix isn’t just row-wise sorted — it’s globally sorted if you read it row by row.
    Conceptually, it behaves like a single sorted 1D array of size m * n.

So instead of scanning row by row (which is O(m + n)),
you can do binary search in O(log(m*n)).

Key idea

Map a 1D index → 2D coordinates:

row = mid / n
col = mid % n

This lets you treat the matrix like:

[1, 3, 5, 7, 10, 11, 16, 20, 23, 30, 34, 60]

Let m = number of rows, n = number of cols
Binary search on range [0, m*n - 1]
For each mid:
Convert to (row, col)
Compare matrix[row][col] with target


     */

    public boolean searchMatrix(int[][] matrix, int target) {
        int m = matrix.length;    //rows
        int n = matrix[0].length;  //columns

        int left = 0, right = m * n - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            int row = mid / n;
            int col = mid % n;

            int value = matrix[row][col];

            if (value == target) {
                return true;
            } else if (value < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return false;
    }
}
