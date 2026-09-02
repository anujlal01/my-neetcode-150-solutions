package org.example.tree;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

/*Serialization is the process of converting a data structure or object into a sequence of bits so
that it can be stored in a file or memory buffer, or transmitted across a network connection link to be
reconstructed later in the same or another computer environment.

Design an algorithm to serialize and deserialize a binary tree. There is no restriction on
how your serialization/deserialization algorithm should work. You just need to ensure that a binary
tree can be serialized to a string and this string can be deserialized to the original tree structure.

You must preserve both values and null structure, otherwise reconstruction is impossible.



 */
import java.util.*;

public class SerializeAndDeserializeBinaryTree {

    /**
     * You must preserve both values and null structure, otherwise reconstruction is impossible.
     * Use preorder traversal (Root → Left → Right) and explicitly record null.
     * <p>
     * Example:
     * <p>
     * 1
     * / \
     * 2   3
     * /
     * 4
     * <p>
     * Serialized:
     * 1,2,null,null,3,4,null,null,null
     * <p>
     * ALgo:
     * If node is null → append "null"
     * Else:
     * append value
     * recurse left
     * recurse right
     */

    // --- SERIALIZE ---


    // Marker for null nodes — must be something that can never collide
    // with a real node value. If node values could contain commas or
    // this exact string, you'd need a different delimiter/escaping scheme.
    private static final String NULL_MARKER = "null";
    private static final String DELIMITER = ",";

    /**
     * SERIALIZE
     * ---------
     * Preorder traversal (root, left, right), writing "#" for every null.
     * Recording nulls explicitly is what makes the tree shape recoverable —
     * without them, you can't tell where branches end.
     * <p>
     * Example tree:
     * 1
     * / \
     * 2   3
     * / \
     * 4   5
     * <p>
     * Preorder with nulls:
     * visit 1 -> "1"
     * visit 2 -> "1,2"
     * visit 2.left (null) -> "1,2,null"
     * visit 2.right (null) -> "1,2,null,null"
     * visit 3 -> "1,2,null,null,3"
     * visit 4 -> "1,2,null,null,3,4"
     * visit 4.left/right (null,null) -> "1,2,null,null,3,4,null,null"
     * visit 5 -> "1,2,null,null,3,4,null,null,5"
     * visit 5.left/right (null,null) -> "1,2,null,null,3,4,null,null,5,null,null"
     * <p>
     * Final string: "1,2,null,null,3,4,null,null,5,null,null"
     */
    public String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        serializeHelper(root, sb);
        return sb.toString();
    }

    private void serializeHelper(TreeNode node, StringBuilder sb) {
        if (node == null) {
            sb.append(NULL_MARKER).append(DELIMITER);
            return;
        }
        // write current node's value first (preorder: root before children)
        sb.append(node.val).append(DELIMITER);
        serializeHelper(node.left, sb);
        serializeHelper(node.right, sb);
    }

    /**
     * DESERIALIZE
     * -----------
     * Read tokens in the SAME preorder sequence we wrote them in.
     * A Queue (or an index pointer) works because we only ever need to
     * consume tokens strictly left to right, one at a time, never look back.
     * <p>
     * Example, consuming "1,2,#,#,3,4,#,#,5,#,#":
     * pop "1" -> not null -> create node(1)
     * recurse left:  pop "2" -> not null -> create node(2)
     * recurse left:  pop "#" -> null -> return null   (2.left = null)
     * recurse right: pop "#" -> null -> return null   (2.right = null)
     * recurse right: pop "3" -> not null -> create node(3)
     * recurse left:  pop "4" -> not null -> create node(4)
     * recurse left:  pop "#" -> null
     * recurse right: pop "#" -> null
     * recurse right: pop "5" -> not null -> create node(5)
     * recurse left:  pop "#" -> null
     * recurse right: pop "#" -> null
     * <p>
     * Result: original tree fully reconstructed, shape and values intact.
     */
    public TreeNode deserialize(String data) {
        Queue<String> tokens = new LinkedList<>(Arrays.asList(data.split(DELIMITER)));
        return deserializeHelper(tokens);
    }

    private TreeNode deserializeHelper(Queue<String> tokens) {
        String val = tokens.poll();
        if (val.equals(NULL_MARKER)) {
            return null;
        }
        TreeNode node = new TreeNode(Integer.parseInt(val));
        // preorder: rebuild left subtree first, THEN right subtree
        // (matches the exact order we wrote them in during serialize)
        node.left = deserializeHelper(tokens);
        node.right = deserializeHelper(tokens);
        return node;
    }

    public static void main(String[] args) {
        SerializeAndDeserializeBinaryTree codec = new SerializeAndDeserializeBinaryTree();

        TreeNode root = new TreeNode(1);
        root.left = new TreeNode(2);
        root.right = new TreeNode(3);
        root.right.left = new TreeNode(4);
        root.right.right = new TreeNode(5);

        String serialized = codec.serialize(root);
        System.out.println("Serialized: " + serialized);
        // Serialized: 1,2,#,#,3,4,#,#,5,#,#

        TreeNode deserialized = codec.deserialize(serialized);
        System.out.println("Deserialized root val: " + deserialized.val); // 1
        System.out.println("Deserialized root.right.left val: "
                + deserialized.right.left.val); // 4
    }
}


