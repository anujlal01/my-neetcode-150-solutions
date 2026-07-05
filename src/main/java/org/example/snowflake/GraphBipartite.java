package org.example.snowflake;

/*
LeetCode 785: Is Graph Bipartite?
A graph is bipartite if you can split all its nodes into two groups such that every edge connects
a node from group A to a node from group B — meaning no two adjacent nodes (connected by an edge)
belong to the same group.
A few important details:

The graph may be disconnected (not all nodes are reachable from a single starting node) — so you must check every component.
The graph has no self-loops and no duplicate edges.
A graph with no edges is always bipartite (trivially).
A graph is bipartite if and only if it contains no odd-length cycles — a cycle of length 3 (triangle), 5, 7, etc. makes it impossible to 2-color.

Example:
Input:
graph = [[1,3], [0,2], [1,3], [0,2]]
          ↑       ↑      ↑      ↑
        i=0     i=1    i=2    i=3
So reading it out:
graph[0] = [1, 3]  → node 0 is connected to node 1 and node 3
graph[1] = [0, 2]  → node 1 is connected to node 0 and node 2
graph[2] = [1, 3]  → node 2 is connected to node 1 and node 3
graph[3] = [0, 2]  → node 3 is connected to node 0 and node 2

List of Edges

From the above, the edges are:
0 — 1
0 — 3
1 — 2
2 — 3



This represents:
0 - 1
|   |
3 - 2

Output: true — you can color 0 and 2 as group A, and 1 and 3 as group B.
No two adjacent nodes share a group.
 */

import java.util.LinkedList;
import java.util.Queue;

public class GraphBipartite {

    /*

    The Core Idea: 2-Coloring
The question reduces to: can you color every node with one of two colors (say RED and BLUE) such that no two adjacent nodes share the same color?
If yes → bipartite. If no → not bipartite.

The Tool: BFS
We use BFS (Breadth First Search) to traverse the graph. As we visit each node, we assign it a color, and force all its neighbors to take the opposite color.

The Algorithm Step by Step

Step 1: Start at any unvisited node, color it RED.
color[startNode] = RED
add startNode to queue

Step 2: For each node we pop from the queue, look at all its neighbors:
if neighbor is UNCOLORED:
    color it the OPPOSITE of current node
    add it to queue

if neighbor is SAME COLOR as current node:
    CONFLICT → return false (not bipartite)

if neighbor is OPPOSITE COLOR:
    that's fine → do nothing, continue

Step 3: Repeat until queue is empty.
If we finish without any conflict → this component is bipartite.

Step 4: Repeat for all unvisited nodes.
This is critical — the graph may be disconnected (multiple separate components).
A single BFS from one node won't reach all nodes. So we loop through every node and start a fresh BFS
from any that haven't been colored yet.

     */

    public boolean isBipartite(int[][] graph) {
        int n = graph.length;

        // color array: 0 = uncolored, 1 = red, -1 = blue
        int[] color = new int[n];

        // Must check every node because graph may be disconnected
        for (int i = 0; i < n; i++) {
            // Only start BFS from unvisited nodes
            if (color[i] == 0) {
                if (!bfs(graph, color, i)) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean bfs(int[][] graph, int[] color, int start) {
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(start);
        color[start] = 1; // color starting node RED

        while (!queue.isEmpty()) {
            int node = queue.poll();

            // Check all neighbors of current node
            for (int neighbor : graph[node]) {
                if (color[neighbor] == 0) {
                    // Neighbor uncolored → color it opposite of current node
                    color[neighbor] = -color[node];
                    queue.offer(neighbor);
                } else if (color[neighbor] == color[node]) {
                    // Neighbor has same color as current node → not bipartite
                    return false;
                }
                // If neighbor has opposite color → that's fine, continue
            }
        }

        return true;
    }

    public static void main(String[] args) {
        GraphBipartite sol = new GraphBipartite();

        // Test 1: square graph → bipartite, expect true
        //   0 - 1
        //   |   |
        //   3 - 2
        int[][] graph1 = {{1, 3}, {0, 2}, {1, 3}, {0, 2}};
        System.out.println("Test 1: " + sol.isBipartite(graph1)); // expect true

        // Test 2: triangle inside → not bipartite, expect false
        // 0 connects to 1,2,3
        // 1 connects to 0,2
        // 2 connects to 0,1,3
        // 3 connects to 0,2
        int[][] graph2 = {{1, 2, 3}, {0, 2}, {0, 1, 3}, {0, 2}};
        System.out.println("Test 2: " + sol.isBipartite(graph2)); // expect false

        // Test 3: disconnected graph, both components are bipartite → expect true
        //   0 - 1    2 - 3   (two separate edges, no connection between them)
        int[][] graph3 = {{1}, {0}, {3}, {2}};
        System.out.println("Test 3: " + sol.isBipartite(graph3)); // expect true

        // Test 4: single node, no edges → expect true
        int[][] graph4 = {{}};
        System.out.println("Test 4: " + sol.isBipartite(graph4)); // expect true

        // Test 5: odd cycle (triangle) → expect false
        //   0 - 1
        //    \ /
        //     2
        int[][] graph5 = {{1, 2}, {0, 2}, {0, 1}};
        System.out.println("Test 5: " + sol.isBipartite(graph5)); // expect false

        // Test 6: even cycle (hexagon) → expect true
        //   0 - 1 - 2
        //   |       |
        //   5 - 4 - 3
        int[][] graph6 = {{1, 5}, {0, 2}, {1, 3}, {2, 4}, {3, 5}, {4, 0}};
        System.out.println("Test 6: " + sol.isBipartite(graph6)); // expect true
    }
}
