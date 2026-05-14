package org.example.tree;
/*
Share Given a binary tree root, a node X in the tree is named good if in the path from root to X there are no nodes with a value greater than X.

Return the number of good nodes in the binary tree.

Example 1:

Input: root = [3,1,4,3,null,1,5]

nput:

[3,1,4,3,null,1,5]

Tree structure:

        3
       / \
      1   4
     /   / \
    3   1   5
What does “good node” mean?

A node X is good if along the path from root → X,
no node has a value greater than X.

👉 In other words:
At each node, check:
node.val >= max value seen so far on the path
Output: 4
Root Node (3) is always a good node.
Node 4 -> (3,4) is the maximum value in the path starting from the root.
Node 5 -> (3,4,5) is the maximum value in the path
Node 3 -> (3,1,3) is the maximum value in the path.




Example 2:

Input: root = [3,3,null,4,2]
Output: 3
       3
       /
      3
     / \
    4   2
Explanation: Node 2 -> (3, 3, 2) is not good, because "3" is higher than it.
 */
public class CountOfGoodNodes {

    public int goodNodes(TreeNode root) {
        return dfs(root, Integer.MIN_VALUE);
    }

    private int dfs(TreeNode node, int maxSoFar) {
        if (node == null) return 0;

        int count = 0;

        if (node.val >= maxSoFar) {
            count = 1; // this node is good
            maxSoFar = node.val; // update max
        }

        count += dfs(node.left, maxSoFar);
        count += dfs(node.right, maxSoFar);

        return count;
    }
}
