package org.example.tree.traversal;

import org.example.tree.TreeNode;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PostOrderTest {

    @Test
    void test_postorderRecursion_typicalTree() {
        PostOrder solution = new PostOrder();
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2); root.right = new TreeNode(3);
        root.left.left = new TreeNode(4); root.left.right = new TreeNode(5);
        root.right.right = new TreeNode(6);
        assertEquals(List.of(4, 5, 2, 6, 3, 1), solution.postorderRecursion(root));
    }

    @Test
    void test_postorder_iterative() {
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2); root.right = new TreeNode(3);
        assertEquals(List.of(2, 3, 1), PostOrder.postorder(root));
    }

    @Test
    void test_postorder_nullRoot() {
        PostOrder solution = new PostOrder();
        assertTrue(solution.postorderRecursion(null).isEmpty());
    }
}
