package org.example.tree;

/*
Given two integer arrays preorder and inorder where preorder is the preorder traversal of a
binary tree and inorder is the inorder traversal of the same tree, construct and return the binary tree.

Example 1:

Input: preorder = [3,9,20,15,7], inorder = [9,3,15,20,7]
Output: [3,9,20,null,null,15,7]


Note
Binary Tree — just a structure rule. Each node can have at most 2 children (left and right).
That's it. The values can be in any order — no rules about what goes left or right.
BST (Binary Search Tree) — a binary tree with an extra ordering rule enforced at every single node:
Array given is BT not BST. thats why inorder is not sorted


 */

import java.util.HashMap;
import java.util.Map;

public class ConstructBinaryTree {

    /*
    Neither array alone is enough to uniquely reconstruct a tree.
    Tree:
         *         1
         *        / \
         *       2   3
         *      / \   \
         *     4   5   6


    Preorder (Root → Left → Right)= [1,2,4,5,3,6] tells us the root is always the first element. But it can't tell us how many nodes go left vs right.
    Inorder Left → Root → Right. = [4,2,5,1,3, 6] tells us the left/right split — everything left of the root in inorder is the left subtree, everything right is the right subtree. But it can't tell us which node is the root.
    Together they uniquely identify the tree:

    Preorder → WHO is the root
    Inorder  → HOW MANY nodes go left vs right

    Note
    Binary Tree — just a structure rule. Each node can have at most 2 children (left and right). That's it. The values can be in any order — no rules about what goes left or right.
    BST (Binary Search Tree) — a binary tree with an extra ordering rule enforced at every single node:
    Array given is BT not BST. thats why inorder is not sorted

    Algo
    At each step:
    1. Take first element of preorder → root
    2. Find it in inorder → split left/right. Note down number of nodes in the left
    3. use left/right from step 2 to split preorder. Use subtree size to split preorder
    4. Recurse

 Now you have two smaller subproblems — apply the same logic recursively.
Preorder: [1, | 2,4,5 | 3,6]
Inorder:  [4,2,5 | 1 | 3,6]
             left      right
Left subtree:
Preorder: [2, 4, 5]   → root is 2
Inorder:  [4, 2, 5]   → 4 is left of 2,  5 is right of 2
                         left has 1 node, right has 1 node

Preorder slice: left=[4], right=[5]

So: root=2, left=4, right=5  ✓
Right subtree:
Preorder: [3, 6]      → root is 3
Inorder:  [3, 6]      → nothing left of 3,  6 is right of 3
                         left has 0 nodes, right has 1 node

Preorder slice: left=[], right=[6]

So: root=3, left=null, right=6  ✓

    Here it is in plain English:

    You already know the root (from preorder).
    You find that root in inorder.
    Everything to the left of it in inorder belongs to the left subtree.
    The number of elements there = size of the left subtree.

Now the key jump:
    In preorder, right after the root, nodes are listed in this order:
    first all nodes of the left subtree
    then all nodes of the right subtree

So:
If left subtree has k nodes, then the next k elements in preorder belong to the left subtree.
Everything after that belongs to the right subtree.

     */


    // Stores value → index mapping for inorder array.
    // Lets us find the root's position in O(1) instead of scanning each time.
    Map<Integer, Integer> inorderIndex = new HashMap<>();

    TreeNode buildTree(int[] preorder, int[] inorder) {
        // Pre-populate the map: value → its index in inorder array
        for (int i = 0; i < inorder.length; i++) {
            inorderIndex.put(inorder[i], i);
        }

        return build(preorder, 0, preorder.length - 1,
                inorder, 0, inorder.length - 1);
    }


    // ----- Core recursive builder -----
    //
    // preorder : the full preorder array
    // preStart : start index of current subtree's preorder slice
    // preEnd   : end   index of current subtree's preorder slice
    // inStart  : start index of current subtree's inorder  slice
    // inEnd    : end   index of current subtree's inorder  slice
    //
    // We pass index ranges instead of creating new sub-arrays
    // → avoids extra memory allocation, keeps it O(n) space overall.
    /*

    Tree:
         *         1
         *        / \
         *       2   3
         *      / \   \
         *     4   5   6

Preorder: 1,2,4,5,3,6
     */

    TreeNode build(int[] preorder, int preStart, int preEnd,
               int[] inorder, int inStart, int inEnd) {

        // Base case: no elements left → no node to create
        if (preStart > preEnd) return null;

        // Step 1: First element of current preorder slice is the ROOT
        int rootVal = preorder[preStart];
        TreeNode root = new TreeNode(rootVal);

        // Step 2: Find root in inorder → splits left and right subtrees
        int rootIndexInInorder = inorderIndex.get(rootVal);

        // Step 3: Count how many nodes are in the LEFT subtree
        int leftSubtreeSize = rootIndexInInorder - inStart;

        // Step 4: Recurse for LEFT subtree
        //   preorder slice: [preStart+1 ... preStart+leftSubtreeSize]
        //   inorder  slice: [inStart    ... rootIndexInInorder - 1  ]
        root.left = build(preorder,
                preStart + 1,
                preStart + leftSubtreeSize,
                inorder,
                inStart,
                rootIndexInInorder - 1);

        // Step 5: Recurse for RIGHT subtree
        //   preorder slice: [preStart+leftSubtreeSize+1 ... preEnd]
        //   inorder  slice: [rootIndexInInorder+1       ... inEnd ]
        root.right = build(preorder,
                preStart + leftSubtreeSize + 1,
                preEnd,
                inorder,
                rootIndexInInorder + 1,
                inEnd);

        return root;
    }



    // ----- Helper: print tree level-by-level for verification -----
    void printTree(TreeNode root) {
        if (root == null) {
            System.out.println("null");
            return;
        }

        java.util.Queue<TreeNode> queue = new java.util.LinkedList<>();
        queue.add(root);
        StringBuilder sb = new StringBuilder("[");

        while (!queue.isEmpty()) {
            TreeNode node = queue.poll();
            if (node == null) {
                sb.append("null, ");
            } else {
                sb.append(node.val).append(", ");
                queue.add(node.left);
                queue.add(node.right);
            }
        }

        // Trim trailing nulls and commas for clean output
        String output = sb.toString().replaceAll("(, null)*,$", "").replaceAll(", $", "") + "]";
        System.out.println(output);
    }

    // ----- Main -----
    public static void main(String[] args) {

        ConstructBinaryTree solution = new ConstructBinaryTree();

        // Example:
        // preorder = [3, 9, 20, 15, 7]
        // inorder  = [9, 3, 15, 20,  7]
        //
        // Expected tree:
        //       3
        //      / \
        //     9  20
        //        / \
        //       15   7

        int[] preorder = {3, 9, 20, 15, 7};
        int[] inorder = {9, 3, 15, 20, 7};

        TreeNode root = solution.buildTree(preorder, inorder);

        System.out.print("Constructed tree (level-order): ");
        solution.printTree(root);   // [3, 9, 20, null, null, 15, 7]
    }
}

