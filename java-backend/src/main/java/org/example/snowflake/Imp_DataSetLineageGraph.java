package org.example.snowflake;

import java.util.*;

public class Imp_DataSetLineageGraph {
    // All registered dataset IDs — used to validate nodes before adding edges
    private final Set<String> nodes;

    // Forward adjacency list: source → set of derived datasets
    // Used by: downstream(), critical_path()
    // Example: raw_events → {cleaned_events}
    private final Map<String, Set<String>> forward;

    // Reverse adjacency list: derived → set of source datasets
    // Used by: upstream(), common_ancestors()
    // Example: cleaned_events → {raw_events}
    private final Map<String, Set<String>> reverse;

    // -------------------------------------------------------------------------
    // Constructor — initialize all three data structures as empty
    // -------------------------------------------------------------------------
    public Imp_DataSetLineageGraph() {
        this.nodes = new HashSet<>();
        this.forward = new HashMap<>();
        this.reverse = new HashMap<>();
    }

    // =========================================================================
    // add_dataset
    // =========================================================================
    // What  : Registers a new dataset node in the graph.
    // How   : Adds the ID to the nodes set.
    //         Also pre-initializes empty adjacency sets in both forward and
    //         reverse maps so later edge insertions never hit a null key.
    // =========================================================================
    public void addDataset(String datasetId) {
        nodes.add(datasetId);
        forward.putIfAbsent(datasetId, new HashSet<>());
        reverse.putIfAbsent(datasetId, new HashSet<>());
    }

    // =========================================================================
    // add_derivation
    // =========================================================================
    // What  : Records that `derived` was produced from `source`.
    //         Adds a directed edge source → derived.
    // How   : Validates both nodes are registered first.
    //         Then adds `derived` into forward[source]  (source produced derived)
    //         And adds `source`  into reverse[derived]  (derived came from source)
    //         Both maps are updated so upstream/downstream traversals are O(1)
    //         per neighbor lookup instead of O(E) graph scan.
    // =========================================================================
    public void addDerivation(String source, String derived) {
        if (!nodes.contains(source) || !nodes.contains(derived)) {
            throw new IllegalArgumentException("Both datasets must be registered. Missing: " + (!nodes.contains(source) ? source : derived));
        }
        forward.get(source).add(derived);   // source produced derived
        reverse.get(derived).add(source);   // derived came from source
    }

    // =========================================================================
    // upstream
    // =========================================================================
    // What  : Returns all datasets that dataset_id is derived from,
    //         up to `depth` hops, with the minimum hop count to each.
    // How   : BFS on REVERSE edges (walk backwards through the lineage).
    //         BFS guarantees minimum hop count naturally — each BFS level
    //         is exactly one hop further from the start.
    //
    //         Queue holds (nodeId, hopCount) pairs.
    //         visited map tracks {node → minHops} — also acts as cycle guard.
    //         We stop expanding a node if its hop count has already reached depth.
    //         The start node itself is excluded from the result.
    //
    // Cycle safety: visited check before enqueue prevents infinite loops
    //               even if cycles exist in the lineage graph.
    // =========================================================================
    public Map<String, Integer> upstream(String datasetId, int depth) {

        // result map: ancestor → min hops from datasetId
        Map<String, Integer> visited = new HashMap<>();

        // BFS queue holds [nodeId, currentHopCount]
        Queue<String[]> queue = new LinkedList<>();

        // Seed the BFS with the start node at hop 0
        queue.offer(new String[]{datasetId, "0"});
        visited.put(datasetId, 0);

        while (!queue.isEmpty()) {
            String[] current = queue.poll();
            String nodeId = current[0];
            int hops = Integer.parseInt(current[1]);

            // Do not expand further if we've hit the depth limit
            if (hops >= depth) continue;

            // Walk reverse edges — these lead to parents (upstream sources)
            Set<String> parents = reverse.getOrDefault(nodeId, Collections.emptySet());
            for (String parent : parents) {

                // Only visit each node once — first visit is always the minimum hop
                // (BFS property: nodes are discovered in non-decreasing hop order)
                if (!visited.containsKey(parent)) {
                    visited.put(parent, hops + 1);
                    queue.offer(new String[]{parent, String.valueOf(hops + 1)});
                }
            }
        }

        // Remove the start node — we only return ancestors, not self
        visited.remove(datasetId);
        return visited;
    }

    // =========================================================================
    // downstream
    // =========================================================================
    // What  : Returns all datasets derived from dataset_id,
    //         up to `depth` hops, with the minimum hop count to each.
    // How   : Identical BFS structure as upstream(), but walks FORWARD edges
    //         instead of reverse edges.
    //         forward[node] gives us all datasets that depend on `node`.
    //
    //         This symmetry is intentional — both upstream and downstream are
    //         BFS, just on different adjacency maps.
    // =========================================================================
    public Map<String, Integer> downstream(String datasetId, int depth) {

        Map<String, Integer> visited = new HashMap<>();
        Queue<String[]> queue = new LinkedList<>();

        queue.offer(new String[]{datasetId, "0"});
        visited.put(datasetId, 0);

        while (!queue.isEmpty()) {
            String[] current = queue.poll();
            String nodeId = current[0];
            int hops = Integer.parseInt(current[1]);

            if (hops >= depth) continue;

            // Walk forward edges — these lead to children (downstream dependents)
            Set<String> children = forward.getOrDefault(nodeId, Collections.emptySet());
            for (String child : children) {
                if (!visited.containsKey(child)) {
                    visited.put(child, hops + 1);
                    queue.offer(new String[]{child, String.valueOf(hops + 1)});
                }
            }
        }

        visited.remove(datasetId);
        return visited;
    }

    // =========================================================================
    // common_ancestors
    // =========================================================================
    // What  : Returns all datasets that are ancestors of BOTH `a` and `b`.
    //         Result is sorted alphabetically.
    // How   : Step 1 — run upstream(a, MAX_VALUE) to get ALL ancestors of a
    //                   (no depth limit = full traversal)
    //         Step 2 — run upstream(b, MAX_VALUE) to get ALL ancestors of b
    //         Step 3 — intersect the two keysets
    //                   (retain only nodes that appear in both)
    //         Step 4 — sort alphabetically and return as List
    //
    //         We deliberately REUSE upstream() here instead of writing a third
    //         BFS — cleaner and less error-prone. The cost is two full traversals,
    //         but that's unavoidable since we need all ancestors of both nodes.
    // =========================================================================
    public List<String> commonAncestors(String a, String b) {

        // Full upstream traversal with no depth cap
        Set<String> ancestorsA = upstream(a, Integer.MAX_VALUE).keySet();
        Set<String> ancestorsB = upstream(b, Integer.MAX_VALUE).keySet();

        // Compute intersection — nodes that are ancestors of BOTH a and b
        Set<String> common = new HashSet<>(ancestorsA);
        common.retainAll(ancestorsB);   // retainAll = set intersection in-place

        // Sort alphabetically as required
        List<String> result = new ArrayList<>(common);
        Collections.sort(result);
        return result;
    }

    // =========================================================================
    // critical_path
    // =========================================================================
    // What  : Returns the shortest path (by hop count) from source to target
    //         following forward derivation edges.
    //         Returns empty list if no path exists.
    // How   : Standard BFS shortest-path with PARENT TRACKING for reconstruction.
    //
    //         BFS on forward edges from source:
    //           - Queue holds node IDs to visit
    //           - parent map: {child → parent} tracks how we reached each node
    //           - visited set prevents re-visiting (cycle safety + no revisits)
    //           - When we dequeue `target`, we STOP — BFS guarantees this is
    //             the shortest path (first time we reach target = fewest hops)
    //
    //         Path reconstruction:
    //           - Walk parent map backwards: target → ... → source
    //           - Collect into list, then reverse to get source → ... → target
    //
    // Why BFS and not DFS? DFS finds A path, not necessarily the SHORTEST path.
    //                       BFS processes nodes level by level (hop by hop),
    //                       so the first time it reaches target = minimum hops.
    // =========================================================================
    public List<String> criticalPath(String source, String target) {

        // Edge case: source and target are the same node
        if (source.equals(target)) {
            return Collections.singletonList(source);
        }

        // parent map: records how we arrived at each node during BFS
        // parent[child] = the node we came from to reach child
        // Used to reconstruct the full path once target is found
        Map<String, String> parent = new HashMap<>();

        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        // Seed BFS with source node
        queue.offer(source);
        visited.add(source);
        parent.put(source, null);   // source has no parent

        boolean found = false;

        while (!queue.isEmpty()) {
            String current = queue.poll();

            // Expand forward edges — datasets derived FROM current
            Set<String> children = forward.getOrDefault(current, Collections.emptySet());
            for (String child : children) {
                if (!visited.contains(child)) {
                    visited.add(child);
                    parent.put(child, current);   // record how we got here

                    if (child.equals(target)) {
                        // Found target — BFS guarantees this is the shortest path
                        // Stop expanding immediately
                        found = true;
                        break;
                    }
                    queue.offer(child);
                }
            }
            if (found) break;
        }

        // No path exists from source to target
        if (!found) return Collections.emptyList();

        // Reconstruct path by walking parent pointers backwards from target to source
        List<String> path = new ArrayList<>();
        String step = target;
        while (step != null) {
            path.add(step);
            step = parent.get(step);   // walk backwards: child → parent
        }

        // Path was built target → source, reverse to get source → target
        Collections.reverse(path);
        return path;
    }

    // =========================================================================
        // nearestCommonAncestorsBFS  (corrected)
    // =========================================================================


    /**
     * Finds the nearest common ancestors (NCA) of two datasets in the lineage graph.
     *
     * <p>For each common ancestor, computes total distance = hops from {@code a} +
     * hops from {@code b}. Returns all common ancestors sharing the minimum total
     * distance, sorted alphabetically.</p>
     *
     * <h3>Algorithm:</h3>
     * <ol>
     *   <li>Same node check — return immediately.</li>
     *   <li>Full upstream BFS for both {@code a} and {@code b} with hop distances.</li>
     *   <li>Include {@code a} and {@code b} themselves at hop 0 — handles the case
     *       where one is a direct ancestor of the other.</li>
     *   <li>Intersect both ancestor sets to find common ancestors.</li>
     *   <li>Pick the one(s) with minimum total distance (hopsFromA + hopsFromB).</li>
     * </ol>
     *
     * <h3>Example:</h3>
     * <pre>
     *   X → parentA → A
     *   X → B
     *
     *   upstream(A) = {parentA:1, X:2},  include A at 0 → {A:0, parentA:1, X:2}
     *   upstream(B) = {X:1},             include B at 0 → {B:0, X:1}
     *
     *   common    = {X}
     *   X total   = 2 + 1 = 3
     *   result    = [X]
     * </pre>
     *
     * <h3>Complexity:</h3>
     * <ul>
     *   <li><b>Time</b>  — O(V + E) for each upstream traversal = O(V + E) overall</li>
     *   <li><b>Space</b> — O(V) for ancestor maps and common set</li>
     * </ul>
     *
     * @param a the ID of the first dataset; must be registered in the graph
     * @param b the ID of the second dataset; must be registered in the graph
     * @return sorted list of nearest common ancestor dataset IDs;
     *         empty list if none exist
     *
     * @see #upstream(String, int)
     * @see #commonAncestors(String, String)
     */
    public List<String> nearestCommonAncestors(String a, String b) {

        // Same node — it is its own nearest common ancestor
        if (a.equals(b)) return Collections.singletonList(a);

        // Full upstream traversal for both nodes with hop distances
        Map<String, Integer> ancestorsOfA = upstream(a, Integer.MAX_VALUE);
        Map<String, Integer> ancestorsOfB = upstream(b, Integer.MAX_VALUE);

        // Include a and b themselves at hop 0
        // Handles: if a is ancestor of b → a appears in ancestorsOfB at some hop
        //          combined with a at hop 0 in ancestorsOfA → total = 0 + N = N
        //          which will be minimum since no node can be closer than 0 hops
        ancestorsOfA.put(a, 0);
        ancestorsOfB.put(b, 0);

        // Intersection — nodes reachable upstream from both a and b
        Set<String> commonKeys = new HashSet<>(ancestorsOfA.keySet());
        commonKeys.retainAll(ancestorsOfB.keySet());

        if (commonKeys.isEmpty()) return Collections.emptyList();

        // Single pass — maintain minDistance and result list together
        // When we find a strictly smaller distance, reset the list
        // When we find an equal distance, add to the existing list
        int minDistance = Integer.MAX_VALUE;
        List<String> result = new ArrayList<>();

        for (String node : commonKeys) {
            int total = ancestorsOfA.get(node) + ancestorsOfB.get(node);
            if (total < minDistance) {
                minDistance = total;
                result.clear();         // found strictly better — discard previous
                result.add(node);
            } else if (total == minDistance) {
                result.add(node);       // tied — add alongside existing
            }
        }

        Collections.sort(result);
        return result;

    }
    // =========================================================================
    // Main — mirrors the example from the problem statement
    // =========================================================================
    public static void main(String[] args) {
        Imp_DataSetLineageGraph lg = new Imp_DataSetLineageGraph();

        // Register all dataset nodes
        lg.addDataset("raw_events");
        lg.addDataset("cleaned_events");
        lg.addDataset("user_sessions");
        lg.addDataset("daily_report");
        lg.addDataset("weekly_report");

        // Add derivation edges (source → derived)
        lg.addDerivation("raw_events", "cleaned_events");
        lg.addDerivation("cleaned_events", "user_sessions");
        lg.addDerivation("user_sessions", "daily_report");
        lg.addDerivation("daily_report", "weekly_report");
        lg.addDerivation("cleaned_events", "daily_report");   // shortcut edge

        // upstream("daily_report", 2)
        // Expected: {user_sessions=1, cleaned_events=1, raw_events=2}
        System.out.println(lg.upstream("daily_report", 2));

        // downstream("cleaned_events", 2)
        // Expected: {user_sessions=1, daily_report=1, weekly_report=2}
        System.out.println(lg.downstream("cleaned_events", 2));

        // common_ancestors("daily_report", "weekly_report")
        // Expected: [cleaned_events, raw_events, user_sessions]
        System.out.println(lg.commonAncestors("daily_report", "weekly_report"));

        // critical_path("raw_events", "weekly_report")
        // Expected: [raw_events, cleaned_events, daily_report, weekly_report]
        System.out.println(lg.criticalPath("raw_events", "weekly_report"));
    }
}