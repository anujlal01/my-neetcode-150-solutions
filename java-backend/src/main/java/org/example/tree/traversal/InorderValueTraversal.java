package org.example.tree.traversal;

import org.example.tree.TreeNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/*
Inorder traversal follows Left → Root → Right.
For a binary tree, this means:
Recursively visit the left subtree
Process current node
Recursively visit the right subtree

      4
     / \
    2   5
   / \
  1   3
Walkthrough
Start at 4
Go left → 2
Go left → 1
Left = null → print 1
Back to 2 → print 2
Go right → 3 → print 3
Back to 4 → print 4
Go right → 5 → print 5
Output
1 2 3 4 5
 */
public class InorderValueTraversal {

    public void inorder(TreeNode root) {
        if (root == null) return;
        inorder(root.left);        // Step 1: Left
        System.out.print(root.val + " "); // Step 2: Root
        inorder(root.right);       // Step 3: Right
    }

    //in case you wan to return list
    public List<Integer> inorderList(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        dfs(root, result);
        return result;
    }

    private void dfs(TreeNode node, List<Integer> result) {
        if (node == null) return;

        dfs(node.left, result);     // Left
        result.add(node.val);       // Root
        dfs(node.right, result);    // Right
    }


    //without recursion dfs
    public List<Integer> inorderDFS(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        Stack<TreeNode> stack = new Stack<>();

        TreeNode current = root;

        while (true) {

            // Step 1: go left as much as possible
            while (current != null) {
                stack.push(current);
                current = current.left;
            }

            // Step 2: if nothing left to process → done
            if (stack.isEmpty()) break;

            // Step 3: process node
            TreeNode node = stack.pop();
            result.add(node.val);

            // Step 4: move to right subtree
            current = node.right;
        }

        return result;
    }
}
