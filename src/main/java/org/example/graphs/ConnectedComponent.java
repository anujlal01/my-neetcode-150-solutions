package org.example.graphs;

/*
You're given a graph of n nodes (labeled 0 to n-1) and a list of edges.
A connected component is a group of nodes where you can get from any node to any other node by
following edges.
Isolated nodes with no edges count as their own component.
The task: count how many of these groups exist.
 */

import java.util.ArrayList;
import java.util.List;

public class ConnectedComponent {
    /*
      /*
    The cleanest approach is to iterate through every node. If a node hasn't been visited yet, i
    t must be the start of a new component —
    so you do a DFS/BFS from it, marking everything you can reach. Then keep going
    through the node list.

    Step-by-step with Example 1
n=5, edges [[0,1],[1,2],[3,4]]

Node 0 not visited → count = 1, DFS from 0 → visits 1 → visits 2
Node 1 already visited → skip
Node 2 already visited → skip
Node 3 not visited → count = 2, DFS from 3 → visits 4
Node 4 already visited → skip
Return 2 ✓

count is not how many nodes are connected in a graph but how many "island" of graph exists or
how many separate graph exists.
     */


    static List<List<Integer>> adj;
    static boolean[] visited;

    public static void main(String[] args) {
        // Example 1
        int n1 = 5;
        int[][] edges1 = {{0, 1}, {1, 2}, {3, 4}};
        System.out.println("Example 1 Output: " + countComponents(n1, edges1)); // 2

        // Example 2
        int n2 = 5;
        int[][] edges2 = {{0, 1}, {1, 2}, {2, 3}, {3, 4}};
        System.out.println("Example 2 Output: " + countComponents(n2, edges2)); // 1
    }

    public static int countComponents(int n, int[][] edges) {
        // Build adjacency list
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        for (int[] edge : edges) {
            int a = edge[0];
            int b = edge[1];
            adj.get(a).add(b);
            adj.get(b).add(a);
        }

        visited = new boolean[n];
        int count = 0;

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                count++;       // new component found
                dfs(i);        // mark everything reachable
            }
        }

        return count;
    }

    static void dfs(int node) {
        visited[node] = true;
        for (int neighbor : adj.get(node)) {
            if (!visited[neighbor]) {
                dfs(neighbor);
            }
        }
    }
}

