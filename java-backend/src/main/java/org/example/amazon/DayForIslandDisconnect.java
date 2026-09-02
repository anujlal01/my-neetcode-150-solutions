package org.example.amazon;

/*
This is LeetCode 1568 - Minimum Number of Days to Disconnect Island.
Let me break down what it's actually asking and why the "answer is always 0, 1, or 2" claim is true.

The setup: You have a grid of 1s (land) and 0s (water). An "island" means a group of 1s
connected horizontally/vertically (standard grid connectivity — no diagonals). "Disconnected" means either:

there's no land left at all (0 islands), or
the land has been split into 2 or more separate islands.

Each "day" you're allowed to flip exactly one land cell (1) into water (0).
You want the minimum number of days to reach a disconnected state.

What is the problem asking?

You are given a grid:

1 = land
0 = water

Land cells connected up/down/left/right belong to the same island.

For example:

1 1 0
1 0 0
0 0 1

There are 2 islands:

1 1       1
1         ← separate

So this grid is already disconnected.

Therefore, answer = 0 days.


          Count islands
               |
        +------+------+
        |             |
      != 1            = 1
        |             |
      return 0    Try removing
                  each 1-cell
                       |
              +--------+--------+
              |                 |
       some removal works    none works
              |                 |
          return 1          return 2
Why the answer can only be 0, 1, or 2 — this is the clever part, and it's worth internalizing why, not just memorizing it:

0 days: the grid is already disconnected (either no land, or already
2+ separate islands). Nothing to do.
1 day: there exists some single land cell whose removal splits the island into 2+ pieces,
or empties it. In graph theory terms, that cell is an articulation point / cut vertex of the land-graph — removing it disconnects the graph.
2 days is always enough, no matter what the island looks like. This is the key insight that
saves you from needing real articulation-point algorithms (like Tarjan's

 */
public class DayForIslandDisconnect {
    /*
     * Main function for LeetCode 1568.
     *
     * We know the answer can only be:
     *
     *     0, 1, or 2
     *
     * Strategy:
     *
     * 1. If the grid is already disconnected: it has already 2 or more island
     *        return 0
     *
     * 2. Otherwise, the grid currently has exactly one island.
     *
     *    Try removing each land cell one at a time.
     *
     *    After removing a cell:
     *       - If the grid becomes disconnected,
     *         return 1.
     *
     * 3. If removing ANY single cell does not disconnect
     *    the island, return 2.
     */
    public int minDays(int[][] grid) {

        // ---------------------------------------------------------
        // Step 1: Check the current number of islands.
        // ---------------------------------------------------------
        //
        // If there are already 0 islands or more than 1 island,
        // the grid is already "disconnected".
        //
        // Therefore, we don't need to remove anything.
        //
        int islands = countIslands(grid);

        if (islands != 1) {
            //already either 0 or 2 island so days required wii be 0
            return 0;
        }


        // ---------------------------------------------------------
        // Step 2: Try removing each land cell.
        // ---------------------------------------------------------
        //
        // We temporarily change:
        //
        //     1 -> 0
        //
        // Then we count the islands again.
        //
        // If the number of islands is no longer exactly 1,
        // then removing this single cell disconnected the island.
        //
        // Therefore the answer is 1.
        //
        for (int row = 0; row < grid.length; row++) {

            for (int col = 0; col < grid[0].length; col++) {

                // We can only remove LAND.
                if (grid[row][col] == 1) {

                    // Temporarily remove this land cell.
                    grid[row][col] = 0;

                    // Check whether the remaining land is
                    // disconnected.
                    //
                    // countIslands() could return:
                    //
                    //     0 -> no land remains
                    //     1 -> still one connected island
                    //     2+ -> disconnected
                    //
                    if (countIslands(grid) != 1) {

                        // This one removal was enough.
                        return 1;
                    }

                    // This cell wasn't enough to disconnect
                    // the island, so put it back.
                    grid[row][col] = 1;
                }
            }
        }


        // ---------------------------------------------------------
        // Step 3: No single cell could disconnect the island.
        // ---------------------------------------------------------
        //
        // For a grid graph, if one cell is not enough,
        // two cells are guaranteed to be enough.
        //
        // Therefore the answer must be 2.
        //
        return 2;
    }


    /*
     * Counts the number of islands in the current grid.
     *
     * An island is a group of connected land cells ('1').
     *
     * Two cells are connected only if they share:
     *
     *     UP
     *     DOWN
     *     LEFT
     *     RIGHT
     *
     * Diagonal connections do NOT count.
     */
    private int countIslands(int[][] grid) {

        int rows = grid.length;
        int cols = grid[0].length;

        /*
         * visited[r][c] tells us whether we have already
         * explored that cell as part of an island.
         *
         * Why do we need this?
         *
         * Imagine:
         *
         *     1 1
         *     1 1
         *
         * Starting from (0,0), DFS will eventually reach
         * all four cells.
         *
         * Without visited[][], DFS could keep going back
         * and forth between neighboring cells forever.
         */
        boolean[][] visited = new boolean[rows][cols];

        // Number of separate connected groups of land.
        int islandCount = 0;


        /*
         * Scan every cell in the grid.
         *
         * The important idea:
         *
         * The OUTER LOOP discovers new islands.
         *
         * DFS then explores the ENTIRE island.
         */
        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                /*
                 * We only care about an UNVISITED land cell.
                 *
                 * If this is water (0), skip it.
                 *
                 * If this land cell was already visited by
                 * a previous DFS, skip it because it belongs
                 * to an island we already counted.
                 */
                if (grid[row][col] == 1 &&
                        !visited[row][col]) {

                    /*
                     * We found land that does not belong to
                     * any previously discovered island.
                     *
                     * Therefore, this MUST be a NEW island.
                     */
                    islandCount++;

                    /*
                     * Now explore the entire island starting
                     * from this cell.
                     *
                     * DFS will mark every connected land cell
                     * as visited.
                     *
                     * Important:
                     *
                     * We increment islandCount ONLY ONCE here.
                     *
                     * Even if DFS visits 100 cells, those 100
                     * cells are still just ONE island.
                     */
                    dfs(grid, row, col, visited);
                }
            }
        }

        return islandCount;
    }


    /*
     * DFS explores every land cell connected to (row, col).
     *
     * Think of this as:
     *
     *     "Starting from this cell, find the entire island."
     */
    private void dfs(
            int[][] grid,
            int row,
            int col,
            boolean[][] visited) {

        int rows = grid.length;
        int cols = grid[0].length;


        // ---------------------------------------------------------
        // Boundary check
        // ---------------------------------------------------------
        //
        // If row/col goes outside the grid, stop.
        //
        // For example, from row = 0, moving UP gives:
        //
        //     row = -1
        //
        // which is outside the grid.
        //
        if (row < 0 || row >= rows ||
                col < 0 || col >= cols) {

            return;
        }


        // ---------------------------------------------------------
        // Water check
        // ---------------------------------------------------------
        //
        // Water does not belong to an island.
        //
        if (grid[row][col] == 0) {
            return;
        }


        // ---------------------------------------------------------
        // Already visited check
        // ---------------------------------------------------------
        //
        // We have already explored this cell as part of
        // the current island.
        //
        // Don't process it again.
        //
        if (visited[row][col]) {
            return;
        }


        // ---------------------------------------------------------
        // Mark current land cell as visited.
        // ---------------------------------------------------------
        //
        // This prevents us from repeatedly visiting the same
        // cell when DFS comes back to it from another direction.
        //
        visited[row][col] = true;


        // ---------------------------------------------------------
        // Explore the four possible directions.
        // ---------------------------------------------------------
        //
        //             UP
        //              |
        //              |
        //     LEFT -- current -- RIGHT
        //              |
        //              |
        //            DOWN
        //
        // Diagonal cells are intentionally NOT explored.
        //

        // Go UP
        dfs(grid, row - 1, col, visited);

        // Go DOWN
        dfs(grid, row + 1, col, visited);

        // Go LEFT
        dfs(grid, row, col - 1, visited);

        // Go RIGHT
        dfs(grid, row, col + 1, visited);
    }
}
