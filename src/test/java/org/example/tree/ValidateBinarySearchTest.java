package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidateBinarySearchTest {

    @Test
    void test_isValidBST_validBST() {
        ValidateBinarySearch solution = new ValidateBinarySearch();
        TreeNode root = new TreeNode(2);
        root.left = new TreeNode(1); root.right = new TreeNode(3);
        assertTrue(solution.isValidBST(root));
    }

    @Test
    void test_isValidBST_invalidBST() {
        ValidateBinarySearch solution = new ValidateBinarySearch();
        TreeNode root = new TreeNode(5);
        root.left = new TreeNode(1);
        root.right = new TreeNode(6);
        root.right.left = new TreeNode(3); root.right.right = new TreeNode(7);
        assertFalse(solution.isValidBST(root));
    }

    @Test
    void test_isValidBST_singleNode() {
        ValidateBinarySearch solution = new ValidateBinarySearch();
        assertTrue(solution.isValidBST(new TreeNode(1)));
    }
}
