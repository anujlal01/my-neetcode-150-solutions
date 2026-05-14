package org.example.tree;

/*
A path in a binary tree is a sequence of nodes where each pair of adjacent nodes in the sequence has an edge connecting them. A node can only appear in the sequence at most once. Note that the path does not need to pass through the root.

The path sum of a path is the sum of the node's values in the path.

Given the root of a binary tree, return the maximum path sum of any non-empty path.

Example 1:

Input: root = [1,2,3]
Output: 6
Explanation: The optimal path is 2 -> 1 -> 3 with a path sum of 2 + 1 + 3 = 6.
Example 2:

Input: root = [-10,9,20,null,null,15,7]
Output: 42
Explanation: The optimal path is 15 -> 20 -> 7 with a path sum of 15 + 20 + 7 = 42.

Input: [1,2,3]

    1
   / \
  2   3

Optimal path:

2 → 1 → 3

Example 2
Input: [-10,9,20,null,null,15,7]

        -10
        /  \
       9    20
           /  \
          15   7

Optimal path:

15 → 20 → 7 = 42
 */
public class MaxSumPath {

    //each node return
    //return   [node.val + max(left, right)]

    //globalMax = max(globalMax, left + node.val + right)
    /*
    above is important
    Key Rule

     A path must look like:   node → parent → parent → ...
     NOT:
        left ↘
                node → parent
        right ↗

     */

    int globalMax = Integer.MIN_VALUE;

    public int maxPathSum(TreeNode root) {
        dfs(root);
        return globalMax;
    }

    private int dfs(TreeNode node) {
        if (node == null) return 0;

        int left = Math.max(0, dfs(node.left));
        int right = Math.max(0, dfs(node.right));

        // update global max (path through this node)
        globalMax = Math.max(globalMax, left + right + node.val);

        // return max path going up (one side only)
        return node.val + Math.max(left, right);
    }

    public static void main(String[] args) {

        /*
                -10
                /  \
               9    20
                   /  \
                  15   7
        */

        TreeNode root = new TreeNode(-10);
        root.left = new TreeNode(9);
        root.right = new TreeNode(20);
        root.right.left = new TreeNode(15);
        root.right.right = new TreeNode(7);

        MaxSumPath sol = new MaxSumPath();
        int result = sol.maxPathSum(root);

        System.out.println("Max Path Sum: " + result); // Expected: 42
    }



}
