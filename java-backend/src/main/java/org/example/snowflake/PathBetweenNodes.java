package org.example.snowflake;

import java.util.*;

public class PathBetweenNodes {

    /**
     * Finds the shortest path (fewest edges -- unweighted graph) between
     * source and destination, given a list of [from, to] edges.
     *
     * @param edges        list of [from, to] pairs (graph is treated as
     *                     undirected -- we add both directions defensively,
     *                     even though this particular input already lists
     *                     each edge both ways)
     * @param source       starting city
     * @param destination  target city
     * @return list of cities forming the shortest path, inclusive of both
     *         endpoints; empty list if no path exists
     */
    public static List<Integer> shortestPath(int[][] edges, int source, int destination) {
        // 1. Build adjacency list.
        Map<Integer, List<Integer>> graph = new HashMap<>();
        for (int[] edge : edges) {
            int from = edge[0];
            int to = edge[1];
            graph.computeIfAbsent(from, x -> new ArrayList<>()).add(to);
            graph.computeIfAbsent(to, x -> new ArrayList<>()).add(from); // undirected, defensive
        }

        if (source == destination) {
            return new ArrayList<>(List.of(source));
        }

        // 2. BFS from source, recording parent pointers for path reconstruction.
        Queue<Integer> queue = new LinkedList<>();
        Map<Integer, Integer> parent = new HashMap<>();
        Set<Integer> visited = new HashSet<>();

        queue.add(source);
        visited.add(source);

        boolean found = false;
        while (!queue.isEmpty() && !found) {
            int current = queue.poll();
            for (int neighbor : graph.getOrDefault(current, Collections.emptyList())) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    if (neighbor == destination) {
                        found = true;
                        break; // shortest path to destination found, stop expanding
                    }
                    queue.add(neighbor);
                }
            }
        }

        if (!visited.contains(destination)) {
            return new ArrayList<>(); // unreachable
        }

        // 3. Walk parent pointers back from destination to source, then reverse.
        LinkedList<Integer> path = new LinkedList<>();
        int node = destination;
        while (node != source) {
            path.addFirst(node);
            node = parent.get(node);
        }
        path.addFirst(source);

        return path;
    }

    public static void main(String[] args) {
        int[][] edges = {
                {0, 1}, {1, 0},
                {1, 2}, {2, 1},
                {2, 3}, {3, 2},
                {3, 4}, {4, 3},
                {0, 4}, {4, 0}
        };
        System.out.println(shortestPath(edges, 1, 4)); // expect [1, 0, 4]
    }
}
