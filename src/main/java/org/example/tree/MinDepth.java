package org.example.tree;

import java.util.LinkedList;
import java.util.Queue;

/*
thsi is wrong
return 1 + Math.min(leftDepth, rightDepth);

Consider:

    1
     \
      2
leftDepth = 0
rightDepth = 1
1 + min(0,1) = 1 ❌ WRONG

 */
public class MinDepth {

    int minDepthRecursionDFS(TreeNode node) {
        if (node == null) return 0;

        int leftDepth  = minDepthRecursionDFS(node.left);
        int rightDepth = minDepthRecursionDFS(node.right);

        // one child missing — must go down the side that exists
        if (node.left == null)  return 1 + rightDepth;
        if (node.right == null) return 1 + leftDepth;

        // both children exist — now min is safe
        return 1 + Math.min(leftDepth, rightDepth);
    }

    public static int minDepthBFSUsingQueue(TreeNode root) {
        if (root == null) return 0;

        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        int depth = 1;

        while (!queue.isEmpty()) {
            int size = queue.size(); // nodes in current level

            for (int i = 0; i < size; i++) {
                TreeNode node = queue.poll();

                // ✅ first leaf found → return immediately
                if (node.left == null && node.right == null) {
                    return depth;
                }

                if (node.left != null) queue.offer(node.left);
                if (node.right != null) queue.offer(node.right);
            }

            depth++; // move to next level
        }
        return depth;
    }
}
