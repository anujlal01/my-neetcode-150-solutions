package org.example.graphs;

public class NumberOfIslands {
    /*
    Use DFS (Depth-First Search) to "sink" entire islands as you discover them.
    Every time you find an unvisited piece of land, you've found a new island —
    then you immediately explore and mark its entire connected landmass so you never count it again.

Algorithm Steps
Step 1 — Scan the grid cell by cell, moving left to right, top to bottom.
Step 2 — When you hit a '1' (land):

Increment your island counter by 1
Immediately launch a DFS from that cell to "sink" the whole island

Step 3 — DFS "sinking" process:

Mark the current cell as visited by changing it from '1' to '0'
Recursively visit all 4 neighbors (up, down, left, right)
Skip any neighbor that is out of bounds or already '0'

Step 4 — Once DFS finishes, the entire connected island is marked '0', so future scans won't count any part of it again.
Step 5 — Continue scanning the rest of the grid. Repeat until every cell is visited.
Step 6 — Return the counter.

Time complexity: O(m × n) — every cell is touched at most once

     */


    // -------------------------------------------------------
    // Test the solution with both examples from the problem
    // -------------------------------------------------------
    public static void main(String[] args) {

        NumberOfIslands solution = new NumberOfIslands();

        // Example 1: One big connected island — expected output: 1
        char[][] grid1 = {
                {'1', '1', '1', '1', '0'},
                {'1', '1', '0', '1', '0'},
                {'1', '1', '0', '0', '0'},
                {'0', '0', '0', '0', '0'}
        };

        System.out.println("Example 1 Output: " + solution.numIslands(grid1));
        // Expected: 1

        // Example 2: Three separate islands — expected output: 3
        char[][] grid2 = {
                {'1', '1', '0', '0', '0'},
                {'1', '1', '0', '0', '0'},
                {'0', '0', '1', '0', '0'},
                {'0', '0', '0', '1', '1'}
        };

        System.out.println("Example 2 Output: " + solution.numIslands(grid2));
        // Expected: 3
    }

    // Main function that counts the number of islands in the grid
    public int numIslands(char[][] grid) {

        // Edge case: if the grid is null or empty, there are no islands
        if (grid == null || grid.length == 0) {
            return 0;
        }

        int numRows = grid.length;
        int numCols = grid[0].length;
        int islandCount = 0;

        // Step 1: Scan every cell in the grid one by one, row by row
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {

                // Step 2: If we find a land cell ('1'), we've discovered a new island
                if (grid[row][col] == '1') {

                    // Increment the island counter
                    islandCount++;

                    // Step 3: Launch DFS to sink the entire connected island
                    // so we never count any part of it again
                    sinkIsland(grid, row, col, numRows, numCols);
                }
            }
        }

        // Step 6: Return the total number of islands found
        return islandCount;
    }

    // DFS helper function that "sinks" all connected land cells
    // by marking them as '0' (water), starting from (row, col)
    private void sinkIsland(char[][] grid, int row, int col, int numRows, int numCols) {

        // Base Case 1: Stop if we've gone out of bounds of the grid
        if (row < 0 || row >= numRows || col < 0 || col >= numCols) {
            return;
        }

        // Base Case 2: Stop if this cell is already water ('0')
        // This handles already-visited land AND actual water cells
        if (grid[row][col] == '0') {
            return;
        }

        // Step 3a: Mark current land cell as visited by "sinking" it to water
        // This prevents us from visiting the same cell twice
        grid[row][col] = '0';

        // Step 3b: Recursively sink all 4 neighboring cells
        // (up, down, left, right) — diagonal connections don't count

        // Explore the cell ABOVE
        sinkIsland(grid, row - 1, col, numRows, numCols);

        // Explore the cell BELOW
        sinkIsland(grid, row + 1, col, numRows, numCols);

        // Explore the cell to the LEFT
        sinkIsland(grid, row, col - 1, numRows, numCols);

        // Explore the cell to the RIGHT
        sinkIsland(grid, row, col + 1, numRows, numCols);

        // Once all 4 directions are exhausted, this branch of DFS is done
        // The entire island connected to the original cell is now sunk
    }
}


