package org.example.graphs;
/*
You are given an m x n binary matrix grid. An island is a group of 1's (representing land) connected 4-directionally (horizontal or vertical.) You may assume all four edges of the grid are surrounded by water.

The area of an island is the number of cells with a value 1 in the island.

Return the maximum area of an island in grid. If there is no island, return 0.

Example 1:

Input: grid = [
[0,0,1,0,0,0,0,1,0,0,0,0,0],
[0,0,0,0,0,0,0,1,1,1,0,0,0],
[0,1,1,0,1,0,0,0,0,0,0,0,0],
[0,1,0,0,1,1,0,0,1,0,1,0,0],
[0,1,0,0,1,1,0,0,1,1,1,0,0],
[0,0,0,0,0,0,0,0,0,0,1,0,0],
[0,0,0,0,0,0,0,1,1,1,0,0,0],
[0,0,0,0,0,0,0,1,1,0,0,0,0]]
Output: 6
Explanation: The answer is not 11, because the island must be connected 4-directionally.
*/
public class MaxAreaOfIsland {
/*
Algorithm Steps
Step 1 — Scan the grid cell by cell, row by row.
Step 2 — When you hit a 1 (land):

Launch DFS from that cell
DFS will return the total area of that island
Update maxArea if this island is bigger than what we've seen before

Step 3 — DFS area counting:

If cell is out of bounds or is 0 → return 0 (contributes nothing)
Mark current cell as visited by sinking it to 0
Return 1 (this cell) + area from all 4 neighbors recursively

Step 4 — Continue scanning the rest of the grid.
Step 5 — Return maxArea.


Walkthrough with Example 1
Let's label the grid with coordinates and find all islands:
col→  0 1 2 3 4 5 6 7 8 9 10 11 12
row0: 0 0 1 0 0 0 0 1 0 0 0  0  0
row1: 0 0 0 0 0 0 0 1 1 1 0  0  0
row2: 0 1 1 0 1 0 0 0 0 0 0  0  0
row3: 0 1 0 0 1 1 0 0 1 0 1  0  0
row4: 0 1 0 0 1 1 0 0 1 1 1  0  0
row5: 0 0 0 0 0 0 0 0 0 0 1  0  0
row6: 0 0 0 0 0 0 0 1 1 1 0  0  0
row7: 0 0 0 0 0 0 0 1 1 0 0  0  0

Scanning... first 1 found at (0,2)

DFS from (0,2)
Only cell, no neighbors are 1
Area = 1
maxArea = 1


Next 1 found at (0,7)

DFS from (0,7)
Goes down to (1,7) → (1,8) → (1,9)
Area = 4
maxArea = 4

  . . . . . . . 1 . .     ← (0,7)
  . . . . . . . 1 1 1     ← (1,7),(1,8),(1,9)

Next 1 found at (2,1)

DFS from (2,1)
Goes to (2,2), down to (3,1), down to (4,1)
Area = 4
maxArea still = 4

  . 1 1 . .    ← (2,1),(2,2)
  . 1 . . .    ← (3,1)
  . 1 . . .    ← (4,1)

Next 1 found at (2,4)

DFS from (2,4)
Goes down to (3,4) → (3,5) → (4,4) → (4,5)
From (3,8)... wait let's trace carefully:

  . . . . 1 . .    ← (2,4)
  . . . . 1 1 .    ← (3,4),(3,5)
  . . . . 1 1 .    ← (4,4),(4,5)

Area = 5
maxArea = 5


Next 1 found at (3,8)

DFS from (3,8)
Goes down to (4,8) → (4,9) → (4,10) → (5,10)
Then (6,7) → (6,8) → (6,9) → (7,7) → (7,8)

  . . 1 . .    ← (3,8)
  . . 1 1 1    ← (4,8),(4,9),(4,10)
  . . . . 1    ← (5,10)

Area = 6 ✅
maxArea = 6


Remaining 1s at (3,10), (6,7–9), (7,7–8) — already sunk by previous DFS, skipped.

✅ Final Answer: 6


 */

    public int maxAreaOfIsland(int[][] grid) {

        // Edge case: empty grid
        if (grid == null || grid.length == 0) {
            return 0;
        }

        int numRows = grid.length;
        int numCols = grid[0].length;

        // Tracks the largest island area found so far
        int maxArea = 0;

        // Step 1: Scan every cell in the grid
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {

                // Step 2: Found an unvisited land cell — new island discovered
                if (grid[row][col] == 1) {

                    // Launch DFS — it sinks the island AND returns its area
                    int currentArea = dfsArea(grid, row, col, numRows, numCols);

                    // Update maxArea if this island is the biggest so far
                    maxArea = Math.max(maxArea, currentArea);
                }
            }
        }

        // Step 5: Return the largest island area found
        return maxArea;
    }

    // -------------------------------------------------------
    // DFS HELPER
    // Sinks the island (marks as 0) AND counts its area
    // Returns the total number of land cells in this island
    // -------------------------------------------------------
    private int dfsArea(int[][] grid, int row, int col, int numRows, int numCols) {

        // Base case 1: out of bounds — contributes 0 to area
        if (row < 0 || row >= numRows || col < 0 || col >= numCols) {
            return 0;
        }

        // Base case 2: water cell (or already visited) — contributes 0 to area
        if (grid[row][col] == 0) {
            return 0;
        }

        // Sink this cell so we never count it again
        grid[row][col] = 0;

        // This cell contributes 1 to the area
        // Plus recursively collect area from all 4 neighbors
        int areaUp = dfsArea(grid, row - 1, col, numRows, numCols);
        int areaDown = dfsArea(grid, row + 1, col, numRows, numCols);
        int areaLeft = dfsArea(grid, row, col - 1, numRows, numCols);
        int areaRight = dfsArea(grid, row, col + 1, numRows, numCols);

        // Total area = this cell (1) + all 4 directions
        return 1 + areaUp + areaDown + areaLeft + areaRight;
    }

    // -------------------------------------------------------
    // MAIN — test with Example 1
    // Expected output: 6
    // -------------------------------------------------------
    public static void main(String[] args) {

        MaxAreaOfIsland solution = new MaxAreaOfIsland();

        int[][] grid = {
                {0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0},
                {0, 1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0},
                {0, 1, 0, 0, 1, 1, 0, 0, 1, 0, 1, 0, 0},
                {0, 1, 0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0}
        };

        System.out.println("Max Area of Island: " + solution.maxAreaOfIsland(grid));
        // Expected: 6
    }
}

