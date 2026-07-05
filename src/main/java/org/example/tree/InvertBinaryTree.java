package org.example.tree;
/*
Given the root of a binary tree, invert the tree, and return its root.

Example 1:
Input: root = [4,2,7,1,3,6,9]
Output: [4,7,2,9,6,3,1]
Tree form
        4
      /   \
     2     7
    / \   / \
   1   3 6   9
Output (after invert)

[4,7,2,9,6,3,1]

Inverted tree
        4
      /   \
     7     2
    / \   / \
   9   6 3   1


Example 2:
Input: root = [2,1,3]
Output: [2,3,1]
Example 3:
Input: root = []
Output: []


 */
//IMPORTANT
//Solutions:
//Stack DFS
//recursion DFS
//queye  linkedIn : BFS

import java.util.*;

public class InvertBinaryTree {

    // Recursive DFS inversion
    public static TreeNode invertTreeRecursiveDFS(TreeNode root) {
        if (root == null) return null;

        // swap
        TreeNode temp = root.left;
        root.left = root.right;
        root.right = temp;

        // recurse
        //if(root.left !=null) System.out.println("root.left ="+root.left.val);
        invertTreeRecursiveDFS(root.left);
        //if(root.right !=null)  System.out.println("root.right ="+root.right.val);
        invertTreeRecursiveDFS(root.right);

        return root;
    }

    // Helper: level order print (to verify result)
    //BFS: uses FIFO linkedin queue to traverse node at each level by level
    public static List<Integer> levelOrder(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;

        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            TreeNode curr = queue.poll();
            result.add(curr.val);

            if (curr.left != null) queue.offer(curr.left);
            if (curr.right != null) queue.offer(curr.right);
        }

        return result;
    }

    //DFS using stack
    public static TreeNode invertTreeDFSWithStack(TreeNode root) {
        if (root == null) return null;

        Stack<TreeNode> stack = new Stack<>();
        stack.push(root);

        while (!stack.isEmpty()) {
            TreeNode curr = stack.pop();

            // swap children
            TreeNode temp = curr.left;
            curr.left = curr.right;
            curr.right = temp;

            // push children to stack
            if (curr.left != null) stack.push(curr.left);
            if (curr.right != null) stack.push(curr.right);
        }

        return root;
    }


    // BFS inversion using queue
    public static TreeNode invertTreeBFSwithQueue(TreeNode root) {
        if (root == null) return null;

        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            TreeNode curr = queue.poll();

            // swap children
            TreeNode temp = curr.left;
            curr.left = curr.right;
            curr.right = temp;

            // enqueue children
            if (curr.left != null) queue.offer(curr.left);
            if (curr.right != null) queue.offer(curr.right);
        }

        return root;
    }


    public static void main(String[] args) {
        /*
            Build input: [4,2,7,1,3,6,9]

                    4
                  /   \
                 2     7
                / \   / \
               1   3 6   9
        */

        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2);
        root.right = new TreeNode(7);

        root.left.left = new TreeNode(1);
        root.left.right = new TreeNode(3);

        root.right.left = new TreeNode(6);
        root.right.right = new TreeNode(9);

        // Before inversion
        System.out.println("Original (Level Order): " + levelOrder(root));

        // Invert
        invertTreeRecursiveDFS(root);

        // After inversion
        System.out.println("Inverted (Level Order): " + levelOrder(root));
    }
}
