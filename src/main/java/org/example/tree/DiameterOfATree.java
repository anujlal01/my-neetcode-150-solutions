package org.example.tree;

/*
Given the root of a binary tree, return the length of the diameter of the tree.

The diameter of a binary tree is the length of the longest path between any two nodes in a tree. This path may or may not pass through the root.

The length of a path between two nodes is represented by the number of edges between them.

Example 1:

Input: root = [1,2,3,4,5]
Output: 3
Explanation: 3 is the length of the path [4,2,1,3] or [5,2,1,3].
Input: [1,2,3,4,5]

Tree
        1
       / \
      2   3
     / \
    4   5
🔍 What is the diameter here?=
We want:
Longest path between ANY two nodes (not necessarily through root)
Measured in edges, not nodes.
Candidate paths:
4 → 2 → 1 → 3 → edges = 3
5 → 2 → 1 → 3 → edges = 3
4 → 2 → 5 → edges = 2
👉 Answer = 3

Example 2:
Input: root = [1,2]
Output: 1

 */
public class DiameterOfATree {

    /*
    Algorithm
    The longest path passing through that node =
    height(left subtree) + height(right subtree)

    Height = number of edges down to leaf
    Diameter = number of edges in longest path

    Tree
        1
       / \
      2   3
     / \
    4   5

    Left Height: 1-2-4 or 1-2-5.= 2  (Height = number of edges down to leaf)
    Right Height 1-3=1
    Diameter = Left Height + Right Height  = 2+1=3 >number of edges in longest path = 4-2-1-3 or 5-2-1-3



     */
    private int diameter = 0; // global variable

    public int diameterOfBinaryTree(TreeNode root) {
        height(root);
        return diameter;
    }

    private int height(TreeNode node) {
        if (node == null) return 0;

        int left = height(node.left);
        int right = height(node.right);

        // update diameter at this node
        diameter = Math.max(diameter, left + right);

        // return height to parent
        return 1 + Math.max(left, right);
    }
}


