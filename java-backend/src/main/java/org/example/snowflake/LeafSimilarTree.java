package org.example.snowflake;

/*
leet code 872
You are given the roots of two binary trees root1 and root2. Two binary trees are considered
leaf-similar if their leaf value sequences are the same.
A leaf node is a node with no children (both left and right are null).
The leaf value sequence is the list of all leaf node values read from left to right.
A few important details:

You collect leaves from left to right — meaning you do a left-to-right traversal and collect
only the leaf nodes.
The trees can have different structures — as long as their leaf sequences match, they are leaf-similar.
A single node tree (just the root with no children) has a leaf sequence of just that one value.

Example:
Tree 1:          Tree 2:
      3                 3
     / \               / \
    5   1             5   1
   / \ / \           / \ / \
  6  2 9  8         6  7 4  2
    / \                     / \
   3   4                   9   8
Tree 1 leaf sequence (left to right): [6, 3, 4, 9, 8]
Tree 2 leaf sequence (left to right): [6, 7, 4, 9, 8]
These are different → false

Simpler example:
Tree 1:    Tree 2:
  1          1
 / \        / \
2   3      3   2
Tree 1 leaves left to right: [2, 3]
Tree 2 leaves left to right: [3, 2]
Different order → false

The approach is straightforward — do a DFS on each tree,
collect leaf values into a list in left-to-right order, then compare the two lists.
 */

import java.util.ArrayList;
import java.util.List;

public class LeafSimilarTree {


    static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    public boolean leafSimilar(TreeNode root1, TreeNode root2) {
        List<Integer> leaves1 = new ArrayList<>();
        List<Integer> leaves2 = new ArrayList<>();

        // Collect leaves from both trees left to right
        collectLeaves(root1, leaves1);
        collectLeaves(root2, leaves2);

        // Compare both leaf sequences
        return leaves1.equals(leaves2);
    }

    // DFS: go left first, then right
    // Only add to list when node is a leaf (no children)
    private void collectLeaves(TreeNode node, List<Integer> leaves) {
        if (node == null) return;

        // This node is a leaf → add its value
        if (node.left == null && node.right == null) {
            leaves.add(node.val);
            return;
        }

        // Not a leaf → recurse left first, then right
        collectLeaves(node.left, leaves);
        collectLeaves(node.right, leaves);
    }

    public static void main(String[] args) {
        LeafSimilarTree sol = new LeafSimilarTree();

        // Test 1: different leaf sequences → expect false
        //
        // Tree 1:              Tree 2:
        //       3                    3
        //      / \                  / \
        //     5   1                5   1
        //    / \ / \              / \ / \
        //   6  2 9  8            6  7 4  2
        //     / \                        / \
        //    3   4                      9   8
        //
        // Tree1 leaves: [6, 3, 4, 9, 8]
        // Tree2 leaves: [6, 7, 4, 9, 8]
        TreeNode root1 = new TreeNode(3);
        root1.left = new TreeNode(5);
        root1.right = new TreeNode(1);
        root1.left.left = new TreeNode(6);
        root1.left.right = new TreeNode(2);
        root1.right.left = new TreeNode(9);
        root1.right.right = new TreeNode(8);
        root1.left.right.left = new TreeNode(3);
        root1.left.right.right = new TreeNode(4);

        TreeNode root2 = new TreeNode(3);
        root2.left = new TreeNode(5);
        root2.right = new TreeNode(1);
        root2.left.left = new TreeNode(6);
        root2.left.right = new TreeNode(7);
        root2.right.left = new TreeNode(4);
        root2.right.right = new TreeNode(2);
        root2.right.right.left = new TreeNode(9);
        root2.right.right.right = new TreeNode(8);

        System.out.println("Test 1: " + sol.leafSimilar(root1, root2)); // false

        // Test 2: same leaf sequences → expect true
        //
        // Tree 1:    Tree 2:
        //     1          1
        //    / \        / \
        //   2   3      2   3
        //
        // Both leaves: [2, 3]
        TreeNode root3 = new TreeNode(1);
        root3.left = new TreeNode(2);
        root3.right = new TreeNode(3);

        TreeNode root4 = new TreeNode(1);
        root4.left = new TreeNode(2);
        root4.right = new TreeNode(3);

        System.out.println("Test 2: " + sol.leafSimilar(root3, root4)); // true

        // Test 3: different structure but same leaves → expect true
        //
        // Tree 1:      Tree 2:
        //     1            1
        //    /            / \
        //   2            2   3
        //    \          /
        //     3        4
        //    /
        //   4
        //
        // Both leaves: [4]  wait — Tree1 leaves: [4], Tree2 leaves: [4, 3]
        // Actually Tree1: 1→2→3→4 (leaf=4), Tree2: leaf 4 and leaf 3
        // Let me use a cleaner example where structures differ but leaves match
        //
        // Tree 1:        Tree 2:
        //     1              1
        //    / \            /
        //   2   3          5
        //                 / \
        //                2   3
        //
        // Both leaves: [2, 3]
        TreeNode root5 = new TreeNode(1);
        root5.left = new TreeNode(2);
        root5.right = new TreeNode(3);

        TreeNode root6 = new TreeNode(1);
        root6.left = new TreeNode(5);
        root6.left.left = new TreeNode(2);
        root6.left.right = new TreeNode(3);

        System.out.println("Test 3: " + sol.leafSimilar(root5, root6)); // true

        // Test 4: single node trees with same value → expect true
        TreeNode root7 = new TreeNode(1);
        TreeNode root8 = new TreeNode(1);
        System.out.println("Test 4: " + sol.leafSimilar(root7, root8)); // true

        // Test 5: single node trees with different values → expect false
        TreeNode root9 = new TreeNode(1);
        TreeNode root10 = new TreeNode(2);
        System.out.println("Test 5: " + sol.leafSimilar(root9, root10)); // false

        // Test 6: one tree has more leaves than the other → expect false
        //
        // Tree 1:      Tree 2:
        //     1            1
        //    / \          / \
        //   2   3        2   4
        //
        // Tree1 leaves: [2, 3]
        // Tree2 leaves: [2, 4]
        TreeNode root11 = new TreeNode(1);
        root11.left = new TreeNode(2);
        root11.right = new TreeNode(3);

        TreeNode root12 = new TreeNode(1);
        root12.left = new TreeNode(2);
        root12.right = new TreeNode(4);

        System.out.println("Test 6: " + sol.leafSimilar(root11, root12)); // false
    }
}
