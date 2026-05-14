package org.example.tree.traversal;

import org.example.tree.TreeNode;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BinaryTreevLevelOrderTreversalTest {

    @Test
    void test_levelOrder_threeLevel() {
        BinaryTreevLevelOrderTreversal solution = new BinaryTreevLevelOrderTreversal();
        TreeNode root = new TreeNode(3);
        root.left = new TreeNode(9);
        root.right = new TreeNode(20);
        root.right.left = new TreeNode(15); root.right.right = new TreeNode(7);
        assertEquals(List.of(List.of(3), List.of(9, 20), List.of(15, 7)), solution.levelOrder(root));
    }

    @Test
    void test_levelOrder_nullRoot() {
        BinaryTreevLevelOrderTreversal solution = new BinaryTreevLevelOrderTreversal();
        assertTrue(solution.levelOrder(null).isEmpty());
    }

    @Test
    void test_levelOrder_singleNode() {
        BinaryTreevLevelOrderTreversal solution = new BinaryTreevLevelOrderTreversal();
        assertEquals(List.of(List.of(1)), solution.levelOrder(new TreeNode(1)));
    }
}
