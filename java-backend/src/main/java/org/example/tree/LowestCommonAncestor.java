package org.example.tree;
/*
Given a binary search tree (BST), find the lowest common ancestor (LCA) of two given nodes in the BST.

According to the definition of LCA on Wikipedia:
 “The lowest common ancestor is defined between two nodes p and q as the lowest node in T that has both p and q as
 descendants (where we allow a node to be a descendant of itself).”

Example 1:
Input: root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 8

            6
        2          8
     0     4     7    9
          3   5

Output: 6
Explanation: The LCA of nodes 2 and 8 is 6.

Example 2:
Input: root = [6,2,8,0,4,7,9,null,null,3,5], p = 2, q = 4
Output: 2
Explanation: The LCA of nodes 2 and 4 is 2, since a node can be a descendant of itself according to the LCA definition.

Example 3: Input: root = [2,1], p = 2, q = 1 Output: 2


 */
public class LowestCommonAncestor {

    /*
    For any node root:

All values in root.left are < root.val
All values in root.right are > root.val
Key Insight (Core Logic)

At any node root, compare both p and q with root.val:

Case 1: Both nodes are on the left
p.val < root.val AND q.val < root.val

→ LCA must be in the left subtree

Case 2: Both nodes are on the right
p.val > root.val AND q.val > root.val

→ LCA must be in the right subtree

Case 3: Split happens (important case)
p.val <= root.val <= q.val   OR   q.val <= root.val <= p.val

→ You found the LCA = root

Time: O(h)
where h = height of tree
Balanced BST → O(log n)
Skewed BST → O(n)
Space:
Iterative → O(1)
Recursive → O(h) (call stack)

     */

    //iteration
    public TreeNode lowestCommonAncestor(TreeNode root, TreeNode p, TreeNode q) {
        while (root != null) {
            if (p.val < root.val && q.val < root.val) {
                root = root.left;   // go left
            } else if (p.val > root.val && q.val > root.val) {
                root = root.right;  // go right
            } else {
                return root;        // split point = LCA
            }
        }
        return null; // should not happen if inputs are valid
    }

    //recursion
    public TreeNode lowestCommonAncestorRecursion(TreeNode root, TreeNode p, TreeNode q) {
        if (root == null) return null;

        if (p.val < root.val && q.val < root.val) {
            return lowestCommonAncestorRecursion(root.left, p, q);
        }

        if (p.val > root.val && q.val > root.val) {
            return lowestCommonAncestorRecursion(root.right, p, q);
        }

        return root; // split point
    }

}
