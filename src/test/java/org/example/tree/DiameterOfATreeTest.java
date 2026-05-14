package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DiameterOfATreeTest {

    @Test
    void test_diameterOfBinaryTree_fiveNodes() {
        DiameterOfATree solution = new DiameterOfATree();
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2); root.right = new TreeNode(3);
        root.left.left = new TreeNode(4); root.left.right = new TreeNode(5);
        assertEquals(3, solution.diameterOfBinaryTree(root));
    }

    @Test
    void test_diameterOfBinaryTree_twoNodes() {
        DiameterOfATree solution = new DiameterOfATree();
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2);
        assertEquals(1, solution.diameterOfBinaryTree(root));
    }

    @Test
    void test_diameterOfBinaryTree_singleNode() {
        DiameterOfATree solution = new DiameterOfATree();
        assertEquals(0, solution.diameterOfBinaryTree(new TreeNode(1)));
    }
}
