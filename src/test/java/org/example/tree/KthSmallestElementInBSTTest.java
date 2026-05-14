package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KthSmallestElementInBSTTest {

    @Test
    void test_kthSmallest_firstSmallest() {
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(1); root.right = new TreeNode(4);
        root.left.right = new TreeNode(2);
        assertEquals(1, new KthSmallestElementInBST().kthSmallest(root, 1));
    }

    @Test
    void test_kthSmallest_thirdSmallest() {
        TreeNode root = new TreeNode(5);
        root.left = new TreeNode(3); root.right = new TreeNode(6);
        root.left.left = new TreeNode(2); root.left.right = new TreeNode(4);
        root.left.left.left = new TreeNode(1);
        assertEquals(3, new KthSmallestElementInBST().kthSmallest(root, 3));
    }

    @Test
    void test_kthSmallest_singleNode() {
        assertEquals(5, new KthSmallestElementInBST().kthSmallest(new TreeNode(5), 1));
    }
}
