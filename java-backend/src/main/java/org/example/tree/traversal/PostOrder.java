package org.example.tree.traversal;

import org.example.tree.TreeNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/*
Example:
      4
     / \
    2   5
   / \
  1   3

 Process node after children
Useful for:
Deleting tree
Evaluating expressions
Postorder: 1 3 2 5 4

Go all the way down, finish children first, then process the node`

 */
public class PostOrder {
    public List<Integer> postorderRecursion(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        dfs(root, result);
        return result;
    }

    private void dfs(TreeNode node, List<Integer> result) {
        if (node == null) return;

        dfs(node.left, result);    // Left
        dfs(node.right, result);   // Right
        result.add(node.val);      // Root (last!)
    }

    //without recursion
    //dfs using stack
    // ----- Iterative Postorder Traversal (Single Stack) -----
    //
    // Postorder visits: Left → Right → Root
    //
    // Key Idea:
    //   We use one stack + one "lastVisited" pointer to decide
    //   whether we should go deeper or print the current node.
    //
    // Rules at each step:
    //   1. Go as far LEFT as possible, pushing nodes onto the stack.
    //   2. Peek at the top node (don't pop yet).
    //      a. If it has a RIGHT child AND right child wasn't just visited
    //         → move to the right subtree first.
    //      b. Otherwise (no right child, or right subtree already done)
    //         → it's safe to visit (pop & record) this node now.

    static List<Integer> postorder(TreeNode root) {
        List<Integer> result = new ArrayList<>();

        Stack<TreeNode> stack = new Stack<>();
        TreeNode current = root;
        TreeNode lastVisited = null;   // tracks the node we visited most recently

        while (current != null || !stack.isEmpty()) {

            // Phase 1: Walk all the way down the left side
            while (current != null) {
                stack.push(current);
                current = current.left;
            }

            // Phase 2: Peek — don't pop yet
            TreeNode peekNode = stack.peek();

            // If the right subtree exists AND hasn't been visited yet,
            // we must handle the right side before visiting peekNode.
            if (peekNode.right != null && peekNode.right != lastVisited) {
                current = peekNode.right;   // dive into right subtree

            } else {
                // Right subtree is done (or doesn't exist) → visit peekNode now
                stack.pop();
                result.add(peekNode.val);
                lastVisited = peekNode;     // remember we just visited this node
            }
        }

        return result;
    }

    // ----- Main: Build a sample tree and print the traversal -----
    public static void main(String[] args) {

        /*  Building this tree:
         *
         *          1
         *         / \
         *        2   3
         *       / \   \
         *      4   5   6
         *
         *  Expected Postorder: 4 5 2 6 3 1
         */

        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2);
        root.right = new TreeNode(3);
        root.left.left = new TreeNode(4);
        root.left.right = new TreeNode(5);
        root.right.right = new TreeNode(6);

        List<Integer> output = postorder(root);

        System.out.println("Postorder Traversal (Left → Right → Root):");
        System.out.println(output);  // [4, 5, 2, 6, 3, 1]
    }
}
