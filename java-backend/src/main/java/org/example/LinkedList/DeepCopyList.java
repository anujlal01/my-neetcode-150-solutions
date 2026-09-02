package org.example.LinkedList;

import java.util.HashMap;
import java.util.Map;

/**
 * A linked list of length n is given such that each node contains an additional random pointer,
 * which could point to any node in the list, or null.
 * <p>
 * Construct a deep copy of the list. The deep copy should consist of exactly n brand new nodes,
 * where each new node has its value set to the value of its corresponding original node.
 * Both the next and random pointer of the new nodes should point to new nodes in the copied list such
 * that the pointers in the original list and copied list represent the same list state.
 * None of the pointers in the new list should point to nodes in the original list.
 * <p>
 * For example, if there are two nodes X and Y in the original list, where X.random --> Y, then
 * for the corresponding two nodes x and y in the copied list, x.random --> y.
 * <p>
 * Return the head of the copied linked list.
 * <p>
 * The linked list is represented in the input/output as a list of n nodes. Each node is represented
 * as a pair of [val, random_index] where:
 * <p>
 * val: an integer representing Node.val
 * random_index: the index of the node (range from 0 to n-1) that the random pointer points to, or null
 * if it does not point to any node.
 * Your code will only be given the head of the original linked list.
 * <p>
 * Example 1:
 * <p>
 * Input: head = [[7,null],[13,0],[11,4],[10,2],[1,0]]
 * Output: [[7,null],[13,0],[11,4],[10,2],[1,0]]
 * Example 2:
 * <p>
 * Input: head = [[1,1],[2,1]]
 * Output: [[1,1],[2,1]]
 * Example 3:
 * <p>
 * Input: head = [[3,null],[3,0],[3,null]]
 * Output: [[3,null],[3,0],[3,null]]
 */
public class DeepCopyList {

    //hashmap base solution
    class Node {
        int val;
        Node next;
        Node random;

        Node(int val) {
            this.val = val;
        }
    }


    /**
     * Original: A → B → C
     * <p>
     * Map:
     * A → A'
     * B → B'
     * C → C'
     * ✅ Step 2: Assign next and random pointers
     * <p>
     * Now we use the map:
     * <p>
     * A'.next   = map(A.next)
     * A'.random = map(A.random)
     */
    public Node copyRandomListHashMapBaseSolution(Node head) {
        if (head == null) return null;

        Map<Node, Node> origToNewNodeMap = new HashMap<>();

        // Step 1: create all nodes
        Node curr = head;
        while (curr != null) {
            origToNewNodeMap.put(curr, new Node(curr.val));
            curr = curr.next;
        }

        // Step 2: assign pointers
        curr = head;
        while (curr != null) {
            Node copy = origToNewNodeMap.get(curr);

            copy.next = origToNewNodeMap.get(curr.next);     // null-safe
            copy.random = origToNewNodeMap.get(curr.random); // null-safe

            curr = curr.next;
        }

        return origToNewNodeMap.get(head);
    }

    //no hasmap
    /*
    Interleave copies

Step1 :For each node curr:
create copy
insert after it
A → B → C
→ A → A' → B → B' → C → C'

Step 2. Set random pointers

For each original node curr:
curr.next.random = (curr.random != null) ? curr.random.next : null

👉 because:
curr.next = copy
curr.random.next = copy of random target

Step 3. Separate lists
Restore original and extract copy:
A → A' → B → B' → C → C'
→ Original: A → B → C
→ Copy:     A' → B' → C'
🧩
Quick Walkthrough

Example:

A.random = null
B.random = A
C.random = B
After Step 1:
A → A' → B → B' → C → C'
After Step 2:
A'.random = null
B'.random = A'
C'.random = B'
After Step 3:
Original: A → B → C
Copy:     A' → B' → C'
🔑
If you remember just one line, it’s this:

copy = original.next
copy.random = original.random.next
     */


    public Node copyRandomList(Node head) {
        if (head == null) return null;

        Node curr = head;

        // 🔹 PASS 1: Interleave copied nodes
        while (curr != null) {
            Node copy = new Node(curr.val);

            copy.next = curr.next;
            curr.next = copy;

            curr = copy.next; // move to next original node
        }

        // 🔹 PASS 2: Assign random pointers
        curr = head;
        while (curr != null) {
            if (curr.random != null) {
                curr.next.random = curr.random.next;
            }
            curr = curr.next.next; // skip copy, go to next original
        }

        // 🔹 PASS 3: Separate the lists
        curr = head;
        Node copyHead = head.next;

        while (curr != null) {
            Node copy = curr.next;

            // restore original list
            curr.next = copy.next;

            // fix copy list
            if (copy.next != null) {
                copy.next = copy.next.next;
            }

            curr = curr.next; // move to next original
        }

        return copyHead;
    }
}


