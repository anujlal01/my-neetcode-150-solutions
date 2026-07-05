package org.example.snowflake;
/*
LeetCode 95 is Unique Binary Search Trees II.
Problem statement: Given an integer n, return all the structurally
unique BST's (binary search trees) which has exactly n nodes with unique values from 1 to n.
You need to return the actual tree structures (as TreeNode objects), not just the count
(that's problem #96, which uses Catalan numbers).
Core idea: For a BST with values 1 to n, you can pick any value i to be the root. Then:

All values 1 to i-1 must form the left subtree (since BST property requires left < root)
All values i+1 to n must form the right subtree

This is a classic divide and conquer / recursion problem. For each possible root value i, recursively generate all possible left subtrees (from values start to i-1) and all possible right subtrees (from values i+1 to end), then combine every left option with every right option as children of a new root node i.
Approach:

The problem in plain words:
Given a number n, you need to find every possible "shape" of a binary search tree that can be built using the numbers 1 to n (each number used exactly once). You return all these trees.
Example: n = 3
You have the values 1, 2, 3. A BST requires: for any node, everything in its left subtree is smaller, and everything in its right subtree is larger.
If n = 3, there are exactly 5 unique BSTs you can form:
Tree 1:        Tree 2:        Tree 3:        Tree 4:        Tree 5:

  1               1               2               3                3
   \               \             /   \           /                /
    2               3           1     3         2                1
     \             /                            /                  \
      3           2                            1                    2


Write a helper function buildTrees(start, end) that returns a list of all possible subtrees
using values from start to end.
Base case: if start > end, return a list containing just null (an empty tree is one valid "subtree").
For each value i from start to end:

This naturally suggests: "all possible trees using values start to end" = for each
value i in that range, treat i as root:
a. get "all possible left subtrees from start to i-1",
b. get "all possible right subtrees from i+1 to end",
and pair up every left option with every right option.

Get all possible left subtrees: buildTrees(start, i-1)
Get all possible right subtrees: buildTrees(i+1, end)
For every combination of left and right subtree, create a new TreeNode(i), attach the left and right children, and add it to the result list.


Call buildTrees(1, n) and return the result.
 */
import java.util.ArrayList;
import java.util.List;

public class Imp95_TreePermutations {

    // Definition for a binary tree node
    static class TreeNode {
        int val;
        TreeNode left;
        TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    public List<TreeNode> generateTrees(int n) {
        if (n == 0) {
            return new ArrayList<>();
        }
        return buildTrees(1, n);
    }

    private List<TreeNode> buildTrees(int start, int end) {
        List<TreeNode> result = new ArrayList<>();

        // Base case: empty range -> represents an empty subtree
        if (start > end) {
            result.add(null);
            return result;
        }

        // Try every value as the root of this subtree
        for (int i = start; i <= end; i++) {
            List<TreeNode> leftSubtrees = buildTrees(start, i - 1);
            List<TreeNode> rightSubtrees = buildTrees(i + 1, end);

            // Combine every left option with every right option
            for (TreeNode left : leftSubtrees) {
                for (TreeNode right : rightSubtrees) {
                    TreeNode root = new TreeNode(i);
                    root.left = left;
                    root.right = right;
                    result.add(root);
                }
            }
        }

        return result;
    }

    // Helper: print tree in a simple "preorder with nulls" format
    private static String preorderString(TreeNode node) {
        if (node == null) {
            return "null";
        }
        return node.val + "(" + preorderString(node.left) + "," + preorderString(node.right) + ")";
    }

    public static void main(String[] args) {
        Imp95_TreePermutations sol = new Imp95_TreePermutations();

        // Test case 1: n = 3 -> expect 5 unique trees
        int n1 = 10;
        List<TreeNode> trees1 = sol.generateTrees(n1);
        System.out.println("n = " + n1 + " -> " + trees1.size() + " unique BSTs");
        for (TreeNode t : trees1) {
            System.out.println("  " + preorderString(t));
        }

        // Test case 2: n = 1 -> expect 1 tree (single node)
        int n2 = 1;
        List<TreeNode> trees2 = sol.generateTrees(n2);
        System.out.println("\nn = " + n2 + " -> " + trees2.size() + " unique BSTs");
        for (TreeNode t : trees2) {
            System.out.println("  " + preorderString(t));
        }

        // Test case 3: n = 0 -> expect 0 trees
        int n3 = 0;
        List<TreeNode> trees3 = sol.generateTrees(n3);
        System.out.println("\nn = " + n3 + " -> " + trees3.size() + " unique BSTs");
    }
}
