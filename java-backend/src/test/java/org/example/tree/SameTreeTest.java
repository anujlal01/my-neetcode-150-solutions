package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SameTreeTest {

    @Test
    void test_isSameTree_identical() {
        SameTree solution = new SameTree();
        TreeNode p = new TreeNode(1); p.left = new TreeNode(2); p.right = new TreeNode(3);
        TreeNode q = new TreeNode(1); q.left = new TreeNode(2); q.right = new TreeNode(3);
        assertTrue(solution.isSameTree(p, q));
    }

    @Test
    void test_isSameTree_different() {
        SameTree solution = new SameTree();
        TreeNode p = new TreeNode(1); p.left = new TreeNode(2);
        TreeNode q = new TreeNode(1); q.right = new TreeNode(2);
        assertFalse(solution.isSameTree(p, q));
    }

    @Test
    void test_isSameTree_bothNull() {
        SameTree solution = new SameTree();
        assertTrue(solution.isSameTree(null, null));
    }
}
