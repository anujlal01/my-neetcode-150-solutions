package org.example.snowflake;
/*
Minimum drops to make height ≤ N
Key insight: Dropping a node reduces the depth of every descendant leaf by 1.

Suppose:

        A
      /   \
     B     C
   /  \     \
  D    E     F

Dropping A helps: D, E , F simultaneously.
So drops act like "coupons" that affect an entire subtree.
Dropping a node reduces the depth of every descendant leaf by 1.


Reformulation
For every leaf:
effective_depth = original_depth - (number of dropped ancestors)
We need:  effective_depth <= N
or
drops_on_path >= depth(leaf) - N

Define
requirement(leaf)= max(0, depth(leaf)-N)
Every leaf needs at least that many dropped ancestors on its root-to-leaf path.
 */



import java.util.*;

/**
 * Find minimum number of node drops needed so that
 * resulting tree height <= targetHeight.
 *
 * Height is measured in NUMBER OF NODES.
 */
public class FlattenReduceHeightOfOrg {

    /**
     * Large number representing impossible state.
     */
    private static final int INF = 1_000_000;

    /**
     * Tree adjacency list.
     *
     * children.get(u) contains all direct reports of u.
     */
    private List<Integer>[] children;

    /**
     * Depth of each node.
     *
     * Depth measured in number of nodes from root.
     *
     * Example:
     * root depth = 1
     * child depth = 2
     */
    private int[] depth;

    /**
     * Memoization table.
     *
     * memo[node][r]
     *
     * r = number of ancestor drops already applied.
     */
    private int[][] memo;

    /**
     * Target maximum height.
     */
    private int targetHeight;

    /**
     * Maximum depth in original tree.
     *
     * Used to size DP table.
     */
    private int maxDepth;

    /**
     * Public API.
     *
     * @param n number of nodes
     * @param root root node id
     * @param edges parent->child edges
     * @param targetHeight desired maximum height
     *
     * @return minimum number of drops
     */
    public int minDrops(
            int n,
            int root,
            int[][] edges,
            int targetHeight) {

        this.targetHeight = targetHeight;

        //-----------------------------------------
        // Build adjacency list
        //-----------------------------------------
        children = new ArrayList[n + 1];

        for (int i = 0; i <= n; i++) {
            children[i] = new ArrayList<>();
        }

        for (int[] edge : edges) {
            int parent = edge[0];
            int child = edge[1];

            children[parent].add(child);
        }

        //-----------------------------------------
        // Compute depth of every node
        //-----------------------------------------
        depth = new int[n + 1];

        maxDepth = 0;

        computeDepth(root, 1);

        //-----------------------------------------
        // Memo table dimensions:
        //
        // node = 1..n
        // reductions r = 0..maxDepth
        //-----------------------------------------
        memo = new int[n + 1][maxDepth + 1];

        for (int i = 0; i <= n; i++) {
            Arrays.fill(memo[i], -1);
        }

        //-----------------------------------------
        // Root cannot be dropped.
        //
        // Therefore answer is:
        //
        // sum(dp(child,0))
        //-----------------------------------------
        int answer = 0;

        for (int child : children[root]) {
            answer += solve(child, 0);
        }

        return answer;
    }

    /**
     * DFS to compute node depths.
     */
    private void computeDepth(int node, int currentDepth) {

        depth[node] = currentDepth;

        maxDepth = Math.max(maxDepth, currentDepth);

        for (int child : children[node]) {
            computeDepth(child, currentDepth + 1);
        }
    }

    /**
     * DP function.
     *
     * solve(node, reductionsAlreadyApplied)
     *
     * Returns:
     *
     * minimum drops needed inside this subtree.
     */
    private int solve(int node, int reductionsApplied) {

        //-----------------------------------------
        // Memoization lookup
        //-----------------------------------------
        if (memo[node][reductionsApplied] != -1) {
            return memo[node][reductionsApplied];
        }

        //-----------------------------------------
        // LEAF NODE CASE
        //-----------------------------------------
        if (children[node].isEmpty()) {

            /*
             * Effective depth after all ancestor drops.
             */
            int effectiveDepth =
                    depth[node] - reductionsApplied;

            /*
             * If leaf already satisfies target height,
             * no additional drops needed.
             */
            if (effectiveDepth <= targetHeight) {
                return memo[node][reductionsApplied] = 0;
            }

            /*
             * Otherwise impossible.
             *
             * Leaf has no descendants to drop.
             */
            return memo[node][reductionsApplied] = INF;
        }

        //-----------------------------------------
        // OPTION 1:
        // Keep current node
        //-----------------------------------------
        int keepCost = 0;

        for (int child : children[node]) {
            keepCost += solve(child, reductionsApplied);
        }

        //-----------------------------------------
        // OPTION 2:
        // Drop current node
        //
        // Pay cost = 1
        //
        // Every descendant receives one additional
        // reduction.
        //-----------------------------------------
        int dropCost = 1;

        for (int child : children[node]) {
            dropCost += solve(
                    child,
                    reductionsApplied + 1
            );
        }

        //-----------------------------------------
        // Choose cheaper option
        //-----------------------------------------
        int result = Math.min(keepCost, dropCost);

        memo[node][reductionsApplied] = result;

        return result;
    }

    //------------------------------------------------
    // Demo
    //------------------------------------------------
    public static void main(String[] args) {

        FlattenReduceHeightOfOrg solver =
                new FlattenReduceHeightOfOrg();

        /*
         * Tree:
         *
         *                1
         *              /   \
         *             2     3
         *            / \
         *           4   5
         *          /     \
         *         6       7
         *        /         \
         *       8           9
         */
        int[][] edges = {
                {1, 2},
                {1, 3},
                {2, 4},
                {2, 5},
                {4, 6},
                {5, 7},
                {6, 8},
                {7, 9}
        };

        int answer =
                solver.minDrops(
                        9,
                        1,
                        edges,
                        3      // target height
                );

        System.out.println(
                "Minimum drops = " + answer
        );
    }
}
