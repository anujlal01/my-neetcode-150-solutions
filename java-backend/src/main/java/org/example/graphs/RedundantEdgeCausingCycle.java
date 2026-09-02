package org.example.graphs;
/*
That's LeetCode 684: Redundant Connection.
Paraphrased description (not the exact wording, since I can't reproduce it verbatim):
You're given a graph that started as a tree with n nodes (labeled 1 to n) and n-1 edges.
One extra edge was added on top of that, connecting two nodes that were already connected some o
ther way — so now there are n edges total and exactly one cycle. The edges are given as an array of
pairs [u, v], in the order they were added.
Your task: find the edge that can be removed so the graph becomes a valid tree again (connected,
no cycles, n-1 edges). If more than one edge could be removed to achieve this, return the one that
occurs last in the input array.


 Every time you add an edge, it should connect two previously separate pieces.
 The moment an edge connects two people who are already connected some other way,
 you've found the extra edge that turned the tree into something with a cycle.



 */
import java.util.*;

/**
 * ============================================================================
 * REDUNDANT CONNECTION (LeetCode 684) — Union-Find (Disjoint Set Union)
 * ============================================================================
 *
 * PLAIN ENGLISH EXPLANATION:
 *
 * Imagine everyone starts out alone, as their own "leader."
 *
 * When two nodes connect (an edge), one of them becomes the leader of both.
 * If you ever want to know "who's your ultimate leader?", you follow the
 * pointer chain upward until you land on someone who is their OWN leader
 * (their parent is themselves). That person is the "root" of the group.
 *
 * We process edges ONE AT A TIME, in the order given. For each edge [a, b]:
 *   - Find a's ultimate leader (root).
 *   - Find b's ultimate leader (root).
 *   - If the roots are DIFFERENT -> a and b were in separate groups.
 *     Merge the groups (make one root point to the other). This edge is
 *     a normal, needed edge. Move on.
 *   - If the roots are the SAME -> a and b were ALREADY in the same group,
 *     connected through some other path. This new edge doesn't connect
 *     anything new — it just closes a loop. THIS is the redundant edge
 *     that created the cycle.
 *
 * Since a valid tree never has cycles, the moment an edge tries to connect
 * two nodes that are already connected, that edge is the extra one we need
 * to remove.
 *
 * We do NOT stop early when we find a redundant edge — we keep going
 * through the whole list. That way, if we ever see this happen more than
 * once, "answer" gets overwritten each time, and we naturally end up with
 * the LAST such edge in the array — matching the requirement to return
 * the one that appears last.
 * ============================================================================
 */
public class RedundantEdgeCausingCycle {

    /**
     * The Union-Find (Disjoint Set Union) data structure itself.
     * Think of it as a bunch of "family trees" — each node knows only its
     * immediate parent, and you climb upward to find the family's leader.
     */
    static class UnionFind {

        // parent[i] = the immediate parent of node i.
        // If parent[i] == i, then node i IS a leader (a root) of its group.
        int[] parent;

        // rank[i] = a rough estimate of how "tall" the tree rooted at i is.
        // Used only to decide which root should stay on top when merging,
        // so trees don't get needlessly deep (keeps "find" fast).
        int[] rank;

        UnionFind(int n) {
            // +1 because nodes are labeled 1..n (no node 0 used), so we
            // size the arrays to n+1 and just ignore index 0.
            parent = new int[n + 1];
            rank = new int[n + 1];

            // STARTING STATE: every node is its own leader.
            // This represents "n separate groups, one person each."
            for (int i = 0; i <= n; i++) {
                parent[i] = i;
                // rank[i] defaults to 0 automatically — no need to set it.
            }
        }

        /**
         * find(x): "Who is x's ultimate leader?"
         *
         * Walks up the parent pointers from x until it reaches a node
         * that is its own parent (a root). That root IS the answer.
         *
         * PATH COMPRESSION: while we're climbing, we rewrite each node's
         * parent to point DIRECTLY at the root we eventually find. This
         * means the next time we ask about any of these nodes, we won't
         * need to climb the whole chain again — huge speedup over many calls.
         */
        int find(int x) {
            if (parent[x] != x) {
                // Not a root yet — keep climbing, and while we're at it,
                // flatten the path by pointing x straight at the final root.
                parent[x] = find(parent[x]);
            }
            // Base case: parent[x] == x means x IS the root. Return it.
            return parent[x];
        }

        /**
         * union(x, y): "Merge the group containing x with the group
         * containing y."
         *
         * Returns false if x and y were ALREADY in the same group
         * (same root) — meaning this "merge" was actually pointless,
         * which is exactly the signal that this edge is redundant.
         *
         * Returns true if they were in different groups and we
         * successfully fused them into one.
         */
        boolean union(int x, int y) {
            int rootX = find(x); // x's ultimate leader
            int rootY = find(y); // y's ultimate leader

            // If both already answer to the same leader, they're already
            // connected through some other path. Nothing to merge.
            if (rootX == rootY) {
                return false; // signals: redundant edge found
            }

            // UNION BY RANK: attach the shorter/shallower tree underneath
            // the taller one's root, instead of always picking arbitrarily.
            // This keeps the overall structure flat, so future find() calls
            // stay fast.
            if (rank[rootX] < rank[rootY]) {
                parent[rootX] = rootY; // rootY becomes the new shared leader
            } else if (rank[rootX] > rank[rootY]) {
                parent[rootY] = rootX; // rootX becomes the new shared leader
            } else {
                // Equal rank — pick one arbitrarily (rootX here) and bump
                // its rank up by one, since its tree just got taller.
                parent[rootY] = rootX;
                rank[rootX]++;
            }

            return true; // successfully merged two previously separate groups
        }
    }

    /**
     * Finds the one redundant edge that, if removed, restores the graph
     * to a valid tree (n nodes, n-1 edges, no cycles).
     *
     * PLAIN ENGLISH: walk through every edge in order. Try to "merge" the
     * two endpoints' groups. The very first time a merge fails (because
     * both endpoints already share a leader), that edge is a candidate.
     * We don't stop there though — we keep scanning to the end, so that
     * if this ever happens again, we keep the LAST one we saw, matching
     * the "return the one that appears last" rule.
     *
     * @param n     number of nodes, labeled 1..n
     * @param edges list of edges in the order they were added
     * @return the redundant edge as a [u, v] pair
     */
    public int[] findRedundantEdge(int n, int[][] edges) {
        UnionFind uf = new UnionFind(n);
        int[] answer = null;

        for (int[] edge : edges) {
            int u = edge[0];
            int v = edge[1];

            // Try to merge u's group and v's group.
            // If union() returns false, u and v were already connected —
            // this edge is redundant (it only creates a cycle).
            if (!uf.union(u, v)) {
                answer = edge;
            }
        }

        return answer;
    }

    public static void main(String[] args) {
        RedundantEdgeCausingCycle solver = new RedundantEdgeCausingCycle();

        // Example graph:
        // Edges [1,2] and [1,3] connect 1-2-3 into one tree-shaped group.
        // Edge [2,3] then tries to connect 2 and 3 — but they're ALREADY
        // both connected to 1, so this is the redundant edge.
        // Edges [3,4] and [4,5] extend the tree normally, no redundancy.
        int[][] edges = {{1, 2}, {1, 3}, {2, 3}, {3, 4}, {4, 5}};

        int[] result = solver.findRedundantEdge(5, edges);
        System.out.println(Arrays.toString(result)); // expected: [2, 3]
    }
}