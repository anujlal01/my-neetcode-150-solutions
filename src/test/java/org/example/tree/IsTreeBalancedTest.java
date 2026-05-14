package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IsTreeBalancedTest {

    @Test
    void test_isBalanced_balancedTree() {
        IsTreeBalanced solution = new IsTreeBalanced();
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(9);
        root.right = new TreeNode(20);
        root.right.left = new TreeNode(15); root.right.right = new TreeNode(7);
        assertTrue(solution.isBalanced(root));
    }

    @Test
    void test_isBalanced_unbalancedTree() {
        IsTreeBalanced solution = new IsTreeBalanced();
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2);
        root.left.left = new TreeNode(3);
        root.left.left.left = new TreeNode(4);
        assertFalse(solution.isBalanced(root));
    }

    @Test
    void test_isBalanced_nullRoot() {
        IsTreeBalanced solution = new IsTreeBalanced();
        assertTrue(solution.isBalanced(null));
    }
}
