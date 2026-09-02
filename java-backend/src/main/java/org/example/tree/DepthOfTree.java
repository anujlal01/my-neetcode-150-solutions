package org.example.tree;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

/*
Given the root of a binary tree, return its maximum depth.

A binary tree's maximum depth is the number of nodes along the longest path from the
root node down to the farthest leaf node.

Example 1:
Input: root = [3,9,20,null,null,15,7]

Output: 3
Example 2:
Input: root = [1,null,2]
Output: 2
 */
public class DepthOfTree {

    /**
     * Time Complexity: O(N)
     * - Space Complexity: O(H), height of the tree
     *
     * @param root
     * @return
     */
    int maxDepthRecursionDFS(TreeNode root) {
        if (root == null) return 0;

        int leftDepth = maxDepthRecursionDFS(root.left);
        int rightDepth = maxDepthRecursionDFS(root.right);

        return 1 + Math.max(leftDepth, rightDepth);
    }

    //without recursion  BFS with queue
    //Iterative Solution (BFS)
    int maxDepthBFS(TreeNode root) {
        if (root == null) return 0;
        int height = 0;
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            int levelSize = queue.size();  // 👈 number of nodes in current level
            //you want to incrrement 1 at each level.
            // if dont do that you will counting nodes not level
            for (int i = 0; i < levelSize; i++) {
                TreeNode node = queue.poll();

                if (node.left != null) queue.offer(node.left);
                if (node.right != null) queue.offer(node.right);
            }
            height++;  // ✅ increment after finishing one level
        }
        return height;
    }


    public static int maxDepthDFS(TreeNode root) {
        if (root == null) return 0;

        Stack<Pair<TreeNode, Integer>> stack = new Stack<>();
        stack.push(new Pair<>(root, 1));

        int maxDepth = 0;

        while (!stack.isEmpty()) {
            Pair<TreeNode, Integer> curr = stack.pop();
            TreeNode node = curr.getKey();
            int depth = curr.getValue();

            if (node != null) {
                maxDepth = Math.max(maxDepth, depth);

                // push children with incremented depth
                if (node.left != null) {
                    stack.push(new Pair<>(node.left, depth + 1));
                }
                if (node.right != null) {
                    stack.push(new Pair<>(node.right, depth + 1));
                }
            }
        }
        return maxDepth;
    }
}

