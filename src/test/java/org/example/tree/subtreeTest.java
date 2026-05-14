package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class subtreeTest {

    @Test
    void test_isSubtree_isSubtree() {
        subtree solution = new subtree();
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(4); root.right = new TreeNode(5);
        root.left.left = new TreeNode(1); root.left.right = new TreeNode(2);
        TreeNode sub = new TreeNode(4);
        sub.left = new TreeNode(1); sub.right = new TreeNode(2);
        assertTrue(solution.isSubtree(root, sub));
    }

    @Test
    void test_isSubtree_notSubtree() {
        subtree solution = new subtree();
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(4); root.right = new TreeNode(5);
        root.left.left = new TreeNode(1); root.left.right = new TreeNode(2);
        root.left.right.left = new TreeNode(0);
        TreeNode sub = new TreeNode(4);
        sub.left = new TreeNode(1); sub.right = new TreeNode(2);
        assertFalse(solution.isSubtree(root, sub));
    }

    @Test
    void test_isSubtree_nullRoot() {
        subtree solution = new subtree();
        assertFalse(solution.isSubtree(null, new TreeNode(1)));
    }
}
