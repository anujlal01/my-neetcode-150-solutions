package org.example.graphs;
/*
There is an m x n rectangular island that borders both the Pacific Ocean and Atlantic Ocean.
The Pacific Ocean touches the island's left and top edges, and the Atlantic Ocean touches
the island's right and bottom edges.

The island is partitioned into a grid of square cells.
You are given an m x n integer matrix heights where heights[r][c] represents the height above sea level
of the cell at coordinate (r, c).

The island receives a lot of rain, and the rain water can flow to neighboring cells directly
north, south, east, and west if the neighboring cell's height is less than or equal to the
current cell's height. Water can flow from any cell adjacent to an ocean into the ocean.

Return a 2D list of grid coordinates result where result[i] = [ri, ci] denotes that rain
water can flow from cell (ri, ci) to both the Pacific and Atlantic oceans.

Example 1:

Input: heights = [[1,2,2,3,5],[3,2,3,4,4],[2,4,5,3,1],[6,7,1,4,5],[5,1,1,2,4]]
Output: [[0,4],[1,3],[1,4],[2,2],[3,0],[3,1],[4,0]]
Example 2:

Input: heights = [[2,1],[1,2]]
Output: [[0,0],[0,1],[1,0],[1,1]]




 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PacificAtlanticWaterFlow {

    /*
    The naive approach would be: for every cell, run DFS and check if water can reach both oceans.
    That's O(m×n) squared — too slow.
    Instead we flip the direction. Rather than asking "can water flow FROM this cell
    TO the ocean?" we ask "can water flow FROM the ocean TO this cell?" —
    but travelling uphill (reverse flow).



            <<<<<Pacific>>>
            ^               ^
            ^               ^
  Pacific   ^               ^  ATLANTIC
            ^<<<<<ATLANTIC>>>

Step 2 — Pacific starts from:
 Top row (row 0) — all columns
  Left column (col 0) — all rows

    for (int col = 0; col < numCols; col++) {
            // entire top row is Pacific border
            dfs(0, col, pacificReachable);
        }
        for (int row = 0; row < numRows; row++) {
            // entire left column is Pacific border
            dfs(row, 0, pacificReachable);
        }


Step 3 — Atlantic starts from:
Bottom row (last row) — all columns
Right column (last col) — all rows
        for (int col = 0; col < numCols; col++) {
            // entire bottom row is Atlantic border
            dfs(numRows - 1, col, atlanticReachable);
        }
        for (int row = 0; row < numRows; row++) {
            // entire right column is Atlantic border
            dfs(row, numCols - 1, atlanticReachable);
        }





Step 4 — Run DFS from ALL pacific border cells climbing uphill, marking pacificReachable
Step 5 — Run DFS from ALL atlantic border cells climbing uphill, marking atlanticReachable
Step 6 — Scan every cell. If marked in BOTH grids → add to result.


     */


    // Grid dimensions stored as instance variables
    // so we don't pass them through every method call
    private int numRows;
    private int numCols;
    private int[][] heights;

    public List<List<Integer>> pacificAtlantic(int[][] heights) {

        List<List<Integer>> result = new ArrayList<>();

        // Edge case: empty grid
        if (heights == null || heights.length == 0) {
            return result;
        }

        this.heights = heights;
        this.numRows = heights.length;
        this.numCols = heights[0].length;

        // Step 1: Two boolean grids to track which cells
        // can drain into each ocean via reverse uphill DFS
        boolean[][] pacificReachable = new boolean[numRows][numCols];
        boolean[][] atlanticReachable = new boolean[numRows][numCols];

        // Step 2 & 4: Launch DFS from every Pacific border cell
        // Pacific touches top row and left column
        for (int col = 0; col < numCols; col++) {
            // entire top row is Pacific border
            dfs(0, col, pacificReachable);
        }
        for (int row = 0; row < numRows; row++) {
            // entire left column is Pacific border
            dfs(row, 0, pacificReachable);
        }

        // Step 3 & 5: Launch DFS from every Atlantic border cell
        // Atlantic touches bottom row and right column
        for (int col = 0; col < numCols; col++) {
            // entire bottom row is Atlantic border
            dfs(numRows - 1, col, atlanticReachable);
        }
        for (int row = 0; row < numRows; row++) {
            // entire right column is Atlantic border
            dfs(row, numCols - 1, atlanticReachable);
        }

        // Step 6: Any cell reachable by BOTH oceans goes into result
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {

                if (pacificReachable[row][col] && atlanticReachable[row][col]) {
                    result.add(Arrays.asList(row, col));
                }
            }
        }

        return result;
    }

    // -------------------------------------------------------
    // DFS HELPER
    // Climbs UPHILL from ocean borders (reverse of normal water flow)
    // Marks every reachable cell in the given reachable[][] grid
    // -------------------------------------------------------
    private void dfs(int row, int col, boolean[][] reachable) {

        // Mark current cell as reachable from this ocean
        // Do this FIRST before recursing — same visited pattern as before
        reachable[row][col] = true;

        // Explore all 4 neighbors
        int[] dRow = {-1, 1, 0, 0}; // up, down, left, right
        int[] dCol = {0, 0, -1, 1};

        for (int i = 0; i < 4; i++) {

            int newRow = row + dRow[i];
            int newCol = col + dCol[i];

            // Skip if out of bounds
            if (newRow < 0 || newRow >= numRows || newCol < 0 || newCol >= numCols) {
                continue;
            }

            // Skip if already marked reachable — avoids revisiting
            if (reachable[newRow][newCol]) {
                continue;
            }

            // KEY: only climb UPHILL — neighbor must be >= current height
            // This is the reverse of normal water flow (which goes downhill)
            if (heights[newRow][newCol] < heights[row][col]) {
                continue;
            }

            // Valid uphill neighbor — recurse into it
            dfs(newRow, newCol, reachable);
        }
    }

    // -------------------------------------------------------
    // MAIN — test with both examples
    // -------------------------------------------------------
    public static void main(String[] args) {

        PacificAtlanticWaterFlow solution = new PacificAtlanticWaterFlow();

        // Example 1 — Expected: [[0,4],[1,3],[1,4],[2,2],[3,0],[3,1],[4,0]]
        int[][] heights1 = {
                {1, 2, 2, 3, 5},
                {3, 2, 3, 4, 4},
                {2, 4, 5, 3, 1},
                {6, 7, 1, 4, 5},
                {5, 1, 1, 2, 4}
        };

        System.out.println("Example 1: " + solution.pacificAtlantic(heights1));

        // Reset instance state for second test
        solution = new PacificAtlanticWaterFlow();

        // Example 2 — Expected: [[0,0],[0,1],[1,0],[1,1]]
        int[][] heights2 = {
                {2, 1},
                {1, 2}
        };

        System.out.println("Example 2: " + solution.pacificAtlantic(heights2));
    }
}

