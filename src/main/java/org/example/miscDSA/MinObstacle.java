package org.example.miscDSA;
/*
Dijkstra Algorithm

You are given a 0-indexed 2D integer array grid of size m x n. Each cell has one of two values:

0 represents an empty cell,
1 represents an obstacle that may be removed.
You can move up, down, left, or right from and to an empty cell.
Return the minimum number of obstacles to remove so you can move from the upper left corner (0, 0) to the lower right corner (m - 1, n - 1).

Example 1:

Input: grid = [[0,1,1],[1,1,0],[1,1,0]]
Output: 2
Explanation: We can remove the obstacles at (0, 1) and (0, 2) to create a path from (0, 0) to (2, 2).
It can be shown that we need to remove at least 2 obstacles, so we return 2.
Note that there may be other ways to remove 2 obstacles to create a path.
Example 2:

Input: grid = [[0,1,0,0,0],[0,1,0,1,0],[0,0,0,1,0]]
Output: 0
Explanation: We can move from (0, 0) to (2, 4) without removing any obstacles, so we return 0.
 */

import java.util.ArrayDeque;
import java.util.Deque;


public class MinObstacle {

    /*
    The Core InsightThink of this as a graph where:

Moving to an empty cell (0) costs 0
Moving to an obstacle cell (1) costs 1 (you remove it)
Find the cheapest path from (0,0) to (m-1, n-1).

Best Algorithm: 0-1 BFS

This is a special BFS used when edges have only:
cost 0 or cost 1

Why Normal BFS Does NOT Work
Regular BFS assumes:

every move has same cost
But here:
moving into 0 costs 0
moving into 1 costs 1

So some paths are cheaper even if longer.
We need cost-aware traversal.

We use a deque.

If next cell cost is 0
Push to FRONT.
Why?
Because this path cost did not increase.
We should process it sooner.

If next cell cost is 1
Push to BACK.
Why?
Because total cost increased.
It should be processed later.

Data Stored in Queue
We store:
(row, col, obstaclesRemoved)

Steps
Step 1
Start from:(0,0) with cost: 0

Step 2
Pop from deque.Explore 4 directions.

Step 3
For neighbor:
If cell is 0 Cost does not increase. Push FRONT.
If cell is 1 Cost increases by 1. Push BACK.

Step 4
When reaching bottom-right: return minimum cost.
     */


    public int minimumObstacles(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;

        // dist[r][c] = minimum obstacles removed to reach cell (r,c)
        // Initialize everything to infinity — we haven't reached anywhere yet
        int[][] dist = new int[m][n];
        for (int[] row : dist) {
            java.util.Arrays.fill(row, Integer.MAX_VALUE);
        }

        // Starting cell costs 0 obstacles to reach
        dist[0][0] = 0;

        // Deque stores int[] of {cost, row, col}
        // We use a deque instead of a priority queue because costs are only 0 or 1:
        //   - cost 0 moves go to the FRONT (still cheap, explore first)
        //   - cost 1 moves go to the BACK  (more expensive, explore later)
        // This gives O(m*n) instead of O(m*n log(m*n)) with a priority queue
        Deque<int[]> deque = new ArrayDeque<>();
        deque.addFirst(new int[]{0, 0, 0}); // {cost=0, row=0, col=0}

        // 4 directions: up, down, left, right
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!deque.isEmpty()) {

            // Always process the cheapest cell first (front of deque)
            int[] curr = deque.pollFirst();
            int cost = curr[0];
            int r = curr[1];
            int c = curr[2];

            // If we already found a cheaper way to this cell, skip it.
            // This can happen because we may add the same cell multiple times
            // with different costs before we've processed it.
            if (cost > dist[r][c]) {
                continue;
            }

            // If we reached the destination, return the cost immediately.
            // Because of how 0-1 BFS works, the first time we reach
            // the destination it is guaranteed to be the minimum cost.
            if (r == m - 1 && c == n - 1) {
                return cost;
            }

            // Explore all 4 neighbors
            for (int[] dir : directions) {
                int nr = r + dir[0]; // neighbor row
                int nc = c + dir[1]; // neighbor col

                // Skip if out of bounds
                if (nr < 0 || nr >= m || nc < 0 || nc >= n) {
                    continue;
                }

                // Cost to move to neighbor:
                //   0 if it's an empty cell (free move)
                //   1 if it's an obstacle (we remove it)
                int newCost = cost + grid[nr][nc];

                // Only proceed if we found a cheaper path to this neighbor
                if (newCost < dist[nr][nc]) {
                    dist[nr][nc] = newCost; // update best known cost

                    if (grid[nr][nc] == 0) {
                        // Free move — push to FRONT of deque
                        // so it gets processed before more expensive cells
                        deque.addFirst(new int[]{newCost, nr, nc});
                    } else {
                        // Costs 1 obstacle — push to BACK of deque
                        // process after all current cheaper options
                        deque.addLast(new int[]{newCost, nr, nc});
                    }
                }
            }
        }

        // Return the minimum obstacles to reach bottom-right corner.
        // If BFS completes without hitting the early return above,
        // this holds the final answer.
        return dist[m - 1][n - 1];
    }

    // -----------------------------------------------------------------------
    // Quick tests
    // -----------------------------------------------------------------------
    public static void main(String[] args) {
        MinObstacle sol = new MinObstacle();

        int[][] grid1 = {
                {0, 1, 1},
                {1, 1, 0},
                {1, 1, 0}
        };
        System.out.println(sol.minimumObstacles(grid1)); // expected: 2

        int[][] grid2 = {
                {0, 1, 0, 0, 0},
                {0, 1, 0, 1, 0},
                {0, 0, 0, 1, 0}
        };
        System.out.println(sol.minimumObstacles(grid2)); // expected: 0
    }
}
