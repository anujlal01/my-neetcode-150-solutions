package org.example.graphs;
/*
Given a reference of a node in a connected undirected graph.

Return a deep copy (clone) of the graph.

Each node in the graph contains a value (int) and a list (List[Node]) of its neighbors.

class Node {
    public int val;
    public List<Node> neighbors;
}
Test case format:

For simplicity, each node's value is the same as the node's index (1-indexed).
For example, the first node with val == 1, the second node with val == 2, and so on.
The graph is represented in the test case using an adjacency list.

An adjacency list is a collection of unordered lists used to represent a finite graph.
Each list describes the set of neighbors of a node in the graph.

The given node will always be the first node with val = 1. You must return the copy of the given
node as a reference to the cloned graph.

Example 1:

Input: adjList = [[2,4],[1,3],[2,4],[1,3]]
Output: [[2,4],[1,3],[2,4],[1,3]]
Explanation: There are 4 nodes in the graph.
1st node (val = 1)'s neighbors are 2nd node (val = 2) and 4th node (val = 4).
2nd node (val = 2)'s neighbors are 1st node (val = 1) and 3rd node (val = 3).
3rd node (val = 3)'s neighbors are 2nd node (val = 2) and 4th node (val = 4).
4th node (val = 4)'s neighbors are 1st node (val = 1) and 3rd node (val = 3).
 */

import java.util.*;

public class  CloneGraph {


    // HashMap: original node → cloned node
    // Prevents infinite loops on cycles AND tracks already-cloned nodes
    private final Map<Node, Node> cloneMap = new HashMap<>();

    // -------------------------------------------------------
    // PRINT HELPER
    // BFS traversal to print adjacency list of any graph
    // -------------------------------------------------------
    private static void printGraphBFS(Node node) {

        if (node == null) {
            System.out.println("Empty graph");
            return;
        }

        Set<Integer> visited = new HashSet<>();
        //fifo
        Queue<Node> queue = new LinkedList<>();

        queue.add(node);
        visited.add(node.val);

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            System.out.print("Node " + current.val + " → neighbors: [");

            for (int i = 0; i < current.neighbors.size(); i++) {
                System.out.print(current.neighbors.get(i).val);
                if (i < current.neighbors.size() - 1) System.out.print(", ");

                if (!visited.contains(current.neighbors.get(i).val)) {
                    visited.add(current.neighbors.get(i).val);
                    queue.add(current.neighbors.get(i));
                }
            }
            System.out.println("]");
        }
    }

    // -------------------------------------------------------
// PRINT HELPER — DFS version
// Uses a visited set to avoid infinite loop on cycles
// -------------------------------------------------------
    private static void printGraphDFS(Node node) {

        if (node == null) {
            System.out.println("Empty graph");
            return;
        }

        // Visited set to avoid printing the same node twice
        // and to prevent infinite recursion on cycles
        Set<Integer> visited = new HashSet<>();

        dfsPrint(node, visited);
    }

    private static void dfsPrint(Node node, Set<Integer> visited) {

        // Base case: if this node has already been visited, stop
        if (visited.contains(node.val)) {
            return;
        }

        // Mark current node as visited BEFORE recursing into neighbors
        // Same idea as cloneMap in dfsClone — prevents infinite loops on cycles
        visited.add(node.val);

        // Print this node and its neighbor values
        System.out.print("Node " + node.val + " → neighbors: [");
        for (int i = 0; i < node.neighbors.size(); i++) {
            System.out.print(node.neighbors.get(i).val);
            if (i < node.neighbors.size() - 1) System.out.print(", ");
        }
        System.out.println("]");

        // Recursively visit each neighbor
        for (Node neighbor : node.neighbors) {
            dfsPrint(neighbor, visited);
        }
    }

    // -------------------------------------------------------
    // MAIN — builds Example 1 graph and clones it
    //
    //   1 -- 2
    //   |    |
    //   4 -- 3
    //
    // adjList = [[2,4],[1,3],[2,4],[1,3]]
    // -------------------------------------------------------
    public static void main(String[] args) {

        // Build original graph
        Node node1 = new Node(1);
        Node node2 = new Node(2);
        Node node3 = new Node(3);
        Node node4 = new Node(4);

        node1.neighbors.add(node2);
        node1.neighbors.add(node4);
        node2.neighbors.add(node1);
        node2.neighbors.add(node3);
        node3.neighbors.add(node2);
        node3.neighbors.add(node4);
        node4.neighbors.add(node1);
        node4.neighbors.add(node3);

        System.out.println("=== Original Graph ===");
        //printGraph(node1);

        // Clone it
        CloneGraph solution = new CloneGraph();
        Node clonedNode1 = solution.cloneGraph(node1);

        System.out.println("\n=== Cloned Graph ===");
        //printGraph(clonedNode1);

        // Verify deep copy — same structure, different objects in memory
        System.out.println("\n=== Deep Copy Verification ===");
        System.out.println("Original node1 == Cloned node1 (same object)? " + (node1 == clonedNode1));         // false
        System.out.println("Original val   == Cloned val   (same value)?  " + (node1.val == clonedNode1.val)); // true
    }

    // -------------------------------------------------------
    // MAIN CLONE FUNCTION
    // Entry point — starts DFS from node 1
    // -------------------------------------------------------
    public Node cloneGraph(Node node) {

        // Edge case: empty graph
        if (node == null) {
            return null;
        }

        return dfsClone(node);
    }

    // -------------------------------------------------------
    // DFS HELPER
    // Recursively clones a node and all its neighbors
    // -------------------------------------------------------
    private Node dfsClone(Node original) {

        // If already cloned, return the existing clone immediately
        // This breaks cycles — e.g. 1→2→1→2→... stops here
        if (cloneMap.containsKey(original)) {
            return cloneMap.get(original);
        }

        // Create a new node with the same value
        Node clone = new Node(original.val);

        // Register in map BEFORE recursing into neighbors
        // If we do it after, cycles would still cause infinite recursion
        cloneMap.put(original, clone);

        // Clone each neighbor recursively and wire it up
        for (Node neighbor : original.neighbors) {
            clone.neighbors.add(dfsClone(neighbor));
        }

        return clone;
    }

    // Definition of a graph node
    static class Node {
        public int val;
        public List<Node> neighbors;

        public Node(int val) {
            this.val = val;
            this.neighbors = new ArrayList<>();
        }
    }
}

