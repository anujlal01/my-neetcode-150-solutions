package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LowestCommonAncestorTest {

    @Test
    void test_lca_rootIsLCA() {
        LowestCommonAncestor solution = new LowestCommonAncestor();
        TreeNode root = new TreeNode(6);
        root.left = new TreeNode(2); root.right = new TreeNode(8);
        TreeNode p = new TreeNode(2); TreeNode q = new TreeNode(8);
        assertEquals(6, solution.lowestCommonAncestor(root, p, q).val);
    }

    @Test
    void test_lca_nodeIsDescendant() {
        LowestCommonAncestor solution = new LowestCommonAncestor();
        TreeNode root = new TreeNode(6);
        root.left = new TreeNode(2); root.right = new TreeNode(8);
        root.left.left = new TreeNode(0); root.left.right = new TreeNode(4);
        TreeNode p = new TreeNode(2); TreeNode q = new TreeNode(4);
        assertEquals(2, solution.lowestCommonAncestor(root, p, q).val);
    }

    @Test
    void test_lca_twoNodeTree() {
        LowestCommonAncestor solution = new LowestCommonAncestor();
        TreeNode root = new TreeNode(2);
        root.left = new TreeNode(1);
        TreeNode p = new TreeNode(2); TreeNode q = new TreeNode(1);
        assertEquals(2, solution.lowestCommonAncestor(root, p, q).val);
    }
}
