package org.example.snowflake;
import java.util.*;

/**
 * Query Dependency DAG Executor
 *
 * A DAG (Directed Acyclic Graph) based query executor where:
 *   Nodes     = queries
 *   Edges     = dependencies between queries
 *   Direction = dependency -> dependent
 *               (A -> B means B depends on A, so A must run before B)
 *
 * Parts:
 *   Part 1: Topological execution order   (Kahn's BFS)
 *   Part 2: Parallel wave scheduling      (Kahn's BFS + wave tracking)
 *   Part 3: Partial re-execution          (BFS downstream + topological sort on subset)
 *   Part 4: Retry + progress tracking     (critical path bottom-up + priority queue)
 */
public class QueryDAGExecutor {

    // =========================================================================
    // PART 1: Topological Execution Order
    //
    // PROBLEM:
    //   Given queries and dependencies, return a valid execution order
    //   so every query runs only after all its dependencies complete.
    //   Return ["CYCLE_DETECTED"] if a circular dependency exists.
    //
    // ALGORITHM: Kahn's BFS Topological Sort
    //
    // CORE IDEA:
    //   Every query has an "inDegree" — how many queries it is waiting for.
    //   A query is ready to run when its inDegree reaches 0.
    //   When a query completes, decrement inDegree of all its dependents.
    //   If a dependent's inDegree reaches 0, it is now ready.
    //
    // DATA STRUCTURES:
    //
    //   adjacencyList: Map<String, List<String>>
    //     Key   = query name
    //     Value = list of queries that depend on this query (downstream)
    //     Example: A -> [B, C] means B and C both depend on A
    //     When A finishes, we notify B and C to decrement their inDegree
    //
    //   inDegree: Map<String, Integer>
    //     Key   = query name
    //     Value = number of unfinished dependencies this query is waiting for
    //     Example: D -> 2 means D is waiting for 2 queries to finish
    //     When this reaches 0, the query can run
    //
    // EXAMPLE WALKTHROUGH:
    //   queries      = [A, B, C, D]
    //   dependencies = [(B,A), (C,A), (D,B), (D,C)]
    //   meaning: B depends on A, C depends on A, D depends on B and C
    //
    //   After building graph:
    //    running A will remove dependency on A for B and C
    //     adjacencyList: A->[B,C], B->[D], C->[D], D->[]
    //     inDegree:      A=0,      B=1,    C=1,    D=2
    //
    //   BFS:
    //     Queue=[A]          result=[]
    //     Poll A -> result=[A], B inDegree 1->0 add to queue,
    //                           C inDegree 1->0 add to queue
    //     Queue=[B,C]        result=[A]
    //     Poll B -> result=[A,B], D inDegree 2->1 (not 0, don't add)
    //     Queue=[C]          result=[A,B]
    //     Poll C -> result=[A,B,C], D inDegree 1->0 add to queue
    //     Queue=[D]          result=[A,B,C]
    //     Poll D -> result=[A,B,C,D], no downstream
    //     Queue=[]           done
    //
    //   result.size()==queries.size() -> no cycle
    //   Return: [A, B, C, D]
    //
    // CYCLE DETECTION:
    //   Cyclic queries keep waiting for each other, inDegree never reaches 0
    //   They never enter the queue, never appear in result
    //   If result.size() < queries.size() -> cycle exists
    //
    // TIME:  O(V + E)   SPACE: O(V + E)
    // =========================================================================
    public static List<String> executionOrder(
            List<String> queries,
            List<String[]> dependencies) {

        // Initialize adjacencyList and inDegree for every query
        // We must do this for ALL queries upfront because some may have
        // zero dependencies and never appear in the dependencies list
        Map<String, List<String>> adjacencyList = new HashMap<>();
        Map<String, Integer>      inDegree      = new HashMap<>();

        for (String query : queries) {
            adjacencyList.put(query, new ArrayList<>());
            inDegree.put(query, 0);
        }

        // Build graph from dependency pairs
        // Each pair [query, dependsOn] means: query waits for dependsOn
        // So dependsOn -> query is a downstream edge
        // And query's inDegree increments by 1
        // [(B,A), (C,A), (D,B), (D,C)]  =>  B can run after A finish
        //     adjacencyList: A->[B,C], B->[D], C->[D], D->[]
        //     inDegree:      A=0,      B=1,    C=1,    D=2
        for (String[] dep : dependencies) {
            String query     = dep[0];  // this query is waiting...
            String dependsOn = dep[1];  // ...for this one to finish

            adjacencyList.get(dependsOn).add(query); // downstream edge
            inDegree.put(query, inDegree.get(query) + 1); // one more wait
        }

        // Seed queue with queries that have inDegree 0 (no dependencies)
        // These can start immediately — nothing to wait for
        Queue<String> queue = new LinkedList<>();
        for (String query : queries) {
            if (inDegree.get(query) == 0) {
                queue.offer(query);
            }
        }

        // BFS: process ready queries, unlock their dependents
        List<String> result = new ArrayList<>();

        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current); // this query is now in execution order

            // current has completed — notify all its downstream queries
            // Decrement their inDegree — one less dependency to wait for
            // If inDegree reaches 0 — all dependencies done — add to queue
            for (String dependent : adjacencyList.get(current)) {
                int newDegree = inDegree.get(dependent) - 1;
                inDegree.put(dependent, newDegree);
                if (newDegree == 0) {
                    queue.offer(dependent);
                }
            }
        }

        // If result is missing queries, they were stuck in a cycle
        // and never reached inDegree 0
        if (result.size() < queries.size()) {
            return Collections.singletonList("CYCLE_DETECTED");
        }

        return result;
    }

    // =========================================================================
    // PART 2: Parallel Wave Scheduling
    //
    // PROBLEM:
    //   Group queries into waves so all queries within the same wave
    //   can run in parallel (none depend on each other).
    //   A query belongs to wave K if the longest dependency chain
    //   leading to it has exactly K hops.
    //
    // ALGORITHM: Kahn's BFS + wave number tracking
    //
    // KEY RULE:
    //   wave[query] = max(wave[all its dependencies]) + 1
    //   Queries with no dependencies start at wave 0
    //
    //   Why max()?
    //     A query must wait for ALL its dependencies.
    //     If one dependency is wave 1 and another is wave 2,
    //     the query must wait until wave 2 finishes -> it is wave 3.
    //     max(1, 2) + 1 = 3. Correct.
    //
    // EXAMPLE WALKTHROUGH:
    //   queries      = [A, B, C, D]
    //   dependencies = [(B,A), (C,A), (D,B), (D,C)]
    //
    //   Initialize all waves to 0: A=0, B=0, C=0, D=0
    //   Queue=[A]  (only A has inDegree 0)
    //
    //   Process A (wave=0):
    //     B: newWave = max(B's current 0, A's wave 0+1) = 1  -> B=1
    //     C: newWave = max(C's current 0, A's wave 0+1) = 1  -> C=1
    //     B inDegree 1->0 -> add to queue
    //     C inDegree 1->0 -> add to queue
    //     Queue=[B,C]
    //
    //   Process B (wave=1):
    //     D: newWave = max(D's current 0, B's wave 1+1) = 2  -> D=2
    //     D inDegree 2->1 (still waiting for C) -> don't add
    //     Queue=[C]
    //
    //   Process C (wave=1):
    //     D: newWave = max(D's current 2, C's wave 1+1) = max(2,2) = 2 -> D stays 2
    //     D inDegree 1->0 -> add to queue
    //     Queue=[D]
    //
    //   Process D (wave=2):
    //     No downstream. Queue=[]. Done.
    //
    //   Final waves: A=0, B=1, C=1, D=2
    //   Result: Wave0=[A], Wave1=[B,C], Wave2=[D]
    //   B and C run in parallel in wave 1 since neither depends on the other
    //
    // TIME:  O(V + E)   SPACE: O(V + E)
    // =========================================================================
    public static List<List<String>> parallelWaves(
            List<String> queries,
            List<String[]> dependencies) {

        // Build adjacencyList and inDegree — same as Part 1
        Map<String, List<String>> adjacencyList = new HashMap<>();
        Map<String, Integer>      inDegree      = new HashMap<>();

        for (String query : queries) {
            adjacencyList.put(query, new ArrayList<>());
            inDegree.put(query, 0);
        }
        for (String[] dep : dependencies) {
            String query     = dep[0];
            String dependsOn = dep[1];
            adjacencyList.get(dependsOn).add(query);
            inDegree.put(query, inDegree.get(query) + 1);
        }

        // Initialize all wave numbers to 0
        // Queries with no dependencies will stay at 0 (they are wave 0)
        // All others get updated as their dependencies are processed
        Map<String, Integer> waveNumber = new HashMap<>();
        for (String query : queries) {
            waveNumber.put(query, 0);
        }

        // Seed queue with inDegree 0 queries — these are wave 0
        Queue<String> queue = new LinkedList<>();
        for (String query : queries) {
            if (inDegree.get(query) == 0) {
                queue.offer(query);
            }
        }

        int maxWave = 0; // track highest wave to size result list

        while (!queue.isEmpty()) {
            String current     = queue.poll();
            int    currentWave = waveNumber.get(current);

            maxWave = Math.max(maxWave, currentWave);

            for (String dependent : adjacencyList.get(current)) {

                // dependent must be in a wave AFTER all its dependencies
                // Use max because dependent may have multiple dependencies
                // in different waves — must wait for the latest one
                int newWave = Math.max(
                        waveNumber.get(dependent), // already set by other deps
                        currentWave + 1            // one wave after this dep
                );
                waveNumber.put(dependent, newWave);

                // Standard inDegree decrement — same as Part 1
                int newDegree = inDegree.get(dependent) - 1;
                inDegree.put(dependent, newDegree);

                // Wave number is finalized when inDegree reaches 0
                // because all dependencies have been processed
                if (newDegree == 0) {
                    queue.offer(dependent);
                }
            }
        }

        // Build one bucket per wave, place each query in its bucket
        List<List<String>> waves = new ArrayList<>();
        for (int i = 0; i <= maxWave; i++) {
            waves.add(new ArrayList<>());
        }
        for (String query : queries) {
            waves.get(waveNumber.get(query)).add(query);
        }

        return waves;
    }

    // =========================================================================
    // PART 3: Partial Re-execution
    //
    // PROBLEM:
    //   Some queries are marked DIRTY (their input data changed).
    //   Re-run only the dirty queries and everything that transitively
    //   depends on them (downstream). Return in valid execution order.
    //
    // KEY INSIGHT:
    //   Dirty propagates DOWNSTREAM only — never upstream.
    //   If B is dirty:
    //     D depends on B -> D must re-run  (downstream, affected)
    //     A is B's dependency -> A need NOT re-run (upstream, not affected)
    //
    // ALGORITHM: Two phases
    //
    //   PHASE 1: BFS downstream from dirty queries
    //     Follow adjacencyList edges (downstream direction)
    //     Every reachable query must re-run
    //     Collect into visited set
    //
    //   PHASE 2: Topological sort on visited subset only
    //     Run Kahn's BFS but ONLY on queries in visited set
    //     KEY: Only count dependency edges where BOTH ends are in visited set
    //     WHY: If B depends on A but A is not in rerun set,
    //          A already ran successfully — B doesn't need to wait for it.
    //          If we counted A->B edge, B's inDegree would never reach 0
    //          because A won't signal completion (it's not being re-run).
    //
    // EXAMPLE WALKTHROUGH:
    //   queries=[A,B,C,D], dependencies=[(B,A),(C,A),(D,B),(D,C)], dirty=[B]
    //
    //   Phase 1: BFS from B
    //     visited={B}, queue=[B]
    //     Process B: downstream=[D] -> add D -> visited={B,D}, queue=[D]
    //     Process D: downstream=[]  -> nothing -> queue=[]
    //     rerun set = {B, D}
    //
    //   Phase 2: Topological sort on {B, D}
    //     Check each dependency edge:
    //       (B,A): A not in visited -> SKIP (don't count this edge)
    //       (C,A): C not in visited -> SKIP
    //       (D,B): both in visited  -> COUNT -> D inDegree++
    //       (D,C): C not in visited -> SKIP
    //
    //     inDegree within subset: B=0, D=1
    //
    //     BFS on subset:
    //       Queue=[B]  (B has inDegree 0 within subset)
    //       Poll B -> result=[B], D inDegree 1->0 -> add D
    //       Queue=[D]
    //       Poll D -> result=[B,D], no downstream in subset
    //       Done
    //
    //     Return: [B, D]
    //     B runs first (its dependency A already ran and doesn't need re-run)
    //     D runs after B
    //
    // TIME:  O(V + E)   SPACE: O(V + E)
    // =========================================================================
    public static List<String> rerunSet(
            List<String> queries,
            List<String[]> dependencies,
            List<String> dirtyQueries) {

        // Build downstream adjacency list
        Map<String, List<String>> adjacencyList = new HashMap<>();
        for (String query : queries) {
            adjacencyList.put(query, new ArrayList<>());
        }
        for (String[] dep : dependencies) {
            String query     = dep[0];
            String dependsOn = dep[1];
            adjacencyList.get(dependsOn).add(query); // downstream direction
        }

        // Phase 1: BFS from dirty queries to find full rerun set
        // Seed queue with all dirty queries simultaneously
        // Any query reachable from any dirty query must re-run
        Queue<String> queue   = new LinkedList<>();
        Set<String>   visited = new HashSet<>();

        for (String dirty : dirtyQueries) {
            if (!visited.contains(dirty)) {
                visited.add(dirty);  // dirty query itself must re-run
                queue.offer(dirty);
            }
        }

        // Follow downstream edges — collect everything reachable
        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String dependent : adjacencyList.get(current)) {
                if (!visited.contains(dependent)) {
                    visited.add(dependent);
                    queue.offer(dependent);
                }
            }
        }
        // visited = complete rerun set

        // Phase 2: Topological sort on rerun subset only
        // Build inDegree counting ONLY edges within the subset
        List<String>         rerunQueries = new ArrayList<>(visited);
        Map<String, Integer> inDegree     = new HashMap<>();

        for (String query : rerunQueries) {
            inDegree.put(query, 0);
        }

        for (String[] dep : dependencies) {
            String query     = dep[0];
            String dependsOn = dep[1];
            // Only count this edge if BOTH endpoints are in rerun set
            // If dependsOn is NOT in rerun set, it already ran successfully
            // query doesn't need to wait for it within this re-run
            if (visited.contains(query) && visited.contains(dependsOn)) {
                inDegree.put(query, inDegree.get(query) + 1);
            }
        }

        // Standard Kahn's BFS on the subset
        Queue<String> topoQueue = new LinkedList<>();
        for (String query : rerunQueries) {
            if (inDegree.get(query) == 0) {
                topoQueue.offer(query);
            }
        }

        List<String> result = new ArrayList<>();
        while (!topoQueue.isEmpty()) {
            String current = topoQueue.poll();
            result.add(current);

            for (String dependent : adjacencyList.get(current)) {
                // Only process downstream queries that are IN the subset
                if (visited.contains(dependent)) {
                    int newDegree = inDegree.get(dependent) - 1;
                    inDegree.put(dependent, newDegree);
                    if (newDegree == 0) {
                        topoQueue.offer(dependent);
                    }
                }
            }
        }

        return result;
    }

    // =========================================================================
    // PART 4: Retry Logic + Progress Tracking with Critical Path ETA
    //
    // KEY CONCEPTS:
    //
    // 1. QUERY STATES:
    //    PENDING     -> waiting for one or more dependencies
    //    READY       -> all dependencies done, waiting to be picked up
    //    RUNNING     -> currently executing
    //    COMPLETED   -> finished successfully
    //    FAILED      -> failed, being retried with backoff
    //    PERM_FAILED -> exhausted all retries
    //    SKIPPED     -> upstream permanently failed, cannot run
    //
    // 2. EXPONENTIAL BACKOFF:
    //    Each retry waits longer than the previous:
    //    retry 1 -> wait baseDelay * 2^0 = 1x
    //    retry 2 -> wait baseDelay * 2^1 = 2x
    //    retry 3 -> wait baseDelay * 2^2 = 4x
    //    After MAX_RETRIES -> PERM_FAILED
    //
    // 3. CRITICAL PATH (bottom-up tree traversal):
    //
    //    CORE IDEA (as you correctly pointed out):
    //    The critical path is just a bottom-up traversal of the DAG.
    //    Start from leaf nodes (no downstream queries).
    //    Walk upward towards root nodes.
    //    At each node: criticalPath = own duration + max(criticalPath of children)
    //
    //    HOW:
    //    Step 1: Get topological order from Part 1  -> [A, B, C, D, E]
    //    Step 2: Reverse it                         -> [E, D, C, B, A]
    //            Now leaves come first, roots come last
    //            When we process a node, all its children are already done
    //    Step 3: Walk reversed order bottom up:
    //            criticalPath[node] = duration[node]
    //                               + max(criticalPath[children of node])
    //
    //    EXAMPLE WALKTHROUGH:
    //    Graph: A(5s)->B(3s)->D(4s), A(5s)->C(2s)->D(4s), E(10s) independent
    //
    //    Topological order: [E, A, B, C, D]  (one valid order)
    //    Reversed:          [D, C, B, A, E]  (leaves first)
    //
    //    Process D (no children in adjacencyList):
    //      criticalPath[D] = 4 + max() = 4 + 0 = 4
    //
    //    Process C (children: [D]):
    //      criticalPath[C] = 2 + max(criticalPath[D]) = 2 + 4 = 6
    //
    //    Process B (children: [D]):
    //      criticalPath[B] = 3 + max(criticalPath[D]) = 3 + 4 = 7
    //
    //    Process A (children: [B, C]):
    //      criticalPath[A] = 5 + max(criticalPath[B], criticalPath[C])
    //                      = 5 + max(7, 6)
    //                      = 5 + 7 = 12
    //
    //    Process E (no children):
    //      criticalPath[E] = 10 + 0 = 10
    //
    //    Final: A=12, E=10, B=7, C=6, D=4
    //
    //    Simple. Clean. Just two data structures:
    //      adjacencyList -> to find children of each node
    //      criticalPath  -> to store results
    //
    // 4. PRIORITY QUEUE:
    //    Ordered by criticalPath DESCENDING
    //    Higher criticalPath = longer remaining chain = run first
    //    A(12) runs before E(10) before B(7) before C(6) before D(4)
    //
    // 5. ETA:
    //    ETA = max(criticalPath of all remaining queries)
    //    The longest remaining chain = minimum time to finish
    //    No matter how many workers, cannot finish faster than this
    //    Gets more accurate as actual durations replace estimates
    //
    // 6. PROGRESS:
    //    % = completedCount / effectiveTotal * 100
    //    effectiveTotal excludes SKIPPED and PERM_FAILED (will never complete)
    // =========================================================================

    enum QueryStatus {
        PENDING, READY, RUNNING, COMPLETED, FAILED, PERM_FAILED, SKIPPED
    }

    static class QueryConfig {
        String name;
        int    estimatedDuration; // seconds, from historical data or user estimate
        int    failTimes;         // simulation: fail this many times then succeed

        QueryConfig(String name, int estimatedDuration, int failTimes) {
            this.name              = name;
            this.estimatedDuration = estimatedDuration;
            this.failTimes         = failTimes;
        }
    }

    static class QueryState {
        String      name;
        QueryStatus status;
        long        startTime;
        long        endTime;
        int         retryCount;
        int         failTimes;

        QueryState(String name, int failTimes) {
            this.name       = name;
            this.status     = QueryStatus.PENDING;
            this.retryCount = 0;
            this.failTimes  = failTimes;
        }
    }

    // -------------------------------------------------------------------------
    // Calculate critical path using simple bottom-up tree traversal
    //
    // Step 1: Get topological order (reuse Part 1 logic)
    // Step 2: Reverse it so leaves come first, roots come last
    // Step 3: Walk bottom-up:
    //         criticalPath[node] = duration[node]
    //                            + max(criticalPath[children])
    //
    // Only needs TWO data structures:
    //   adjacencyList -> children of each node (already built)
    //   criticalPath  -> result map we are computing

    /*
         queries      = [A, B, C, D]
    //   dependencies = [(B,A), (C,A), (D,B), (D,C)]
    //   meaning: B depends on A, C depends on A, D depends on B and C
    //
    //   After building graph:
    //     adjacencyList: A->[B,C], B->[D], C->[D], D->[]
    //     inDegree:      A=0,      B=1,    C=1,    D=2
    //
     */

    // -------------------------------------------------------------------------
    private static Map<String, Double> calculateCriticalPaths(
            List<QueryConfig> configs,
            List<String[]> dependencies) {

        // Extract query names for topological sort
        List<String> queryNames = new ArrayList<>();
        for (QueryConfig config : configs) {
            queryNames.add(config.name);
        }

        // Build estimated duration lookup
        // query name to duration map
        Map<String, Integer> duration = new HashMap<>();
        for (QueryConfig config : configs) {
            duration.put(config.name, config.estimatedDuration);
        }

        // Build adjacencyList: node -> its downstream children
        // Same structure as Part 1
        //A->[B,C], B->[D], C->[D], D->[]
        Map<String, List<String>> adjacencyList = new HashMap<>();
        for (QueryConfig config : configs) {
            adjacencyList.put(config.name, new ArrayList<>());
        }
        for (String[] dep : dependencies) {
            String query     = dep[0];
            String dependsOn = dep[1];
            adjacencyList.get(dependsOn).add(query); // dependsOn -> query
        }

        // Step 1: Get topological order using Part 1 logic
        // This gives us nodes ordered from roots to leaves
        // Example: [A, B, C, D] or [A, C, B, D] — roots first, leaves last
        List<String> topoOrder = executionOrder(queryNames, dependencies);

        // Step 2: Reverse topological order so leaves come first
        // Example: [D, C, B, A] or [D, B, C, A] — leaves first, roots last
        // Now when we process a node, all its downstream children
        // have already been processed and their criticalPath is known
        Collections.reverse(topoOrder);

        // Step 3: Walk bottom-up and compute criticalPath for each node
        Map<String, Double> criticalPath = new HashMap<>();

        /**adjacencyList created earlier
         * A -> [B, C]
         * B -> [D]
         * C -> [D]
         * D -> []
         * E -> []
         *
         * for each topoOrder   ie reverse order
         * get adhency
         *
         * children of D = adjacencyList[D] = []
         * maxChildPath  = 0   (no children)
         *
         * criticalPath[D] = duration[D] + maxChildPath
         *                 = 4 + 0
         *                 = 4
         *
         * Process C:
         * children of C = adjacencyList[C] = [D]
         * maxChildPath  = criticalPath[D] = 4
         *
         * criticalPath[C] = duration[C] + maxChildPath
         *                 = 2 + 4
         *                 = 6
         * ......
         *
         * Process A:
         * children of A = adjacencyList[A] = [B, C]
         * maxChildPath  = max(criticalPath[B], criticalPath[C])
         *               = max(7, 6)
         *               = 7
         *
         * criticalPath[A] = duration[A] + maxChildPath
         *                 = 5 + 7
         *                 = 12
         */
        for (String node : topoOrder) {
            // Find the maximum criticalPath among all children of this node
            // Children = queries that depend on this node (downstream)
            double maxChildPath = 0;
            for (String child : adjacencyList.get(node)) {
                // child's criticalPath is already computed (it came before
                // node in reversed order, i.e. it's a leaf relative to node)
                maxChildPath = Math.max(maxChildPath,
                        criticalPath.getOrDefault(child, 0.0));
            }

            // criticalPath[node] = own duration + longest chain below it
            // For leaf nodes: maxChildPath = 0, so criticalPath = own duration
            // For root nodes: criticalPath = own duration + longest downstream chain
            criticalPath.put(node, duration.get(node) + maxChildPath);
        }

        return criticalPath;
    }

    // -------------------------------------------------------------------------
    // Simulate execution with retry logic and progress tracking
    // -------------------------------------------------------------------------
    public static void simulateExecution(
            List<QueryConfig> configs,
            List<String[]> dependencies) throws InterruptedException {

        final int MAX_RETRIES   = 3;
        final int BASE_DELAY_MS = 300;

        int totalQueries = configs.size();

        // Build all runtime data structures
        Map<String, QueryConfig>  configMap     = new HashMap<>();
        Map<String, QueryState>   stateMap      = new LinkedHashMap<>();
        Map<String, List<String>> adjacencyList = new HashMap<>();
        Map<String, Integer>      inDegree      = new HashMap<>();

        for (QueryConfig config : configs) {
            configMap.put(config.name, config);
            stateMap.put(config.name,
                    new QueryState(config.name, config.failTimes));
            adjacencyList.put(config.name, new ArrayList<>());
            inDegree.put(config.name, 0);
        }

        for (String[] dep : dependencies) {
            String query     = dep[0];
            String dependsOn = dep[1];
            adjacencyList.get(dependsOn).add(query);
            inDegree.put(query, inDegree.get(query) + 1);
        }

        // Calculate critical paths using bottom-up traversal
        Map<String, Double> criticalPath =
                calculateCriticalPaths(configs, dependencies);

        //this is just printing
        System.out.println("Critical Paths (higher = higher priority):");
        criticalPath.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(e -> System.out.printf("  %-5s -> %.1fs%n",
                        e.getKey(), e.getValue()));

        // Priority queue: higher criticalPath = dequeued first
        // Ensures we always work on the longest remaining chain first
        // Minimizes total wall clock time
        PriorityQueue<String> readyQueue = new PriorityQueue<>(
                (a, b) -> Double.compare(
                        criticalPath.getOrDefault(b, 0.0), // descending order
                        criticalPath.getOrDefault(a, 0.0)
                )
        );

        // Seed with queries that have no dependencies — ready immediately
        for (QueryConfig config : configs) {
            if (inDegree.get(config.name) == 0) {
                stateMap.get(config.name).status = QueryStatus.READY;
                readyQueue.offer(config.name);
            }
        }

        int  completedCount = 0;
        long executionStart = System.currentTimeMillis();

        System.out.println("\n--- Execution Start ---\n");

        while (!readyQueue.isEmpty()) {

            // Pick highest priority query — longest critical path remaining
            String     current = readyQueue.poll();
            QueryState state   = stateMap.get(current);

            state.status    = QueryStatus.RUNNING;
            state.startTime = System.currentTimeMillis();

            System.out.printf("[RUNNING]     %-5s "
                            + "(criticalPath=%.1fs, attempt=%d)%n",
                    current,
                    criticalPath.getOrDefault(current, 0.0),
                    state.retryCount + 1);

            // Simulate execution — sleep proportional to estimated duration
            Thread.sleep(configMap.get(current).estimatedDuration * 200);

            boolean failed = state.failTimes > 0;

            if (failed) {
                state.failTimes--;
                state.retryCount++;

                if (state.retryCount >= MAX_RETRIES) {
                    // Exhausted retries — permanently failed
                    state.status  = QueryStatus.PERM_FAILED;
                    state.endTime = System.currentTimeMillis();

                    System.out.printf("[PERM_FAILED] %-5s after %d retries%n",
                            current, state.retryCount);

                    // Propagate failure — mark all downstream as SKIPPED
                    propagateSkipped(current, adjacencyList,
                            stateMap, readyQueue);

                } else {
                    // Retry with exponential backoff
                    // wait = baseDelay * 2^(retryCount-1)
                    // retry1=1x, retry2=2x, retry3=4x
                    int waitMs = BASE_DELAY_MS
                            * (int) Math.pow(2, state.retryCount - 1);

                    System.out.printf("[RETRY]       %-5s "
                                    + "attempt %d failed, waiting %dms%n",
                            current, state.retryCount, waitMs);

                    state.status = QueryStatus.FAILED;
                    Thread.sleep(waitMs);

                    // Put back with same critical path priority
                    state.status = QueryStatus.READY;
                    readyQueue.offer(current);
                    continue;
                }

            } else {
                // Query completed successfully
                state.status  = QueryStatus.COMPLETED;
                state.endTime = System.currentTimeMillis();
                completedCount++;

                double actualDuration =
                        (state.endTime - state.startTime) / 1000.0;

                System.out.printf("[COMPLETED]   %-5s in %.2fs%n",
                        current, actualDuration);

                // Refine criticalPath with actual duration
                // This makes ETA more accurate going forward
                // faster than expected -> ETA pulls in
                // slower than expected -> ETA pushes out
                double maxChildPath = 0;
                for (String child : adjacencyList.get(current)) {
                    maxChildPath = Math.max(maxChildPath,
                            criticalPath.getOrDefault(child, 0.0));
                }
                criticalPath.put(current, actualDuration + maxChildPath);

                // Unlock downstream queries
                // Decrement inDegree — if reaches 0, add to ready queue
                for (String dependent : adjacencyList.get(current)) {
                    QueryState depState = stateMap.get(dependent);
                    if (depState.status == QueryStatus.PENDING) {
                        int newDegree = inDegree.get(dependent) - 1;
                        inDegree.put(dependent, newDegree);
                        if (newDegree == 0) {
                            depState.status = QueryStatus.READY;
                            readyQueue.offer(dependent);
                        }
                    }
                }
            }

            // Print progress after every completion or permanent failure
            printProgress(stateMap, totalQueries, completedCount,
                    executionStart, criticalPath);
        }

        printFinalSummary(stateMap, executionStart);
    }

    // -------------------------------------------------------------------------
    // Propagate PERM_FAILED downstream using BFS
    // All transitively dependent queries cannot run — mark as SKIPPED
    // -------------------------------------------------------------------------
    private static void propagateSkipped(
            String failedQuery,
            Map<String, List<String>> adjacencyList,
            Map<String, QueryState>   stateMap,
            PriorityQueue<String>     readyQueue) {

        Queue<String> queue = new LinkedList<>();
        queue.offer(failedQuery);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String dependent : adjacencyList.get(current)) {
                QueryState depState = stateMap.get(dependent);
                if (depState.status == QueryStatus.PENDING
                        || depState.status == QueryStatus.READY) {
                    depState.status = QueryStatus.SKIPPED;
                    readyQueue.remove(dependent);
                    System.out.printf("[SKIPPED]     %-5s "
                                    + "(upstream %s failed permanently)%n",
                            dependent, failedQuery);
                    queue.offer(dependent); // propagate further downstream
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Print % complete and ETA
    //
    // % complete = completedCount / effectiveTotal * 100
    //   effectiveTotal = total - SKIPPED - PERM_FAILED
    //   (those will never complete, exclude from denominator)
    //
    // ETA = max(criticalPath of all remaining queries)
    //   Longest remaining chain = minimum time left
    //   Updated each time a query completes with its actual duration
    // -------------------------------------------------------------------------
    private static void printProgress(
            Map<String, QueryState> stateMap,
            int totalQueries,
            int completedCount,
            long executionStart,
            Map<String, Double> criticalPath) {

        long skippedCount = stateMap.values().stream()
                .filter(s -> s.status == QueryStatus.SKIPPED
                        || s.status == QueryStatus.PERM_FAILED)
                .count();

        int    effectiveTotal = (int)(totalQueries - skippedCount);
        double pctComplete    = effectiveTotal == 0 ? 100.0
                : (completedCount * 100.0 / effectiveTotal);

        // ETA = max criticalPath among all queries still to execute
        double maxRemainingPath = 0;
        for (QueryState state : stateMap.values()) {
            if (state.status == QueryStatus.RUNNING
                    || state.status == QueryStatus.READY
                    || state.status == QueryStatus.PENDING
                    || state.status == QueryStatus.FAILED) {
                maxRemainingPath = Math.max(maxRemainingPath,
                        criticalPath.getOrDefault(state.name, 0.0));
            }
        }

        double elapsedS =
                (System.currentTimeMillis() - executionStart) / 1000.0;

        System.out.printf(">>> Progress: %.1f%% | Elapsed: %.1fs "
                        + "| ETA remaining: %.1fs%n%n",
                pctComplete, elapsedS, maxRemainingPath);
    }

    // -------------------------------------------------------------------------
    // Print final summary table
    // -------------------------------------------------------------------------
    private static void printFinalSummary(
            Map<String, QueryState> stateMap,
            long executionStart) {

        double totalS =
                (System.currentTimeMillis() - executionStart) / 1000.0;

        System.out.println("=== Final Summary ===");
        System.out.printf("Total wall-clock time: %.2fs%n%n", totalS);
        System.out.printf("%-10s %-15s %-12s %-10s%n",
                "Query", "Status", "Duration(s)", "Retries");
        System.out.println("-".repeat(50));

        for (QueryState state : stateMap.values()) {
            double duration = (state.endTime > 0)
                    ? (state.endTime - state.startTime) / 1000.0 : 0;
            System.out.printf("%-10s %-15s %-12.2f %-10d%n",
                    state.name, state.status, duration, state.retryCount);
        }
    }

    // =========================================================================
    // MAIN: Test all parts
    // =========================================================================
    public static void main(String[] args) throws InterruptedException {

        // Common setup:
        // Graph: A -> B -> D
        //        A -> C -> D
        //        E (independent)
        List<String>   queries      = Arrays.asList("A", "B", "C", "D");
        List<String[]> dependencies = Arrays.asList(
                new String[]{"B", "A"},
                new String[]{"C", "A"},
                new String[]{"D", "B"},
                new String[]{"D", "C"}
        );

        // Part 1
        System.out.println("=== Part 1: Execution Order ===");
        System.out.println("Normal: " + executionOrder(queries, dependencies));
        System.out.println("Cycle:  " + executionOrder(
                Arrays.asList("A", "B"),
                Arrays.asList(new String[]{"A","B"}, new String[]{"B","A"})
        ));

        // Part 2
        System.out.println("\n=== Part 2: Parallel Waves ===");
        List<List<String>> waves = parallelWaves(queries, dependencies);
        for (int i = 0; i < waves.size(); i++) {
            System.out.println("Wave " + i + ": " + waves.get(i));
        }

        // Part 3
        System.out.println("\n=== Part 3: Partial Re-execution ===");
        System.out.println("Dirty=[B]: " +
                rerunSet(queries, dependencies, Arrays.asList("B")));
        System.out.println("Dirty=[A]: " +
                rerunSet(queries, dependencies, Arrays.asList("A")));

        // Part 4
        System.out.println("\n=== Part 4: Retry + Progress Tracking ===");

        List<QueryConfig> configs = Arrays.asList(
                new QueryConfig("A", 5,  0),  // 5s, no failures
                new QueryConfig("B", 3,  2),  // 3s, fails 2 times then succeeds
                new QueryConfig("C", 2,  0),  // 2s, no failures
                new QueryConfig("D", 4,  0),  // 4s, no failures
                new QueryConfig("E", 10, 0)   // 10s independent, high priority
        );

        List<String[]> deps4 = Arrays.asList(
                new String[]{"B", "A"},
                new String[]{"C", "A"},
                new String[]{"D", "B"},
                new String[]{"D", "C"}
                // E has no dependencies
        );

        simulateExecution(configs, deps4);
    }
}
