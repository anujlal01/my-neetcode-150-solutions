package org.example.tree;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SerializeAndDeserializeBinaryTreeTest {

    @Test
    void test_serializeDeserialize_basicTree() {
        SerializeAndDeserializeBinaryTree codec = new SerializeAndDeserializeBinaryTree();
        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2); root.right = new TreeNode(3);
        root.right.left = new TreeNode(4); root.right.right = new TreeNode(5);
        TreeNode result = codec.deserialize(codec.serialize(root));
        assertEquals(1, result.val);
        assertEquals(2, result.left.val);
        assertEquals(3, result.right.val);
    }

    @Test
    void test_serializeDeserialize_nullRoot() {
        SerializeAndDeserializeBinaryTree codec = new SerializeAndDeserializeBinaryTree();
        assertNull(codec.deserialize(codec.serialize(null)));
    }

    @Test
    void test_serializeDeserialize_singleNode() {
        SerializeAndDeserializeBinaryTree codec = new SerializeAndDeserializeBinaryTree();
        TreeNode root = new TreeNode(42);
        assertEquals(42, codec.deserialize(codec.serialize(root)).val);
    }
}
