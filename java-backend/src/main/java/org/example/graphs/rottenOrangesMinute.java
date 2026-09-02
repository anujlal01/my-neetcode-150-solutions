package org.example.graphs;

import java.util.LinkedList;
import java.util.Queue;

public class rottenOrangesMinute {
/*
You're given an m x n grid where each cell can have one of three values:

0 — an empty cell
1 — a fresh orange
2 — a rotten orange

Every minute, any fresh orange that is 4-directionally adjacent
(up, down, left, right — not diagonal) to a rotten orange becomes rotten.
Return the minimum number of minutes that must elapse until no cell has a fresh orange left.
If this is impossible (some fresh orange is unreachable by any rotten orange), return -1.
 */
    /*
    example
1 fresh, 2 rotten, 0 empty
    2   1   1
    1   1   0
    0   1   1

   one minute
    2   2   1
    2   1   0
    0   1   1

two  minute
    2   2   2
    2   2   0
    0   1   1

    three  minute
    2   2   2
    2   2   0
    0   2   1

    4 minute
    2   2   2
    2   2   0
    0   2   2

    answer 4

    The key insight is that rotting happens simultaneously from all
    rotten oranges at once, not one at a time. This makes
    it a classic multi-source BFS problem.

1. Initialize: Scan the grid. Enqueue all rotten oranges
2.  into the BFS queue at minute 0. Count total fresh oranges.
BFS by layers: Each "level" of BFS = one minute passing. Spread rottenness to all 4 neighbors of
every currently-rotten orange.
3. Track time: Increment the minute counter each time we finish processing a full BFS layer.
4. Termination: Stop when the queue is empty. If any fresh oranges remain → return -1.
Otherwise return the elapsed time.


Complexity at a glance:

Time: O(m × n) — every cell is enqueued and dequeued at most once.
Space: O(m × n) — in the worst case (all rotten) every cell sits in the queue simultaneously.
     */


    public int orangesRotting(int[][] grid) {

        // ----------------------------------------------------------------
        // STEP 1: Get grid dimensions
        // ----------------------------------------------------------------
        int rows = grid.length;
        int cols = grid[0].length;

        // ----------------------------------------------------------------
        // STEP 2: BFS queue and fresh orange counter
        //
        // The queue holds the (row, col) of every currently-rotten orange.
        // We seed it with ALL rotten oranges at minute 0 — this is the
        // "multi-source" part. BFS then spreads outward simultaneously
        // from every source, exactly like the problem describes.
        // ----------------------------------------------------------------
        Queue<int[]> queue = new LinkedList<>();
        int freshCount = 0;

        // ----------------------------------------------------------------
        // STEP 3: Scan the entire grid once to:
        //   - Enqueue every rotten orange (value == 2) as a BFS source
        //   - Count every fresh orange (value == 1) so we know our target
        // ----------------------------------------------------------------
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 2) {
                    queue.offer(new int[]{r, c}); // seed BFS with rotten cell
                } else if (grid[r][c] == 1) {
                    freshCount++;                 // track how many fresh remain
                }
            }
        }



        // ----------------------------------------------------------------
        // STEP 4: Edge case — no fresh oranges at all
        //
        // If freshCount is already 0 before we do any BFS, every orange
        // is either rotten or the grid is all empty. Return 0 immediately.
        // ----------------------------------------------------------------
        if (freshCount == 0) {
            return 0;
        }

        // ----------------------------------------------------------------
        // STEP 5: 4-directional movement vectors
        //
        // Rotting spreads up, down, left, right — not diagonally.
        // Each pair {dr, dc} represents one direction:
        //   {-1,  0} = up
        //   { 1,  0} = down
        //   { 0, -1} = left
        //   { 0,  1} = right
        // ----------------------------------------------------------------
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        // ----------------------------------------------------------------
        // STEP 6: BFS layer-by-layer (each layer = one minute)
        //
        // Standard BFS processes one "level" at a time. Here one level
        // equals one minute: we drain everything currently in the queue
        // (all oranges that became rotten in the previous minute), spread
        // to their fresh neighbors, and increment the minute counter.
        // ----------------------------------------------------------------
        int minutes = 0;

        while (!queue.isEmpty()) {

            // Snapshot how many cells are in the queue RIGHT NOW.
            // These are all the oranges that rotted in the same minute.
            // We must process exactly this many before incrementing time.
            int currentLevelSize = queue.size();

            // Process every orange at the current time step
            for (int i = 0; i < currentLevelSize; i++) {

                int[] cell = queue.poll();      // dequeue one rotten orange
                int r = cell[0];
                int c = cell[1];

                // Check all 4 neighbors of this rotten orange
                for (int[] dir : directions) {
                    int nr = r + dir[0]; // neighbor row
                    int nc = c + dir[1]; // neighbor col

                    // Skip if out of bounds
                    if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                        continue;
                    }

                    // Skip if the neighbor is empty (0) or already rotten (2)
                    // We only care about fresh oranges (1)
                    if (grid[nr][nc] != 1) {
                        continue;
                    }

                    // This fresh orange is adjacent to a rotten one —
                    // it becomes rotten RIGHT NOW (this minute).
                    grid[nr][nc] = 2;   // mark as rotten in the grid
                    freshCount--;       // one fewer fresh orange remaining
                    queue.offer(new int[]{nr, nc}); // enqueue for next minute's spread
                }
            }

            // One full minute has elapsed — all oranges in this level
            // have spread rottenness to their neighbors.
            minutes++;
        }

        // ----------------------------------------------------------------
        // STEP 7: Check if any fresh orange is still unreachable
        //
        // If freshCount > 0 after BFS exhausts all reachable rotten cells,
        // some fresh orange had no path to any rotten source (e.g. blocked
        // by empty cells). This is the -1 case.
        // ----------------------------------------------------------------
        if (freshCount > 0) {
            return -1; // one or more fresh oranges could never be rotted
        }

        // ----------------------------------------------------------------
        // STEP 8: Return elapsed minutes
        //
        // Note: the last BFS level that actually infected new oranges is
        // counted correctly because we increment `minutes` only when the
        // queue was non-empty. If the queue started empty (all-empty grid
        // with no fresh), we already returned 0 in Step 4.
        // ----------------------------------------------------------------
        return minutes;
    }

    // ----------------------------------------------------------------
    // Quick test driver — matches all three examples from the problem
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        rottenOrangesMinute sol = new rottenOrangesMinute();

        int[][] grid1 = {{2, 1, 1}, {1, 1, 0}, {0, 1, 1}};
        System.out.println("Example 1: " + sol.orangesRotting(grid1)); // 4

        int[][] grid2 = {{2, 1, 1}, {0, 1, 1}, {1, 0, 1}};
        System.out.println("Example 2: " + sol.orangesRotting(grid2)); // -1

        int[][] grid3 = {{0, 2}};
        System.out.println("Example 3: " + sol.orangesRotting(grid3)); // 0
    }
}

