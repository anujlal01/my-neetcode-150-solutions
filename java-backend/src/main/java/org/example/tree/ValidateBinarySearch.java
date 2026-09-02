package org.example.tree;

/*
Given the root of a binary tree, determine if it is a valid binary search tree (BST).

A valid BST is defined as follows:

The left subtree of a node contains only nodes with keys less than the node's key.
The right subtree of a node contains only nodes with keys greater than the node's key.
Both the left and right subtrees must also be binary search trees.

Each node must lie within a valid range:

Root: (-∞, +∞)
Left child: (min, root.val)
Right child: (root.val, max)
Visual Intuition
        5  (-∞, +∞)
       / \
      3   7
   (-∞,5) (5,∞)

Each node inherits constraints from all ancestors.

checking for left and right itself is not correct. see this example
        5
       / \
      1   6
         / \
        3   7
Why this is NOT a BST:
Node 3 is in the right subtree of 5
But 3 < 5 → violates BST rule
 */
public class ValidateBinarySearch {
    public boolean isValidBST(TreeNode root) {
        return validate(root, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private boolean validate(TreeNode node, long min, long max) {
        if (node == null) return true;

        if (node.val <= min || node.val >= max) {
            return false;
        }

        return validate(node.left, min, node.val) &&
                validate(node.right, node.val, max);
    }
}
