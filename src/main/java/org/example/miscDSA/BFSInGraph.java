package org.example.miscDSA;

import java.util.*;


public class BFSInGraph {
    /*
    t any point during BFS, every vertex is in exactly one of three states:
UNDISCOVERED → DISCOVERED → PROCESSED

Start: all vertices UNDISCOVERED
When we first see a vertex: → DISCOVERED (added to queue)
When we finish all its neighbors ie all it neigbrs put in queue: → PROCESSED

BFS(start):
    mark start as DISCOVERED
    enqueue(start)

    while queue not empty:
        vertex = dequeue()
        for each neighbor:
            if neighbor is UNDISCOVERED:
                mark neighbor DISCOVERED
                enqueue(neighbor)
        mark vertex PROCESSED
     */


    enum State {
        UNDISCOVERED,
        DISCOVERED,
        PROCESSED
    }

    public static void bfs(Map<Integer, List<Integer>> graph, int start) {

        Map<Integer, State> state = new HashMap<>();

        /*
         * Initially all vertices are undiscovered.
         */
        for (int node : graph.keySet()) {
            state.put(node, State.UNDISCOVERED);
        }

        Queue<Integer> queue = new LinkedList<>();

        /*
         * Start node becomes discovered.
         */
        state.put(start, State.DISCOVERED);

        queue.offer(start);

        while (!queue.isEmpty()) {

            int current = queue.poll();

            System.out.println("Processing node: " + current);

            /*
             * Explore neighbors.
             */
            for (int neighbor : graph.get(current)) {

                /*
                 * Only visit undiscovered nodes.
                 */
                if (state.get(neighbor) == State.UNDISCOVERED) {

                    state.put(neighbor, State.DISCOVERED);

                    queue.offer(neighbor);

                    System.out.println(
                            "  Discovered neighbor: " + neighbor
                    );
                }
            }

            /*
             * Finished exploring all neighbors.
             */
            state.put(current, State.PROCESSED);

            System.out.println(
                    "  Node " + current + " processed."
            );
        }
    }

    public static void main(String[] args) {

        Map<Integer, List<Integer>> graph = new HashMap<>();

        graph.put(1, Arrays.asList(2, 3));
        graph.put(2, Arrays.asList(1, 4, 5));
        graph.put(3, Arrays.asList(1));
        graph.put(4, Arrays.asList(2));
        graph.put(5, Arrays.asList(2));

        bfs(graph, 1);
    }
}


