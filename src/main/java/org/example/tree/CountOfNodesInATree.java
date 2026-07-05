package org.example.tree;

import java.util.LinkedList;
import java.util.Queue;

public class CountOfNodesInATree {

    // BFS — level by level, count every node we dequeue
    public static int countNodesDFS(TreeNode root) {
        if (root == null) return 0;

        int count = 0;
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            TreeNode node = queue.poll();
            count++;                                  // count this node

            if (node.left != null) queue.offer(node.left);
            if (node.right != null) queue.offer(node.right);
        }

        return count;
    }

    // recursive DFS — count current node + all left + all right
    public static int countNodesBFS(TreeNode root) {
        if (root == null) return 0;
        return 1 + countNodesBFS(root.left) + countNodesBFS(root.right);
    }

}
