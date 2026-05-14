package org.example.tree.traversal;

import org.example.tree.TreeNode;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PreOrderTest {

    @Test
    void test_preorder_typicalTree() {
        PreOrder solution = new PreOrder();
        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2); root.right = new TreeNode(5);
        root.left.left = new TreeNode(1); root.left.right = new TreeNode(3);
        assertEquals(List.of(4, 2, 1, 3, 5), solution.preorder(root));
    }

    @Test
    void test_preorderDFS_typicalTree() {
        PreOrder solution = new PreOrder();
        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2); root.right = new TreeNode(5);
        assertEquals(List.of(4, 2, 5), solution.preorderDFS(root));
    }

    @Test
    void test_preorder_nullRoot() {
        PreOrder solution = new PreOrder();
        assertTrue(solution.preorder(null).isEmpty());
    }
}
