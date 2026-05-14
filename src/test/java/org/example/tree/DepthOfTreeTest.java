package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DepthOfTreeTest {

    @Test
    void test_maxDepth_threeLevelTree() {
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(9);
        root.right = new TreeNode(20);
        root.right.left = new TreeNode(15);
        root.right.right = new TreeNode(7);
        DepthOfTree solution = new DepthOfTree();
        assertEquals(3, solution.maxDepthRecursionDFS(root));
    }

    @Test
    void test_maxDepth_nullRoot() {
        DepthOfTree solution = new DepthOfTree();
        assertEquals(0, solution.maxDepthRecursionDFS(null));
    }

    @Test
    void test_maxDepth_BFS() {
        TreeNode root = new TreeNode(1);
        root.right = new TreeNode(2);
        DepthOfTree solution = new DepthOfTree();
        assertEquals(2, solution.maxDepthBFS(root));
    }
}
