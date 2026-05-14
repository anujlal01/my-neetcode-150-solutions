package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConstructBinaryTreeTest {

    @Test
    void test_buildTree_basicCase() {
        ConstructBinaryTree solution = new ConstructBinaryTree();
        TreeNode root = solution.buildTree(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7});
        assertEquals(3, root.val);
        assertEquals(9, root.left.val);
        assertEquals(20, root.right.val);
    }

    @Test
    void test_buildTree_singleElement() {
        ConstructBinaryTree solution = new ConstructBinaryTree();
        TreeNode root = solution.buildTree(new int[]{1}, new int[]{1});
        assertEquals(1, root.val);
        assertNull(root.left);
        assertNull(root.right);
    }

    @Test
    void test_buildTree_twoElements() {
        ConstructBinaryTree solution = new ConstructBinaryTree();
        TreeNode root = solution.buildTree(new int[]{1, 2}, new int[]{2, 1});
        assertEquals(1, root.val);
        assertEquals(2, root.left.val);
    }
}
