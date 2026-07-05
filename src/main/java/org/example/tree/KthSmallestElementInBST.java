package org.example.tree;
/*
Given the root of a binary search tree, and an integer k,
return the kth smallest value (1-indexed) of all the values of the nodes in the tree.

Example 1:

Input: root = [3,1,4,null,2], k = 1
Output: 1
    3
   / \
  1   4
   \
    2
Inorder traversal:
1 → 2 → 3 → 4
So:
1st smallest → 1
2nd smallest → 2
3rd smallest → 3

Example 2:

Input: root = [5,3,6,2,4,null,null,1], k = 3
Output: 3
5,3,6,2,4,null,null,1], k = 3

Tree:

        5
       / \
      3   6
     / \
    2   4
   /
  1
Inorder traversal:
1 → 2 → 3 → 4 → 5 → 6

👉 3rd smallest = 3


If you traverse the tree in inorder (Left → Node → Right),
you get the values in sorted ascending order.



    /**
     In order raversal will give value in order (asending)
     If you traverse the tree in inorder (Left → Node → Right),
     you get the values in sorted ascending order.
     So counting nodes in this order is equivalent to:
     “give me the kth smallest in a sorted array”

     You don’t need to traverse the whole tree
     👉 Stop as soon as you reach the kth element

     TWalkthrough for Example 2 (k = 3):
     Tree inorder sequence:   1 → 2 → 3 → 4 → 5 → 6
                              ↑   ↑   ↑
                             k=1 k=2 k=3  ← stop here, answer = 3

     Two shared variables explained:
     VariablePurposecountCounts how many nodes visited so far in inorderresultStores the answer the
     moment count == k

     Using instance variables avoids passing them as extra parameters, keeping the recursive method
      signature clean and easy to read.


     Complexity:

     Time: O(H + k) where H = tree height — we stop as soon as we find the kth node
     Space: O(H) — recursion call stack depth equals the height of the tree
     */


public class KthSmallestElementInBST {

    // ----- Key Insight -----
    // In a BST, an INORDER traversal (Left → Root → Right)
    // always visits nodes in ASCENDING (sorted) order.
    //
    // So the kth smallest element = the kth node visited in inorder traversal.
    //
    // Example tree:        5
    //                     / \
    //                    3   6
    //                   / \
    //                  2   4
    //                 /
    //                1
    // Inorder: 1 → 2 → 3 → 4 → 5 → 6
    // k=3 → answer is 3 ✓

    // We use two instance variables so the recursive helper can
    // share state across calls without needing return values.
    int count  = 0;   // how many nodes have we visited so far
    int result = -1;  // stores the answer once found

    // Inorder recursive helper
    // Visits nodes in ascending order; stops as soon as kth is found.
    void inorder(TreeNode node, int k) {

        // Base case: nothing to do for a null node
        if (node == null) return;

        // 1. Go LEFT first (smaller values)
        inorder(node.left, k);

        // 2. Visit current node — increment counter
        count++;
        if (count == k) {
            result = node.val;  // found the kth smallest!
            return;             // no need to go further
        }

        // 3. Go RIGHT (larger values) — only if answer not found yet
        if (result == -1) {
            inorder(node.right, k);
        }
    }

    int kthSmallest(TreeNode root, int k) {
        inorder(root, k);
        return result;
    }

    // ----- Main -----
    public static void main(String[] args) {
        KthSmallestElementInBST solution = new KthSmallestElementInBST();

        /*  Example 1:
         *       3
         *      / \
         *     1   4
         *      \
         *       2
         *  Inorder: 1 2 3 4  →  k=1 → answer: 1
         */
        TreeNode root1 = new TreeNode(3);
        root1.left  = new TreeNode(1);
        root1.right = new TreeNode(4);
        root1.left.right = new TreeNode(2);

        System.out.println("Example 1 → k=1: " + solution.kthSmallest(root1, 1));  // 1

        // Reset state for next call
        solution.count  = 0;
        solution.result = -1;

        /*  Example 2:
         *         5
         *        / \
         *       3   6
         *      / \
         *     2   4
         *    /
         *   1
         *  Inorder: 1 2 3 4 5 6  →  k=3 → answer: 3
         */
        TreeNode root2 = new TreeNode(5);
        root2.left  = new TreeNode(3);
        root2.right = new TreeNode(6);
        root2.left.left  = new TreeNode(2);
        root2.left.right = new TreeNode(4);
        root2.left.left.left = new TreeNode(1);

        System.out.println("Example 2 → k=3: " + solution.kthSmallest(root2, 3));  // 3
    }
}
