package org.example.tree;

import java.util.LinkedList;
import java.util.Queue;

/*
Given the roots of two binary trees p and q, write a function to check if they are the same or not.

Two binary trees are considered the same if they are structurally identical, and the nodes have the same value.

Example 1:

Input: p = [1,2,3], q = [1,2,3]
Output: true
Example 2:

Input: p = [1,2], q = [1,null,2]
Output: false
 */
public class SameTree {
    /*
    1. Both nodes are null → OK
    2. One is null → NOT OK
    3. Values differ → NOT OK
    4. Otherwise → check left AND right

    Time: O(n) (visit every node once)   n = number of node in p and q
    Space: O(h) recursion stack
     */
    boolean isSameTree(TreeNode p, TreeNode q){
       /// case 1: both null
        if (p == null && q == null) return true;

        // case 2: one null
        if (p == null || q == null) return false;

        // case 3: values differ
        if (p.val != q.val) return false;

        return isSameTree(p.left, q.left) &&
                isSameTree(p.right, q.right);

    }

    //queue is BFS
    public boolean isSameTreeBFS(TreeNode p, TreeNode q) {
        Queue<TreeNode> queue = new LinkedList<>();
        queue.offer(p);
        queue.offer(q);

        while (!queue.isEmpty()) {
            TreeNode n1 = queue.poll();
            TreeNode n2 = queue.poll();

            // both null → continue
            if (n1 == null && n2 == null) continue;

            // one null OR values differ → false
            if (n1 == null || n2 == null || n1.val != n2.val) {
                return false;
            }

            // enqueue children in same order
            queue.offer(n1.left);
            queue.offer(n2.left);
            queue.offer(n1.right);
            queue.offer(n2.right);
        }

        return true;
    }
}
