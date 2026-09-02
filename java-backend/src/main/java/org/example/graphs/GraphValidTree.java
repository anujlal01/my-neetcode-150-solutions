package org.example.graphs;
/*
LeetCode 261  Graph Valid Tree
Given n nodes labeled from 0 to n - 1 and a list of undirected edges (each edge is a pair of nodes),
write a function to check whether these edges make up a valid tree.

You can assume that no duplicate edges will appear in edges. Since all edges are undirected, [0, 1]
is the same as [1, 0] and thus will not appear together in edges.

Example 1:
Input: n = 5 edges = [[0, 1], [0, 2], [0, 3], [1, 4]]
Output: true.

Example 2:
Input: n = 5 edges = [[0, 1], [1, 2], [2, 3], [1, 3], [1, 4]]
Output: false.

A graph is a valid tree if it satisfies both conditions:

1. All nodes are connected — one single component (no islands)
2. No cycles — exactly n-1 edges, and no loops

Why n-1 edges?
n=5 nodes → exactly 4 edges needed

So the first quick check before even doing DFS:
if edges.length != n - 1 → return false immediately

Example 1 — edges = [[0,1],[0,2],[0,3],[1,4]]
        0
      / | \
     1  2  3
     |
     4

4 edges, 5 nodes → n-1 ✓
All nodes reachable from 0 ✓
No cycle ✓  → true

Example 2 — edges = [[0,1],[1,2],[2,3],[1,3],[1,4]]
    0
    |
    1 --- 4
   / \
  2   3
   \ /
    (cycle between 1-2-3)

 */

import java.util.ArrayList;
import java.util.List;

public class GraphValidTree {

    static List<List<Integer>> adj;
    static boolean[] visited;

    public static void main(String[] args) {
        // Example 1
        int n1 = 5;
        int[][] edges1 = {{0, 1}, {0, 2}, {0, 3}, {1, 4}};
        System.out.println("Example 1 Output: " + validTree(n1, edges1)); // true

        // Example 2
        int n2 = 5;
        int[][] edges2 = {{0, 1}, {1, 2}, {2, 3}, {1, 3}, {1, 4}};
        System.out.println("Example 2 Output: " + validTree(n2, edges2)); // false
    }

    public static boolean  validTree(int n, int[][] edges) {
        // Build adjacency list
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            int a = edge[0];
            int b = edge[1];

            /*
            An undirected edge [0, 1] means:
            You can travel from node 0 to node 1
            You can also travel from node 1 to node 0
             */
            adj.get(a).add(b);
            adj.get(b).add(a);
        }

        visited = new boolean[n];

        // Condition 1: no cycle exists (start DFS from node 0, no parent so -1)
        if (dfs(0, -1)) return false;

        // Condition 2: all nodes connected (no islands)
        for (int i = 0; i < n; i++) {
            if (!visited[i]) return false;
        }

        return true;
    }

    // Returns true if cycle detected, false if clean
    static boolean dfs(int node, int parent) {
        visited[node] = true;

        for (int neighbor : adj.get(node)) {
            if (!visited[neighbor]) {
                // not visited yet — go deeper
                if (dfs(neighbor, node)) return true;
            } else if (neighbor != parent) {
                // already visited AND not the parent we came from → cycle!
                System.out.println("Cycle detected at node: " + neighbor);
                return true;
            }
            // if neighbor == parent → just the edge we came from, skip silently
        }

        return false; // no cycle found from this node
    }
}