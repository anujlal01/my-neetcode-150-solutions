package org.example.tree;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class InvertBinaryTreeTest {

    @Test
    void test_invertTree_fullTree() {
        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2); root.right = new TreeNode(7);
        root.left.left = new TreeNode(1); root.left.right = new TreeNode(3);
        root.right.left = new TreeNode(6); root.right.right = new TreeNode(9);
        InvertBinaryTree.invertTreeRecursiveDFS(root);
        assertEquals(List.of(4, 7, 2, 9, 6, 3, 1), InvertBinaryTree.levelOrder(root));
    }

    @Test
    void test_invertTree_nullRoot() {
        assertNull(InvertBinaryTree.invertTreeRecursiveDFS(null));
    }

    @Test
    void test_invertTree_twoNodes() {
        TreeNode root = new TreeNode(2);
        root.left = new TreeNode(1); root.right = new TreeNode(3);
        InvertBinaryTree.invertTreeBFSwithQueue(root);
        assertEquals(List.of(2, 3, 1), InvertBinaryTree.levelOrder(root));
    }
}
