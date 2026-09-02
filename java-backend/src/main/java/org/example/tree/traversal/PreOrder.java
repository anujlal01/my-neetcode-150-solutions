package org.example.tree.traversal;

import org.example.tree.TreeNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/*
Preorder (Root → Left → Right)
Process node before children
Useful for:
Copying a tree
Serialization
Example:
  Tree:
         *         1
         *        / \
         *       2   3
         *      / \   \
         *     4   5   6

Preorder: 1,2,4,5,3,6
 */
public class

PreOrder {
    public static List<Integer> preorder(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        dfs(root, result);
        return result;
    }

    private static void dfs(TreeNode node, List<Integer> result) {
        if (node == null) return;

        result.add(node.val);   // Root
        dfs(node.left, result); // Left
        dfs(node.right, result);// Right
    }

    public List<Integer> preorderDFS(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;

        Stack<TreeNode> stack = new Stack<>();
        stack.push(root);

        while (!stack.isEmpty()) {
            TreeNode node = stack.pop();
            result.add(node.val); // Root

            //LIFO
            // Push right first
            if (node.right != null) {
                stack.push(node.right);
            }

            // Then left
            if (node.left != null) {
                stack.push(node.left);
            }
        }

        return result;
    }

    public static void main(String[] args) {
        /*
         * Tree:
         *         1
         *        / \
         *       2   3
         *      / \   \
         *     4   5   6
         */
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2);
        root.right = new TreeNode(3);
        root.left.left = new TreeNode(4);
        root.left.right = new TreeNode(5);
        root.right.right = new TreeNode(6);

        // ── Recursive ──
        List<Integer> pre = preorder(root);
        System.out.println("Recursive pre-order  : " + pre);   // [1, 2, 4, 5, 3, 6]
    }
}
