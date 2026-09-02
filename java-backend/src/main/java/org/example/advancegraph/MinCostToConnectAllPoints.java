package org.example.advancegraph;
/*
You are given an array points representing integer coordinates of some points on a 2D-plane,
where points[i] = [xi, yi].

The cost of connecting two points [xi, yi] and [xj, yj] is the manhattan distance between
them: |xi - xj| + |yi - yj|, where |val| denotes the absolute value of val.

Return the minimum cost to make all points connected. All points are connected
if there is exactly one simple path between any two points.

Example 1:

Input: points = [[0,0],[2,2],[3,10],[5,2],[7,0]]
Output: 20
Explanation:
Step 1: Compute Manhattan distances between every pair
PairDistance
P0–P1|0-2|+|0-2| = 4
P0–P2|0-3|+|0-10| = 13
P0–P3|0-5|+|0-2| = 7
P0–P4|0-7|+|0-0| = 7
P1–P2|2-3|+|2-10| = 9
P1–P3|2-5|+|2-2| = 3
P1–P4|2-7|+|2-0| = 7
P2–P3|3-5|+|10-2| = 10
P2–P4|3-7|+|10-0| = 14
P3–P4|5-7|+|2-0| = 4

Step 2: Build the MST (Kruskal's — pick cheapest edges that don't form a cycle)
Since there are 5 points, the MST needs exactly 4 edges (n-1 edges to connect n nodes).
Sort edges by weight and greedily add if they connect two previously separate components:

P1–P3 = 3 → connects {P1, P3}
P0–P1 = 4 → connects {P0, P1, P3}
P3–P4 = 4 → connects {P0, P1, P3, P4}
Next cheapest options (P0–P3=7, P0–P4=7, P1–P4=7) are all skipped — they'd just create a cycle among
nodes already connected. The next edge that actually links in a new node (P2) is P1–P2 = 9.

Step 3: Sum the chosen edges
3+4+4+9=20

The resulting tree:
          P0
          | 4
P3 --3-- P1 --9-- P2
 |
 4
 |
P4
plus P0 attached to P1 with weight 4.
That's how all 5 points end up connected with total cost 20, and no cheaper set of 4 edges can connect them all (that's the MST guarantee — Kruskal's/Prim's greedy approach is provably optimal here).
Want me to show the Java implementation (typically Prim's with a min-heap, since this is a dense graph — O(n²) edges)?


We can connect the points as shown above to get the minimum cost of 20.
Notice that there is a unique path between every pair of points.
Example 2:

Input: points = [[3,12],[-2,5],[-4,1]]
Output: 18
 */

import java.util.PriorityQueue;

public class MinCostToConnectAllPoints {
    /*
    We have a set of points on a 2D grid. We need to connect all points together with the minimum possible total cost, where the cost between any two points is their Manhattan distance (|x1-x2| + |y1-y2|).The result must be a tree — meaning:

All points are connected
No cycles exist
Exactly N-1 edges for N points
This is the classic Minimum Spanning Tree (MST) problem.

Think of it like laying cables between cities at minimum cost.
You want every city reachable from every other, without any redundant (cycle-forming) connections.

algorithm

Pick any starting point. Mark it as "in the MST". Cost = 0.

2. For every point NOT yet in the MST, track the cheapest
   known edge that could connect it to the MST.

3. Repeat until all points are in the MST:
     a. Among all unvisited points, pick the one with the
        CHEAPEST connection edge to the current MST.
     b. Add that point to the MST. Add its edge cost to total.
     c. Now that this new point is in the MST, check all
        remaining unvisited points — can we reach them
        CHEAPER through this new point? If yes, update.

4. Return total cost.


The key insight: always greedily pick the cheapest available edge that expands the MST by one new point.

N points  →  exactly N-1 edges
            NO cycles ever
            ALL points connected

   so We maintain
    A
  B   C
  and D whether connected with C or B will  be determined by overall cost of the paths

  Time:  O(N² log N)
         N² → we examine every point pair
         log N → each heap push/pop

Space: O(N²) worst case for heap entries
         (each point can be pushed multiple times)
     */


    public static int minCostConnectPoints(int[][] points) {

        // Total number of points
        int n = points.length;

        // Edge case: if only one point, no connections needed
        if (n == 1) return 0;

        // -------------------------------------------------------
        // min_cost[i] = cheapest known edge cost to pull point i
        // into the MST from any already-included point.
        // Start with infinity — we don't know any edges yet.
        // -------------------------------------------------------
        int[] minCost = new int[n];
        for (int i = 0; i < n; i++) {
            minCost[i] = Integer.MAX_VALUE;
        }

        // -------------------------------------------------------
        // inMST[i] = true means point i is already committed
        // to the MST. We never revisit committed points.
        // -------------------------------------------------------
        boolean[] inMST = new boolean[n];

        // -------------------------------------------------------
        // Start from point 0 (arbitrary — MST result is same
        // regardless of which point we start from).
        // Cost to add the very first point is 0.
        // -------------------------------------------------------
        minCost[0] = 0;

        // -------------------------------------------------------
        // Min-heap (Priority Queue) stores int[] {cost, pointIndex}
        // Always gives us the cheapest available next point first.
        // -------------------------------------------------------
        PriorityQueue<int[]> heap = new PriorityQueue<>(
                (a, b) -> a[0] - b[0]  // sort by cost ascending .. pop will give min cost
        );

        // Push starting point with cost 0
        heap.offer(new int[]{0, 0});

        // This will accumulate our final answer
        int totalCost = 0;

        // -------------------------------------------------------
        // MAIN LOOP — keep going until heap is empty.
        // Each valid iteration adds exactly one new point to MST.
        // We need exactly N iterations (one per point).
        // -------------------------------------------------------
        while (!heap.isEmpty()) {

            // ---------------------------------------------------
            // Pop the cheapest available edge from the heap.
            // curr[0] = edge cost, curr[1] = point index
            // ---------------------------------------------------
            int[] curr = heap.poll();
            int cost = curr[0];
            int pointIndex = curr[1];

            // ---------------------------------------------------
            // STALE ENTRY CHECK:
            // We may have pushed point pointIndex multiple times with
            // different costs as we found cheaper edges to it.
            // If pointIndex is already in MST, this is an outdated entry.
            // Skip it.
            // ---------------------------------------------------
            if (inMST[pointIndex]) continue;

            // ---------------------------------------------------
            // COMMIT: Mark point pointIndex as part of the MST.
            // Add its edge cost to the running total.
            // ---------------------------------------------------
            inMST[pointIndex] = true;
            totalCost += cost;

            // ---------------------------------------------------
            // RELAXATION STEP:
            // Now that pointIndex is in the MST, check every unvisited
            // point v — can we reach v cheaper through pointIndex than
            // what we previously knew?
            //
            // This is the heart of Prim's algorithm.
            // ---------------------------------------------------
            for (int v = 0; v < n; v++) {

                // Skip points already committed to the MST
                if (inMST[v]) continue;

                // Compute Manhattan distance from pointIndex to v
                // Manhattan = |x1 - x2| + |y1 - y2|
                int distanceCosOfIndex
                        = Math.abs(points[pointIndex][0] - points[v][0])
                        + Math.abs(points[pointIndex][1] - points[v][1]);

                // -------------------------------------------
                // If this new edge is cheaper than the best
                // known way to re
                // ach
                // v, update it.
                //
                // Example from our A,B,C discussion:
                //   C→B was 8, but once A joined MST,
                //   A→B = 2 which is cheaper, so we updated.
                // -------------------------------------------
                if (distanceCosOfIndex
                 < minCost[v]) {
                    minCost[v] = distanceCosOfIndex
                ;

                    // Push updated cheaper cost into heap.
                    // Old entry for v stays in heap but will
                    // be caught by stale-entry check above.
                    heap.offer(new int[]{distanceCosOfIndex
                , v});
                }
            }
        }

        // -------------------------------------------------------
        // All N points are now in the MST.
        // totalCost holds the sum of the N-1 cheapest edges
        // that connect everything with no cycles.
        // -------------------------------------------------------
        return totalCost;
    }

    // -----------------------------------------------------------
    // MAIN METHOD — Test all cases
    // -----------------------------------------------------------
    public static void main(String[] args) {

        // -------------------------------------------------------
        // Test 1: Standard example
        // Points: [0,0], [2,2], [3,10], [5,2], [7,0]
        // Expected output: 20
        // MST edges: [0,0]-[2,2]=4, [2,2]-[5,2]=3,
        //            [5,2]-[7,0]=4, [2,2]-[3,10]=9  → total=20
        // -------------------------------------------------------
        int[][] test1 = {{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}};
        System.out.println("Test 1: " + minCostConnectPoints(test1));
        // Expected: 20

        // -------------------------------------------------------
        // Test 2: Three points
        // Points: [3,12], [-2,5], [-4,1]
        // Expected output: 18
        // -------------------------------------------------------
        int[][] test2 = {{3, 12}, {-2, 5}, {-4, 1}};
        System.out.println("Test 2: " + minCostConnectPoints(test2));
        // Expected: 18

        // -------------------------------------------------------
        // Test 3: Our A,B,C discussion example
        // A=[0,0], B=[1,0], C=[0,5]
        // A→B = 1, A→C = 5, B→C = 6
        // MST picks A-B (1) and A-C (5) = 6
        // NOT B-C (6) directly
        // -------------------------------------------------------
        int[][] test3 = {{0, 0}, {1, 0}, {0, 5}};
        System.out.println("Test 3: " + minCostConnectPoints(test3));
        // Expected: 6

        // -------------------------------------------------------
        // Test 4: Single point — no edges needed
        // Expected output: 0
        // -------------------------------------------------------
        int[][] test4 = {{0, 0}};
        System.out.println("Test 4: " + minCostConnectPoints(test4));
        // Expected: 0

        // -------------------------------------------------------
        // Test 5: Two points — only one possible edge
        // Points: [0,0], [3,4]
        // Distance = |0-3| + |0-4| = 3 + 4 = 7
        // -------------------------------------------------------
        int[][] test5 = {{0, 0}, {3, 4}};
        System.out.println("Test 5: " + minCostConnectPoints(test5));
        // Expected: 7

        // -------------------------------------------------------
        // Test 6: All points on same horizontal line
        // Points: [0,0], [1,0], [2,0], [3,0]
        // Each adjacent pair costs 1, total = 3
        // -------------------------------------------------------
        int[][] test6 = {{0, 0}, {1, 0}, {2, 0}, {3, 0}};
        System.out.println("Test 6: " + minCostConnectPoints(test6));
        // Expected: 3
    }
}

