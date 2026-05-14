package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MinDepthTest {

    @Test
    void test_minDepth_nullRoot() {
        MinDepth solution = new MinDepth();
        assertEquals(0, solution.minDepthRecursionDFS(null));
    }

    @Test
    void test_minDepth_singleNode() {
        TreeNode root = new TreeNode(1);
        assertEquals(1, MinDepth.minDepthBFSUsingQueue(root));
    }

    @Test
    void test_minDepth_skewedRight() {
        TreeNode root = new TreeNode(1);
        root.right = new TreeNode(2);
        assertEquals(2, MinDepth.minDepthBFSUsingQueue(root));
    }
}
