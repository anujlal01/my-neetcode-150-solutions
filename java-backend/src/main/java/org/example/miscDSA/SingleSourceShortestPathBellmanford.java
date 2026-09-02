package org.example.miscDSA;
/*
Bellman-Ford Algorithm is a graph algorithm used to find:

Shortest distance from one source node to every other node

even when the graph contains: negative edge weights

What Makes Bellman-Ford Special?
unlike Dijkstra's Algorithm, Bellman-Ford can: andle negative edges

Dijkstra assumes:Once shortest path to a node is found,it never improves later.
Negative edges break this assumption. A later negative edge could produce a shorter path.

Bellman-Ford does not make this assumption.


 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SingleSourceShortestPathBellmanford {
/*
Bellman-Ford repeatedly tries to improve distances.
This process is called  edge relaxation
Suppose: distance[u] + weight(u,v) < distance[v]
Then we found a better path to v.
distance[v] = distance[u] + weight(u,v)

algo
For a graph with:
V vertices
we relax all edges:
V - 1 times
 */


    /*
     * Bellman-Ford Algorithm
     *
     * Finds shortest path from ONE source node
     * to ALL other nodes.
     *
     * Works even when graph contains
     * NEGATIVE edge weights.
     *
     * Also detects NEGATIVE CYCLES.
     */


    /*
     * Edge class represents a directed edge:
     *
     * from ----weight----> to
     */
    static class Edge {

        int from;
        int to;
        int weight;

        public Edge(int from, int to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    /*
     * Bellman-Ford Algorithm
     *
     * Parameters:
     * vertices = total number of vertices
     * edges    = list of graph edges
     * source   = starting node
     */
    public static void bellmanFord(
            int vertices,
            List<Edge> edges,
            int source
    ) {

        /*
         * distance[i]
         *
         * Stores shortest known distance
         * from source -> i
         */
        int[] distance = new int[vertices];

        /*
         * Initialize all distances to infinity.
         *
         * Integer.MAX_VALUE is used
         * to represent infinity.
         */
        Arrays.fill(distance, Integer.MAX_VALUE);

        /*
         * Distance from source to itself is 0.
         */
        distance[source] = 0;

        /*
         * Relax ALL edges exactly V - 1 times.
         *
         * Why V - 1?
         *
         * A shortest path can contain
         * at most V - 1 edges.
         *
         * After V - 1 passes,
         * all shortest paths should stabilize.
         */
        for (int i = 1; i <= vertices - 1; i++) {

            /*
             * Process every edge in graph.
             */
            for (Edge edge : edges) {

                int from = edge.from;
                int to = edge.to;
                int weight = edge.weight;

                /*
                 * If source node of current edge
                 * is unreachable,
                 * skip this edge.
                 *
                 * Otherwise:
                 *
                 * Integer.MAX_VALUE + weight
                 * could overflow.
                 * At the beginning, only the source node is reachable.
                 * so we start with edge which which from  vertice is source
                 *
                 * "If we still cannot reach 'from', then we cannot use it to relax another edge."
                 *
                 */
                if (distance[from] == Integer.MAX_VALUE) {
                    continue;
                }

                /*
                 * Relaxation Step
                 *
                 * Check whether going through
                 * current edge gives a shorter path.
                 *
                 * Current path:
                 *
                 * source -> from
                 *
                 * Possible new path:
                 *
                 * source -> from -> to
                 */
                if (distance[from] + weight
                        < distance[to]) {

                    /*
                     * Found shorter path,
                     * so update distance.
                     */
                    distance[to] =
                            distance[from] + weight;
                }
            }
        }

        /*
         * NEGATIVE CYCLE DETECTION
         *
         * If we can STILL relax an edge
         * after V - 1 iterations,
         * graph contains a negative cycle.
         */
        boolean hasNegativeCycle = false;

        for (Edge edge : edges) {

            int from = edge.from;
            int to = edge.to;
            int weight = edge.weight;

            /*
             * Skip unreachable nodes.
             */
            if (distance[from] == Integer.MAX_VALUE) {
                continue;
            }

            /*
             * If another shorter path exists,
             * negative cycle detected.
             */
            if (distance[from] + weight
                    < distance[to]) {

                hasNegativeCycle = true;

                break;
            }
        }

        /*
         * Print result.
         */
        if (hasNegativeCycle) {

            System.out.println(
                    "Graph contains a negative cycle."
            );
        } else {

            System.out.println(
                    "Shortest distances from source:"
            );

            for (int i = 0; i < vertices; i++) {

                /*
                 * Infinity means node unreachable.
                 */
                if (distance[i] == Integer.MAX_VALUE) {

                    System.out.println(
                            "Node "
                                    + i
                                    + " -> INF"
                    );
                } else {

                    System.out.println(
                            "Node "
                                    + i
                                    + " -> "
                                    + distance[i]
                    );
                }
            }
        }
    }

    public static void main(String[] args) {

        /*
         * Example Graph
         *
         * Graph:
         *
         * 0 ----4----> 1
         * |            |
         * |            |
         * 5           -10
         * |            |
         * v            v
         * 2 <-----------
         *
         * Expected shortest paths:
         *
         * 0 -> 0 = 0
         * 0 -> 1 = 4
         * 0 -> 2 = -6
         */

        int vertices = 3;

        List<Edge> edges = new ArrayList<>();

        /*
         * Add directed edges:
         *
         * from, to, weight
         */

        edges.add(new Edge(0, 1, 4));

        edges.add(new Edge(0, 2, 5));

        edges.add(new Edge(1, 2, -10));

        /*
         * Starting source node.
         */
        int source = 0;

        /*
         * Run Bellman-Ford Algorithm.
         */
        bellmanFord(vertices, edges, source);
    }
}
