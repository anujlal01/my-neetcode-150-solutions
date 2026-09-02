package org.example.snowflake;
/*
Part 1 — Flatten by dropping resigned employees
You're given an org chart as a tree (the CEO/root at the top, each node's children being their direct reports). You're also given a list of employees (nodes) who've resigned. When you drop a node:

That node is removed from the tree entirely.
Its children get reattached directly to its own parent — they "roll up" one level, skipping over the now-gone node. So the org chart stays connected, just one layer shallower wherever a drop happened.

After dropping all the listed nodes, you need to return the height of the resulting tree — defined here as the number of nodes along the longest path from the root down to any leaf (not edges — I'll show why below).
Walking through the given example
The original tree:
        1
      /   \
     2     3
          / \
         4   5
              \
               6
Drop node 3. Its children (4 and 5) roll up to its parent, which is 1. Result:
        1
     /  |  \
    2   4   5
             \
              6
That matches the box shown in the problem — 1 now has three children (2, 4, 5), and 6 still hangs off 5.


The longest root-to-leaf path is 1 → 5 → 6, which has 3 nodes. That's the expected output. (If "height" were counted in edges instead, this path would be 2, not 3 — so this problem is using "number of nodes on the path" as its height convention, worth keeping in mind so you don't off-by-one yourself later.)
So Part 1 is really just: simulate the removals (reconnect each dropped node's children to its parent), then find the longest root-to-leaf node count in what's left.

Part 2 — Find the minimum set of drops to hit a height target

This flips the problem around. Now you're given a target maximum height N, and you need to
find the smallest possible set of nodes to drop so that, after all those drops are applied
(using the exact same roll-up mechanic from Part 1), the resulting tree's height is ≤ N.
"Minimal" is defined precisely: a solution set is minimal if no other valid solution has
fewer nodes in it — i.e., you want the answer with the smallest number of drops, not just
some set with no redundant member.
The interesting wrinkle here: dropping one node near the root can shrink every path that
passes through it by one level all at once — so a single well-chosen drop can simultaneously
fix multiple over-long branches that share a common ancestor, rather than needing to drop a
node separately on each branch. That sharing is what makes "minimum number of drops" a genuinely
interesting optimization rather than just "trim every branch independently."
The image cuts off right after the minimality definition — there's likely a constraints section
and function signature below it (tree size limits, value of N, etc.), similar to the last
few problems.
 */
import java.util.*;

public class FlattenOrg {

    /**
     * PART 1: After dropping a given set of nodes from the org chart (each
     * dropped node's children roll up to attach directly to ITS parent),
     * return the height of the resulting tree -- defined as the number of
     * NODES along the longest root-to-leaf path (not edges), matching the
     * problem's worked example (height 3 for the path 1 -> 5 -> 6).
     *
     * APPROACH: a single DFS from the root, tracking an "effective depth"
     * at each node instead of physically rebuilding the tree:
     *   - If a node is NOT dropped: effective depth = parent's effective
     *     depth + 1 (it's one more real step on the path), and we update
     *     the running maximum with this value.
     *   - If a node IS dropped: effective depth = parent's effective depth,
     *     UNCHANGED. It contributes nothing to path length, and its
     *     children simply inherit that same depth -- exactly what
     *     "children roll up to grandparent" means.
     *
     * This "pass-through" rule automatically handles CHAINS of consecutive
     * dropped nodes (a dropped node whose own parent is also dropped) with
     * zero extra bookkeeping -- any number of consecutive pass-throughs
     * just keeps the depth the same, which is exactly correct, with no
     * need to explicitly walk up looking for "the nearest surviving
     * ancestor" the way a rebuild-the-tree-first approach would require.
     *
     * The answer is the maximum effective depth reached by any SURVIVING
     * (non-dropped) node -- that node is guaranteed to be a leaf in the
     * final tree, since any surviving descendant would have an even
     * larger effective depth, contradicting it being the max.
     *
     * @param adjencyMap adjacency list: children.get(v) = v's direct reports
     *                  in the ORIGINAL (pre-drop) org chart
     * @param root      the top of the org chart
     * @param droppedSet   set of nodes that have resigned and must be removed
     * @return height (node count on the longest surviving root-to-leaf
     *         path) of the tree after all drops are applied; 0 if every
     *         node was dropped
     */
    public static int getHeightAfterDrops( Map<Integer, List<Integer>> adjencyMap, int root, Set<Integer> droppedSet) {
        int[] maxDepth = {0}; // boxed in an array so the recursive helper can mutate it
        dfs(root, 0, adjencyMap, droppedSet, maxDepth);
        return maxDepth[0];
    }

    /**
     * @param node        current node being visited
     * @param parentDepth the EFFECTIVE depth of node's parent (0 for the
     *                    root, treating it as having an imaginary "level 0"
     *                    parent above it)
     */
    private static void dfs(int node, int parentDepth, Map<Integer, List<Integer>> adjencyMap,
                            Set<Integer> dropped, int[] maxDepth) {
        int thisDepth;
        if (dropped.contains(node)) {
            // Vanishes from the tree -- pass the parent's depth straight
            // through to this node's own children, unchanged.
            thisDepth = parentDepth;
        } else {
            // Survives -- one more real step down the path.
            thisDepth = parentDepth + 1;
            if (thisDepth > maxDepth[0]) {
                maxDepth[0] = thisDepth;
            }
        }

        for (int child : adjencyMap.getOrDefault(node, Collections.emptyList())) {
            dfs(child, thisDepth, adjencyMap, dropped, maxDepth);
        }
    }

    public static void main(String[] args) {
        // Example tree: 1->2,3 ; 3->4,5 ; 5->6
        Map<Integer, List<Integer>> tree = new HashMap<>();
        tree.put(1, List.of(2, 3));
        tree.put(3, List.of(4, 5));
        tree.put(5, List.of(6));

        runTest(tree, 1, Set.of(), 4);                  // no drops: 1->3->5->6, height 4
        runTest(tree, 1, Set.of(3), 3);                  // given example: drop {3} -> height 3
        runTest(tree, 1, Set.of(1), 3);                  // drop the root -> children become new roots, height 3
        runTest(tree, 1, Set.of(3, 5), 2);                // chain of consecutive drops -> height 2
        runTest(tree, 1, Set.of(1, 2, 3, 4, 5, 6), 0);   // drop everything -> height 0
    }

    private static void runTest(Map<Integer, List<Integer>> tree, int root, Set<Integer> dropped, int expected) {
        int actual = getHeightAfterDrops(tree, root, dropped);
        String status = (actual == expected) ? "PASS" : "FAIL";
        System.out.println("dropped=" + dropped + " -> height=" + actual + " [expected=" + expected + ", " + status + "]");
    }
}
