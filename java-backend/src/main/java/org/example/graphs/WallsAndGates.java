package org.example.graphs;

/*
You have a grid with three types of cells — walls (-1), gates (0),
and empty rooms (INF). Your job is to fill every empty room with its
distance to the nearest gate (number of steps walking 4-directionally).
Rooms that can't reach any gate stay INF.

Understanding the Grid
Let's visualize the input first. Label the cells as  inf empty room, -1 (wall), 0 (gate), or
their distance:

INF  -1   0   INF
INF  INF  INF  -1
INF  -1   INF  -1
 0   -1   INF  INF
There are two gates: at (0,2) and (3,0).
Every INF room needs the shortest walking distance to either of those gates.
 */

import java.util.ArrayDeque;
import java.util.LinkedList;
import java.util.Queue;

public class WallsAndGates {

  /*  The Algorithm — Multi-Source BFS
    This is the exact same pattern as the Rotting Oranges problem. Instead of starting BFS from all rotten oranges simultaneously, you start from all gates simultaneously.
    Why multi-source BFS and not "BFS from each gate separately"?
    If you ran a separate BFS from each gate, you'd do redundant work and have to compare results. Multi-source BFS naturally finds the nearest gate for every room in a single pass — the first time BFS reaches a room, it's guaranteed to be via the shortest path.
    Steps:

Algo
1. Scan the grid — enqueue every gate (0) into the BFS queue at distance 0
2. BFS outward layer by layer — each layer is one step further from a gate
3. When you reach an INF room, write the current distance into it and enqueue it
4. Skip walls (-1) and already-visited rooms (anything not INF)


Initial state — seed queue with both gates
INF  -1   0   INF
INF  INF  INF  -1
INF  -1   INF  -1
 0   -1   INF  INF
Queue: (0,2), (3,0)

After distance 1 — neighbors of both gates
INF  -1   0    1
INF  INF  1   -1
 1   -1   INF  -1
 0   -1   INF  INF
Filled: (0,3) from gate (0,2), (1,2) from gate (0,2), (2,0) from gate (3,0)
Queue: (0,3), (1,2), (2,0)

After distance 2 — neighbors of distance-1 cells
INF  -1   0    1
INF   2   1   -1
 1   -1   2   -1
 0   -1   INF  INF
Filled: (1,1) from (1,2), (1,2) was already 1 so it expands to (2,2)... wait let me be precise:

(0,3) expands — no new INF neighbors
(1,2) expands → fills (1,1) = 2
(2,0) expands → fills (1,0) = 2, (2,2) skipped (not adjacent)

INF  -1   0    1
 2    2   1   -1
 1   -1   2   -1
 0   -1   INF  INF
Filled: (1,0)=2, (1,1)=2, (2,2)=2
Queue: (1,0), (1,1), (2,2)

After distance 3

(1,0) expands → fills (0,0) = 3
(1,1) expands — no new INF neighbors
(2,2) expands → fills (3,2) = 3

 3   -1   0    1
 2    2   1   -1
 1   -1   2   -1
 0   -1   3   INF
Filled: (0,0)=3, (3,2)=3
Queue: (0,0), (3,2)

After distance 4

(0,0) expands — no new INF neighbors (walls around it)
(3,2) expands → fills (3,3) = 4

 3   -1   0    1
 2    2   1   -1
 1   -1   2   -1
 0   -1   3    4
Filled: (3,3)=4

Final output — matches expected exactly
 3   -1   0    1
 2    2   1   -1
 1   -1   2   -1
 0   -1   3    4
Ready for the Java code?Sonnet 4.6

     */


    // Constant representing an empty room (2^31 - 1)
    private static final int INF = 2147483647;

    public void wallsAndGates(int[][] rooms) {

        // ----------------------------------------------------------------
        // STEP 1: Handle edge case — null or empty grid
        // ----------------------------------------------------------------
        if (rooms == null || rooms.length == 0) {
            return;
        }

        int rows = rooms.length;
        int cols = rooms[0].length;

        // ----------------------------------------------------------------
        // STEP 2: Multi-source BFS — seed queue with ALL gates first
        //
        // This is the key insight: instead of running a separate BFS
        // from each gate, we enqueue ALL gates at once at distance 0.
        // BFS then naturally spreads outward from every gate in parallel,
        // so the first time we reach any room it is guaranteed to be
        // via the shortest path to the nearest gate.
        //
        // FIFO
        // ----------------------------------------------------------------
        Queue<int[]> queue = new LinkedList<>();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (rooms[r][c] == 0) {
                    queue.offer(new int[]{r, c}); // enqueue every gate
                }
            }
        }



        // ----------------------------------------------------------------
        // STEP 3: 4-directional movement vectors
        //
        // We can only move up, down, left, right — not diagonally.
        // ----------------------------------------------------------------
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        // ----------------------------------------------------------------
        // STEP 4: BFS — expand outward from all gates simultaneously
        //
        // For each cell we dequeue, we check all 4 neighbors.
        // If a neighbor is an empty room (INF), we fill it with
        // current distance + 1 and enqueue it for further expansion.
        //
        // We do NOT need a separate visited array — the act of writing
        // a distance into a room marks it as visited. Any room that is
        // not INF (walls = -1, gates = 0, already filled rooms) will
        // be skipped by the INF check below.
        // ----------------------------------------------------------------
        while (!queue.isEmpty()) {

            int[] cell = queue.poll();
            int r = cell[0];
            int c = cell[1];

            for (int[] dir : directions) {
                int nr = r + dir[0]; // neighbor row
                int nc = c + dir[1]; // neighbor col

                // Skip if out of bounds
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                    continue;
                }

                // Skip if not an empty room —
                // walls (-1), gates (0), and already-filled rooms
                // (any value < INF) are all ignored here.
                if (rooms[nr][nc] != INF) {
                    continue;
                }

                // Fill this room with distance = current cell's distance + 1
                // rooms[r][c] holds the distance of the current cell from
                // its nearest gate (0 if it IS a gate).
                rooms[nr][nc] = rooms[r][c] + 1;

                // Enqueue this room so it can spread to its own neighbors
                queue.offer(new int[]{nr, nc});
            }
        }

        // Note: rooms that were never reached remain INF —
        // they are either isolated by walls or unreachable from any gate.
    }

    // ----------------------------------------------------------------
    // Test driver — prints the grid before and after
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        WallsAndGates sol = new WallsAndGates();

        int[][] rooms = {
                {INF, -1, 0, INF},
                {INF, INF, INF, -1},
                {INF, -1, INF, -1},
                {0, -1, INF, INF}
        };

        System.out.println("Before:");
        printGrid(rooms);

        sol.wallsAndGates(rooms);

        System.out.println("\nAfter:");
        printGrid(rooms);
    }

    private static void printGrid(int[][] grid) {
        for (int[] row : grid) {
            for (int val : row) {
                // Print INF as "INF" for readability, otherwise print the number
                System.out.printf("%4s", val == INF ? "INF" : val);
            }
            System.out.println();
        }
    }
}



