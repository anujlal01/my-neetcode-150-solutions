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
      4
     / \
    2   5
   / \
  1   3

Preorder: 4 2 1 3 5
 */
public class PreOrder {
    public List<Integer> preorder(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        dfs(root, result);
        return result;
    }

    private void dfs(TreeNode node, List<Integer> result) {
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
}
