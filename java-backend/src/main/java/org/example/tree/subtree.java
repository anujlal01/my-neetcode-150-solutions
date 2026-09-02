package org.example.tree;
/*
LeetCode 572: Subtree of Another Tree.
Given the roots of two binary trees root and subRoot, return true if there is a subtree of root
with the same structure and node values of subRoot and false otherwise.

A subtree of a binary tree tree is a tree that consists of a node in tree and all of this node's
descendants. The tree tree could also be considered as a subtree of itself.

Example 1:

Input: root = [3,4,5,1,2], subRoot = [4,1,2]
Output: true

root = [3,4,5,1,2]
subRoot = [4,1,2]
Root tree
        3
       / \
      4   5
     / \
    1   2
SubRoot
      4
     / \
    1   2

👉 The subtree starting at node 4 matches exactly → true

Example 2:

        3
       / \
      4   5
     / \
    1   2
         /
        0

SubRoot:

      4
     / \
    1   2

👉 Looks close, but:

In root: node 2 has a child 0
In subRoot: node 2 has no child

❌ Structure mismatch → false


 */
public class subtree {
    public boolean isSubtree(TreeNode root, TreeNode subRoot) {
        if (root == null) return false;

        // check if trees match at this node
        if (isSameTree(root, subRoot)) {
            return true;
        }

        // otherwise check subtrees
        return isSubtree(root.left, subRoot) ||
                isSubtree(root.right, subRoot);
    }

    private boolean isSameTree(TreeNode a, TreeNode b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        if (a.val != b.val) return false;

        return isSameTree(a.left, b.left) &&
                isSameTree(a.right, b.right);
    }
}
