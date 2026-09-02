package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MaxSumPathTest {

    @Test
    void test_maxPathSum_basicCase() {
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2); root.right = new TreeNode(3);
        assertEquals(6, new MaxSumPath().maxPathSum(root));
    }

    @Test
    void test_maxPathSum_withNegatives() {
        TreeNode root = new TreeNode(-10);
        root.left = new TreeNode(9);
        root.right = new TreeNode(20);
        root.right.left = new TreeNode(15); root.right.right = new TreeNode(7);
        assertEquals(42, new MaxSumPath().maxPathSum(root));
    }

    @Test
    void test_maxPathSum_singleNode() {
        assertEquals(-3, new MaxSumPath().maxPathSum(new TreeNode(-3)));
    }
}
