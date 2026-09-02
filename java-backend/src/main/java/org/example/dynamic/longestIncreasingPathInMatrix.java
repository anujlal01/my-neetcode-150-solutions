package org.example.dynamic;

/**
 * Given an m x n integers matrix, return the length of the longest increasing path in matrix.
 * <p>
 * From each cell, you can either move in four directions: left, right, up, or down.
 * You may not move diagonally or move outside the boundary (i.e., wrap-around is not allowed).
 * <p>
 * Example 1:
 * <p>
 * Input: matrix = [[9,9,4],[6,6,8],[2,1,1]]
 * Output: 4
 *  9 9 4
 *  6 6 8
 *  2 1 1
 * Explanation: The longest increasing path is [1, 2, 6, 9].
 *
 * Example 2:
 * Input: matrix = [[3,4,5],[3,2,6],[2,2,1]]
 * 3 4 5
 * 3 2 6
 * 2 2 2
 * Output: 4
 * Explanation: The longest increasing path is [3, 4, 5, 6]. Moving diagonally is not allowed.
 */

public class longestIncreasingPathInMatrix {


    /*
    Core Insight: DFS + Memoization
    Run DFS from each cell
    Cache results so each cell is computed once

Let:
    dp[i][j] = longest increasing path starting from (i, j)
Then:
    dp[i][j] = 1 + max(dp[neighbor])
           for all neighbors where matrix[neighbor] > matrix[i][j]

If no such neighbor exists:
    dp[i][j] = 1

Create a dp[m][n] initialized to 0
For each cell:
    Run DFS
In DFS:
    If already computed → return dp value
    Explore 4 directions
    Take max path
    Return global max


With memo → each cell computed exactly once → O(m*n)


Walkthrough: [[9,9,4],[6,6,8],[2,1,1]]
(0,0)9  (0,1)9  (0,2)4
(1,0)6  (1,1)6  (1,2)8
(2,0)2  (2,1)1  (2,2)1

Let's trace dfs(2,1) → cell with value 1 (the start of our answer path)

dfs(2,1) value=1
neighbors:
  up    (1,1)=6  ✓ greater → explore
  down  out of bounds ✗
  left  (2,0)=2  ✓ greater → explore
  right (2,2)=1  ✗ not strictly greater

dfs(1,1) value=6 (called from above)
neighbors:
  up    (0,1)=9  ✓ greater → explore
  down  (2,1)=1  ✗ smaller
  left  (1,0)=6  ✗ not strictly greater
  right (1,2)=8  ✓ greater → explore
  dfs(0,1) value=9
    neighbors:
      up    out of bounds ✗
      down  (1,1)=6  ✗ smaller
      left  (0,0)=9  ✗ not strictly greater
      right (0,2)=4  ✗ smaller
    → no valid neighbors
    cache[0][1] = 1   (just itself)
  dfs(1,2) value=8
      neighbors:
      up    (0,2)=4  ✗ smaller
      down  (2,2)=1  ✗ smaller
      left  (1,1)=6  ✗ smaller
      right out of bounds ✗
    → no valid neighbors
    cache[1][2] = 1   (just itself)
back to dfs(1,1):
  = 1 + max(cache[0][1]=1, cache[1][2]=1)
  = 1 + 1
  cache[1][1] = 2

  etc
     */


    private int[][] dirs = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
    private int m, n;

    public int longestIncreasingPath(int[][] matrix) {
        m = matrix.length;
        n = matrix[0].length;

        int[][] dp = new int[m][n];
        int max = 0;

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                max = Math.max(max, dfs(matrix, i, j, dp));
            }
        }

        return max;
    }

    private int dfs(int[][] matrix, int row, int column, int[][] dp) {
        if (dp[row][column] != 0) return dp[row][column];

        int maxLen = 1; // minimum path length is 1 (itself)

        for (int[] d : dirs) {
            int ni = row + d[0];
            int nj = column + d[1];

            if (ni >= 0 && nj >= 0 && ni < m && nj < n &&
                    matrix[ni][nj] > matrix[row][column]) {

                int len = 1 + dfs(matrix, ni, nj, dp);
                maxLen = Math.max(maxLen, len);
            }
        }

        dp[row][column] = maxLen;
        return maxLen;
    }


    public static void main(String[] args) {
        longestIncreasingPathInMatrix sol = new longestIncreasingPathInMatrix();

        int[][] matrix1 = {
                {9, 9, 4},
                {6, 6, 8},
                {2, 1, 1}
        };
        System.out.println(sol.longestIncreasingPath(matrix1));  // 4

        int[][] matrix2 = {
                {3, 4, 5},
                {3, 2, 6},
                {2, 2, 1}
        };
        System.out.println(sol.longestIncreasingPath(matrix2));  // 4
    }
}


