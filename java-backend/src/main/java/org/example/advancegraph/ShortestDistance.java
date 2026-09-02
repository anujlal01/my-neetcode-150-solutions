package org.example.advancegraph;

import java.util.*;
public class ShortestDistance {

    /*
    You're given a directed, weighted graph where:
Nodes are labeled 1 to n
Each edge has a travel time (weight)
A signal starts from node k
The signal spreads outward to all reachable nodes

The question: What is the minimum time until every single node has received the signal?
The key insight is: the signal travels along the shortest paths simultaneously.
So the last node to receive the signal determines the answer — you need the shortest path from k to
every node, then take the maximum of all those shortest paths.

Walking Through Example 1
times = [[2,1,1],[2,3,1],[3,4,1]], n = 4, k = 2
Building the graph:
Node 2 → Node 1 (cost 1)
Node 2 → Node 3 (cost 1)
Node 3 → Node 4 (cost 1)
Visually:
        1
   2 ──────► 1
   │
 1 │
   ▼    1
   3 ──────► 4
Signal starts at Node 2 (k=2). We track the shortest known distance to every node.

Step            Action                  dist[1]     dist[2]     dist[3]     dist[4]
Init            Start at k=2                ∞         0             ∞          ∞
Visit Node 2    Relax neighbors 1 and 3     1         0             1           ∞
Visit Node 1    No outgoing edges           1         0             1           ∞
Visit Node 3    Relax neighbor 4: 1+1=2     1         0             1           2
Visit Node 4    No outgoing edges           1         0             1           2

All shortest paths from Node 2:

Node 2 → Node 1: 1
Node 2 → Node 2: 0
Node 2 → Node 3: 1
Node 2 → Node 4: 2

The last node to receive the signal is Node 4 at time 2.
Answer = max(0, 1, 1, 2) = 2 ✅

 Dijkstra's algorithm finds the shortest path from one source node to all other nodes in a
 graph with non-negative edge weights.
It is a greedy algorithm — at each step it commits to the node with the currently known minimum distance.
Once you've found the shortest path to a node, you never need to revisit it.
Why? Because all edge weights are non-negative, so any alternative path going through more
edges can only be equal or longer.

Step-by-Step Logic:
1. Initialize distances
Set the distance to the starting node (k) as 0. Set the distance to every other node as
infinity — meaning "we haven't found a way to reach it yet."
2. Use a priority queue (min-heap)
This is a data structure that always gives you the node with the smallest known distance next.
Think of it as a to-do list sorted by urgency — always process the cheapest node first.
3. Visit the cheapest unvisited node
Pull the node with the minimum distance from the priority queue. This node is now "settled" — its shortest distance is finalized.
4. Relax its neighbors
For each neighbor of the current node, check: "Is the path through the current node shorter than the best path I know to that neighbor?"

If yes → update the neighbor's distance and add it to the priority queue
If no → do nothing

5. Repeat until the queue is empty
Keep visiting the next cheapest node, relaxing neighbors each time. Once the queue is empty, all reachable nodes have their final shortest distances.
6. Answer the original question
Take the maximum value among all shortest distances. This is the time when the last node finally receives the signal. If any node still has distance infinity, it was unreachable → return -1.
     */




        public static int networkDelayTime(int[][] times, int n, int k) {

           Map<Integer, List<int[]>> graph = new HashMap<>();

            // ─────────────────────────────────────────────────────────────
            // STEP 1: BUILD THE GRAPH AS AN ADJACENCY LIST
            // ─────────────────────────────────────────────────────────────
            // We use a HashMap where:
            //   Key   = source node (integer)
            //   Value = list of int[] arrays, each array is {neighborNode, travelTime}
            //
            // Example: times = [[2,1,1],[2,3,1],[3,4,1]]
            // After building:
            //   graph[2] → [{1,1}, {3,1}]   meaning node 2 connects to node 1 (cost 1) and node 3 (cost 1)
            //   graph[3] → [{4,1}]           meaning node 3 connects to node 4 (cost 1)
            //   graph[1] → []                meaning node 1 has no outgoing edges
            //   graph[4] → []                meaning node 4 has no outgoing edges



            // Initialize every node with an empty neighbor list
            // This avoids NullPointerException when a node has no outgoing edges
            for (int i = 1; i <= n; i++) {
                graph.put(i, new ArrayList<>());
            }

            // Populate the graph with the given directed edges
            for (int[] edge : times) {
                int u = edge[0]; // source node
                int v = edge[1]; // destination node
                int w = edge[2]; // travel time / weight

                // Add destination and weight as a pair under the source node's list
                graph.get(u).add(new int[]{v, w});
            }

            // ─────────────────────────────────────────────────────────────
            // STEP 2: INITIALIZE DISTANCE ARRAY
            // ─────────────────────────────────────────────────────────────
            // dist[i] = the shortest known time for the signal to reach node i
            //
            // Initially:
            //   dist[k] = 0       → signal starts here, zero cost to reach itself
            //   dist[i] = ∞       → all other nodes are "unreachable" until proven otherwise
            //
            // We use index 1..n (ignore index 0), so array size is n+1

            int[] dist = new int[n + 1];
            Arrays.fill(dist, Integer.MAX_VALUE); // fill everything with "infinity"
            dist[k] = 0;                          // source node costs 0 to reach

            // ─────────────────────────────────────────────────────────────
            // STEP 3: SET UP THE MIN-HEAP PRIORITY QUEUE
            // ─────────────────────────────────────────────────────────────
            // The priority queue stores int[] arrays of {distance, node}
            // The comparator (a, b) -> a[0] - b[0] sorts by distance ASCENDING
            // So the node with the SMALLEST known distance is always at the top
            //
            // This is what makes Dijkstra "greedy" — always process the cheapest node first
            //
            // Why a min-heap?
            //   Without it, we'd have to scan all nodes to find the minimum each time → O(n²)
            //   With a min-heap, extracting the minimum is O(log n) → much faster

            PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);

            // Seed the queue with the starting node at distance 0
            // Format: {cost to reach this node, node number}
            pq.offer(new int[]{0, k});


            // ─────────────────────────────────────────────────────────────
            // STEP 4: DIJKSTRA'S MAIN LOOP
            // ─────────────────────────────────────────────────────────────
            // Keep processing until the queue is empty (all reachable nodes are settled)

            while (!pq.isEmpty()) {

                // Pull the node with the SMALLEST current distance from the queue
                // This node's shortest path is now finalized — we won't find a cheaper way
                int[] curr     = pq.poll();
                int currDist   = curr[0]; // the distance we used to reach this node
                int currNode   = curr[1]; // the node itself

                // ── STALE ENTRY CHECK ──────────────────────────────────────
                // It's possible this node was added to the queue multiple times
                // (once each time we found a shorter path to it).
                //
                // Example: We first found node 3 at cost 5, added {5, 3} to queue.
                //          Later we found a shorter path to node 3 at cost 2, added {2, 3}.
                //          When {2, 3} is processed first, dist[3] becomes 2.
                //          Later when {5, 3} is popped, currDist=5 > dist[3]=2 → SKIP it.
                //
                // Without this check, we'd wastefully re-process already-settled nodes.

                if (currDist > dist[currNode]) {
                    continue; // this is an outdated entry, skip it
                }

                // ── RELAX ALL NEIGHBORS ────────────────────────────────────
                // For each node directly reachable from currNode:
                //   Calculate: what would the total cost be if the signal went through currNode?
                //   If that new cost is CHEAPER than what we currently know → update!

                for (int[] neighbor : graph.get(currNode)) {
                    int nextNode = neighbor[0]; // the neighboring node
                    int weight   = neighbor[1]; // cost to travel from currNode to nextNode

                    // Total cost to reach nextNode via currNode
                    int newDist = dist[currNode] + weight;

                    // Only update if we found a SHORTER path than what's currently recorded
                    if (newDist < dist[nextNode]) {

                        dist[nextNode] = newDist; // update the shortest known distance

                        // Add nextNode to the queue with its updated (cheaper) distance
                        // We'll process it later when it becomes the cheapest in the queue
                        pq.offer(new int[]{newDist, nextNode});
                    }
                }
            }
            // At this point, dist[i] holds the shortest travel time from k to every node i
            // If dist[i] is still Integer.MAX_VALUE, node i was never reachable from k

            // ─────────────────────────────────────────────────────────────
            // STEP 5: COMPUTE THE FINAL ANSWER
            // ─────────────────────────────────────────────────────────────
            // The signal travels all paths SIMULTANEOUSLY from node k.
            // Every node receives the signal at its own shortest-path time.
            //
            // The question asks: when has the LAST node received the signal?
            // Answer = the MAXIMUM value in the dist[] array
            //
            // Example after Dijkstra on Example 1:
            //   dist[1]=1, dist[2]=0, dist[3]=1, dist[4]=2
            //   max = 2  ← node 4 is the last to receive the signal

            int maxDist = 0;

            for (int i = 1; i <= n; i++) {

                // If any node is still at "infinity", the signal never reached it
                // This happens when the graph is disconnected from k
                // Per the problem statement, return -1 in this case
                if (dist[i] == Integer.MAX_VALUE) {
                    return -1;
                }

                // Track the largest shortest-path distance seen so far
                maxDist = Math.max(maxDist, dist[i]);
            }

            // This maximum is the answer — time when the very last node gets the signal
            return maxDist;
        }

        // ─────────────────────────────────────────────────────────────────
        // MAIN METHOD — Tests all three examples
        // ─────────────────────────────────────────────────────────────────
        public static void main(String[] args) {

            // ── Example 1 ──────────────────────────────────────────────
            // Graph:  2→1 (cost 1),  2→3 (cost 1),  3→4 (cost 1)
            // Signal starts at node 2
            // Shortest paths:  2→1=1,  2→2=0,  2→3=1,  2→3→4=2
            // Last node to receive signal = node 4 at time 2
            // Expected output: 2
            int[][] times1 = {{2,1,1},{2,3,1},{3,4,1}};
            System.out.println("Example 1: " + networkDelayTime(times1, 4, 2)); // → 2

            // ── Example 2 ──────────────────────────────────────────────
            // Graph:  1→2 (cost 1)
            // Signal starts at node 1
            // Shortest paths:  1→1=0,  1→2=1
            // Last node to receive signal = node 2 at time 1
            // Expected output: 1
            int[][] times2 = {{1,2,1}};
            System.out.println("Example 2: " + networkDelayTime(times2, 2, 1)); // → 1

            // ── Example 3 ──────────────────────────────────────────────
            // Graph:  1→2 (cost 1)
            // Signal starts at node 2
            // Node 1 has NO incoming edges from node 2 — it's unreachable!
            // Expected output: -1
            int[][] times3 = {{1,2,1}};
            System.out.println("Example 3: " + networkDelayTime(times3, 2, 2)); // → -1
        }
    }


