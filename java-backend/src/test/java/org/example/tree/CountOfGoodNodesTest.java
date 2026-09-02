package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CountOfGoodNodesTest {

    @Test
    void test_goodNodes_example1() {
        CountOfGoodNodes solution = new CountOfGoodNodes();
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(1); root.right = new TreeNode(4);
        root.left.left = new TreeNode(3);
        root.right.left = new TreeNode(1); root.right.right = new TreeNode(5);
        assertEquals(4, solution.goodNodes(root));
    }

    @Test
    void test_goodNodes_singleNode() {
        CountOfGoodNodes solution = new CountOfGoodNodes();
        assertEquals(1, solution.goodNodes(new TreeNode(1)));
    }

    @Test
    void test_goodNodes_decreasingPath() {
        CountOfGoodNodes solution = new CountOfGoodNodes();
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(3);
        root.left.left = new TreeNode(4);
        root.left.right = new TreeNode(2);
        assertEquals(3, solution.goodNodes(root));
    }
}
