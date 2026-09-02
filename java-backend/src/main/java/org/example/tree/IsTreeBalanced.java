package org.example.tree;

import static java.lang.Math.abs;

//for each node we need to check whether height difference is greater than 1. if yes tree is not balanced
/*
Key idea (same pattern as diameter)

While computing height:

also check if subtree is balanced
🧩 Trick (important)

Return:

height if subtree is balanced
-1 if subtree is NOT balanced

👉 -1 acts as a signal to stop early
 */
public class IsTreeBalanced {
    boolean isBalanced(TreeNode root) {
        if (checkTree(root) == -1)
            return false;
        else
            return true;

    }

    public int checkTree(TreeNode node) {
        if (node == null) return 0;

        int left = checkTree(node.left);
        if (left == -1) {
            return -1; //left not balanced
        }

        int right = checkTree(node.right);

        if (right == -1) {
            return -1; //right not balanced
        }

        if (Math.abs(left - right) > 1) {
            return -1; // current node not balanced
        }

        return 1 + Math.max(left, right);  //return height

    }
}
