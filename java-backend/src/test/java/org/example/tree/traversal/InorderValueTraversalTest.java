package org.example.tree.traversal;

import org.example.tree.TreeNode;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class InorderValueTraversalTest {

    @Test
    void test_inorderList_typicalBST() {
        InorderValueTraversal solution = new InorderValueTraversal();
        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2); root.right = new TreeNode(5);
        root.left.left = new TreeNode(1); root.left.right = new TreeNode(3);
        assertEquals(List.of(1, 2, 3, 4, 5), solution.inorderList(root));
    }

    @Test
    void test_inorderList_nullRoot() {
        InorderValueTraversal solution = new InorderValueTraversal();
        assertTrue(solution.inorderList(null).isEmpty());
    }

    @Test
    void test_inorderDFS_typicalBST() {
        InorderValueTraversal solution = new InorderValueTraversal();
        TreeNode root = new TreeNode(4);
        root.left = new TreeNode(2); root.right = new TreeNode(5);
        assertEquals(List.of(2, 4, 5), solution.inorderDFS(root));
    }
}
