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
public class SerializeAndDeserializeBinaryTree {

    /**
     * You must preserve both values and null structure, otherwise reconstruction is impossible.
     Use preorder traversal (Root → Left → Right) and explicitly record null.

     Example:

     1
     / \
     2   3
     /
     4
     Serialized:
     1,2,null,null,3,4,null,null,null

     ALgo:
     If node is null → append "null"
     Else:
     append value
     recurse left
     recurse right
     */

    // --- SERIALIZE ---


    public String serialize(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        dfsSerialize(root, sb);
        return sb.toString();
    }

    private void dfsSerialize(TreeNode node, StringBuilder sb) {
        if (node == null) {
            sb.append("null,");
            return;
        }

        sb.append(node.val).append(",");
        dfsSerialize(node.left, sb);
        dfsSerialize(node.right, sb);
    }

    //Desirailize
    /*
    1,2,null,null,3,4,null,null,null

    Think of this as a stream of tokens:

    queue= [1 | 2 | null | null | 3 | 4 | null | null | null]
    we use LIFO.  so 1 will come out first
     */

    public TreeNode deserialize(String data) {
        String[] tokens = data.split(",");
        Queue<String> queue = new LinkedList<>(Arrays.asList(tokens));
        return dfsDeserialize(queue);
    }

    private TreeNode dfsDeserialize(Queue<String> queue) {
        String val = queue.poll();

        if (val.equals("null")) return null;

        TreeNode node = new TreeNode(Integer.parseInt(val));
        node.left = dfsDeserialize(queue);
        node.right = dfsDeserialize(queue);

        return node;
    }






}
