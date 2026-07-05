package org.example.snowflake;

import java.util.*;

/*
 * Distributed Query Coordinator
 * ------------------------------
 * PROBLEM:
 *   A query is a DAG of stages: deps[i] = [a, b] means stage a must finish
 *   before stage b can start. Each stage has a fixed duration and must run
 *   on exactly one of k identical workers (a worker runs one stage at a time).
 *   Goal: return the minimum total time to finish all stages, respecting
 *   both the dependency order and the k-worker capacity limit.
 *
 *   This is the classic P|prec|Cmax problem (parallel identical machines,
 *   precedence constraints, minimize makespan) -- known to be NP-hard in
 *   general, so we solve it with a strong greedy heuristic rather than
 *   exact search.
 *
 * APPROACH:
 * Event-driven list scheduling, prioritized by "tail length"
 *   1. Build the DAG (children lists + indegree per stage).
 *   2. Topologically sort it (Kahn's algorithm).
 *   3. Walk the topo order BACKWARDS to compute tail[i] = duration[i] +
 *      max(tail[child]) for each stage -- i.e. the length of the longest
 *      remaining chain of work starting at stage i. This tells us which
 *      ready stage is most "urgent" to start (it's blocking the most
 *      downstream work), not just which one happens to be shortest.
 *   4. Simulate time with two heaps:
 *        - readyHeap: stages whose prerequisites are all done, ordered by
 *          tail[] descending (highest tail runs first)
 *        - busyHeap: stages currently running, ordered by finishTime
 *          ascending (always know what completes next)
 *      At each step: fill every free worker from readyHeap; if none can
 *      be filled, jump time forward to the next busyHeap completion,
 *      free that worker, and unlock any children whose indegree hits 0.
 *   5. Answer = the last (max) finish time across all stages.
 *
 *   Note: tail-based greedy is provably optimal for unit-duration stages
 *   or tree-shaped precedence (Hu's algorithm), but for general weighted
 *   DAGs it's a strong heuristic, not a certified optimum.
 *
 * COMPLEXITY: O(n log n + E) time, O(n + E) space
 *   (each stage pushed/popped from a heap once; each edge processed once
 *   for indegree bookkeeping).
 */

public class Imp_QueryScheduler {


    public static int minTimeToComplete(int n, int[][] deps, int[] duration, int k) {

        // ---------------------------------------------------------
        // STEP 1: Build the graph structures we need.
        //   children[i]  -> list of stages that depend on stage i
        //   indegree[i]  -> how many prerequisites stage i still has
        // Example: deps = [[0,2],[1,2],[2,3]]
        //   children[0] = [2], children[1] = [2], children[2] = [3]
        //   indegree[0]=0, indegree[1]=0, indegree[2]=2, indegree[3]=1
        // ---------------------------------------------------------
        List<List<Integer>> children = new ArrayList<>();
        for (int i = 0; i < n; i++) children.add(new ArrayList<>());
        int[] indegree = new int[n];

        for (int[] edge : deps) {
            int a = edge[0], b = edge[1];
            children.get(a).add(b);
            indegree[b]++;
        }

        // ---------------------------------------------------------
        // STEP 2: Topologically sort the DAG (Kahn's algorithm).
        // We need topo order so we can later process nodes in
        // REVERSE topo order to compute tail[] correctly
        // (a node's tail depends on its children's tail, so children
        // must be finalized first).
        //
        // Example trace:
        //   queue starts with indegree-0 nodes: [0, 1]
        //   pop 0 -> topoOrder=[0], decrement indegree[2] (2->1)
        //   pop 1 -> topoOrder=[0,1], decrement indegree[2] (1->0) -> push 2
        //   pop 2 -> topoOrder=[0,1,2], decrement indegree[3] (1->0) -> push 3
        //   pop 3 -> topoOrder=[0,1,2,3]
        // ---------------------------------------------------------
        int[] indegreeCopy = indegree.clone(); // preserve original for simulation later
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            if (indegreeCopy[i] == 0) queue.add(i);
        }

        int[] topoOrder = new int[n];
        int idx = 0;
        while (!queue.isEmpty()) {
            int node = queue.poll();
            topoOrder[idx++] = node;
            for (int child : children.get(node)) {
                indegreeCopy[child]--;
                if (indegreeCopy[child] == 0) queue.add(child);
            }
        }
        // topoOrder = [0, 1, 2, 3] for our example

        // ---------------------------------------------------------
        // STEP 3: Compute tail[i] by walking topoOrder BACKWARDS.
        // tail[i] = duration[i] + max(tail[child] for child in children[i])
        //           (or just duration[i] if no children -- it's a sink)
        //
        // Example trace (processing index 3 -> 2 -> 1 -> 0 in topoOrder):
        //   i=3 (stage 3): no children -> tail[3] = duration[3] = 1
        //   i=2 (stage 2): children=[3] -> tail[2] = duration[2] + tail[3]
        //                                          = 5 + 1 = 6
        //   i=1 (stage 1): children=[2] -> tail[1] = duration[1] + tail[2]
        //                                          = 2 + 6 = 8
        //   i=0 (stage 0): children=[2] -> tail[0] = duration[0] + tail[2]
        //                                          = 3 + 6 = 9
        // Final: tail = [9, 8, 6, 1]
        // ---------------------------------------------------------
        int[] tail = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            int node = topoOrder[i];
            int maxChildTail = 0;
            for (int child : children.get(node)) {
                maxChildTail = Math.max(maxChildTail, tail[child]);
            }
            tail[node] = duration[node] + maxChildTail;
        }

        // ---------------------------------------------------------
        // STEP 4: Event-driven simulation.
        //
        // readyHeap: max-heap of stage indices, ordered by tail[] descending
        //            (highest tail = most "urgent" = pick first)
        // busyHeap:  min-heap of [finishTime, stageId] for stages currently
        //            running, ordered by finishTime ascending
        //            (we always want to know: what finishes NEXT?)
        // ---------------------------------------------------------
        //hishest tail with zero depency will pop first
        PriorityQueue<Integer> readyHeap =
                new PriorityQueue<>((a, b) -> tail[b] - tail[a]); // descending tail

        //will store expected finist time and stage node
        //loswest expected finish time will pop first
        PriorityQueue<int[]> busyHeap =
                new PriorityQueue<>((a, b) -> a[0] - b[0]); // ascending finishTime

        // fresh copy of indegree to mutate during simulation
        int[] liveIndegree = indegree.clone();

        // seed ready queue with all stages that have no prerequisites
        for (int i = 0; i < n; i++) {
            if (liveIndegree[i] == 0) readyHeap.add(i);
        }
        // readyHeap initially = {0, 1} (tail 9 and 8 -- 0 will pop first)

        int freeWorkers = k;
        int currentTime = 0;
        int completed = 0;
        int answer = 0;

        while (completed < n) {

            // --- Assign as many ready stages as we have free workers for ---
            // Example @ t=0: freeWorkers=2, readyHeap={0,1}
            //   pop 0 (tail 9) -> assign, finish = 0+3=3, freeWorkers=1
            //   pop 1 (tail 8) -> assign, finish = 0+2=2, freeWorkers=0
            while (freeWorkers > 0 && !readyHeap.isEmpty()) {
                int stage = readyHeap.poll();
                int finishTime = currentTime + duration[stage];
                busyHeap.add(new int[]{finishTime, stage});
                freeWorkers--;
            }

            // --- No free worker or nothing ready: advance time to the ---
            // --- next stage completion.                               ---
            // Example: busyHeap = {(2,1), (3,0)}
            //   pop (2,1) -> currentTime=2, freeWorkers=1, completed=1
            //   stage 1's children = [2], indegree[2]: 2->1 (still not ready)
            //   readyHeap stays empty -> outer loop iterates again,
            //   nothing to assign (freeWorkers>0 but readyHeap empty)
            //   so we pop busyHeap again: (3,0) -> currentTime=3, freeWorkers=2
            //   stage 0's children = [2], indegree[2]: 1->0 -> stage 2 becomes ready
            int[] finished = busyHeap.poll();
            currentTime = finished[0];
            int finishedStage = finished[1];
            freeWorkers++;
            completed++;
            answer = Math.max(answer, currentTime);

            for (int child : children.get(finishedStage)) {
                liveIndegree[child]--;
                if (liveIndegree[child] == 0) {
                    readyHeap.add(child);
                }
            }
        }

        return answer;
    }

    public static void main(String[] args) {
        int n = 4;
        int[][] deps = {{0, 2}, {1, 2}, {2, 3}};
        int[] duration = {3, 2, 5, 1};
        int k = 2;

        int result = minTimeToComplete(n, deps, duration, k);
        System.out.println("Minimum time to complete: " + result); // expect 9
    }
}
