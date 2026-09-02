package org.example.servicenow;
/*
You're given an N-ary tree (each node can have any number of children —
think a company org chart) and a set of target nodes (could be 2, could be many).
You need to find the Lowest Common Ancestor — the deepest node in the tree that is an
ancestor of every target node (a node counts as its own ancestor).
explain algo before writing a code in java with verbose comments in line. explain logis with example
 */

import java.util.*;

public class CommonAncestornTree {

    /*Algorithm

    The key idea is:

    Each subtree reports back how many target nodes it contains.

    For every node:

    Check whether the current node itself is a target.
    Recursively process every child.
    Add up the number of targets found in all child subtrees.
    If the total equals the number of targets we're looking for, then this node contains all targets.
    The first/deepest node found this way is the LCA.

    Corner case
    Target node is an ancestor of another target

Suppose:

       A
      /
     B
    / \
   C   D

Targets:

B, C

Since a node counts as its own ancestor:

LCA(B, C) = B

Our algorithm handles this by counting the current node if it is a target.


One subtle point

The crucial condition is:

if (count == targets.size() && lca == null)

Why lca == null?

Consider:

              A
            /   \
           B     C
         / | \
        E  F  G
          / \
         K   L

Targets:

E, K, L

DFS reaches B after processing E, K, and L:

B → count = 3

So:

lca = B

Later DFS returns to A.

A also has:

count = 3

So technically A also contains all targets.

But:

lca != null

therefore we do not overwrite B with A.

That is what gives us the lowest/deepest common ancestor.

The mental model

You can remember the algorithm as:

                  Node
                   |
        +----------+----------+
        |          |          |
      child      child      child
        |          |          |
    #targets    #targets   #targets
        \          |          /
         +---------+---------+
                   |
             total targets
                   |
          Is total == K ?
              /       \
            No         Yes
            |           |
         return       candidate
          count       for LCA

So the entire algorithm boils down to:

Each node asks its children: "How many of my target nodes are below you?" Add those counts, include myself if I'm a target, and when the total reaches K, the deepest such node is the LCA.


     */


    /*
     * Represents one node in an N-ary tree.
     *
     * Each node can have any number of children.
     */
    class Node {

        int value;

        // List of children because this is an N-ary tree.
        List<Node> children = new ArrayList<>();

        Node(int value) {
            this.value = value;
        }
    }


    /*
     * Stores the LCA that we find.
     *
     * We use a class-level variable because the recursive
     * DFS needs to communicate the answer back to the
     * top-level method.
     */
    private Node lca = null;


    /*
     * Finds the Lowest Common Ancestor of all target nodes.
     *
     * @param root    root of the N-ary tree
     * @param targets set containing all target nodes
     *
     * @return LCA if all targets exist in the tree,
     *         otherwise null
     */
    public Node findLCA(Node root, Set<Node> targets) {

        /*
         * No tree or no targets.
         *
         * There is no meaningful LCA in this case.
         */
        if (root == null || targets == null || targets.isEmpty()) {
            return null;
        }

        /*
         * Run DFS.
         *
         * The returned value is the number of target nodes
         * found in the subtree rooted at 'root'.
         */
        int foundCount = dfs(root, targets);

        /*
         * It is possible that some target nodes do not
         * actually exist in the tree.
         *
         * In that case, no valid LCA exists.
         */
        if (foundCount != targets.size()) {
            return null;
        }

        return lca;
    }


    /*
     * DFS returns:
     *
     *     Number of target nodes found in the subtree
     *     rooted at 'node'.
     *
     * Example:
     *
     *             B
     *           /   \
     *          E     F
     *               / \
     *              K   L
     *
     * If targets = {E, K, L},
     *
     * dfs(E) = 1
     * dfs(K) = 1
     * dfs(L) = 1
     * dfs(F) = 2
     * dfs(B) = 3
     */
    private int dfs(Node node, Set<Node> targets) {

        /*
         * Start with 1 if the current node itself
         * is one of the targets.
         *
         * This is important because a node counts
         * as its own ancestor.
         */
        int count = targets.contains(node) ? 1 : 0;


        /*
         * Process every child recursively.
         *
         * Each child tells us how many target nodes
         * exist inside that child's subtree.
         */
        for (Node child : node.children) {

            /*
             * Add the number of targets found below
             * this child to our running total.
             */
            count += dfs(child, targets);
        }


        /*
         * If this subtree contains ALL target nodes,
         * then 'node' is an ancestor of every target.
         *
         * Because we are doing post-order DFS, children
         * have already been processed before this node.
         *
         * Therefore, the first node for which count ==
         * targets.size() is the DEEPEST such node.
         */
        if (count == targets.size() && lca == null) {

            /*
             * This is our Lowest Common Ancestor.
             */
            lca = node;
        }


        /*
         * Tell the parent how many target nodes exist
         * in this entire subtree.
         */
        return count;
    }
}

