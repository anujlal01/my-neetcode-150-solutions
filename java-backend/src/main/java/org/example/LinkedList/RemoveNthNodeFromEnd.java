package org.example.LinkedList;

/**
 * Given the head of a linked list, remove the nth node from the end of the list and return its head.
 * <p>
 * Example 1:
 * <p>
 * Input: head = [1,2,3,4,5], n = 2
 * Output: [1,2,3,5]
 * Example 2:
 * <p>
 * Input: head = [1], n = 1
 * Output: []
 * Example 3:
 * <p>
 * Input: head = [1,2], n = 1
 * Output: [1]
 * Constraints:
 *
 *
 */
public class RemoveNthNodeFromEnd {

    /**
     * Create a gap of n nodes between two pointers:
     * <p>
     * dummy → 1 → 2 → 3 → 4 → 5
     * ↑
     * slow
     * <p>
     * (dummy) fast moves n+1 steps ahead
     * <p>
     * Then move both until fast hits null.
     * Now slow is right before the node to delete.
     * <p>
     * <p>
     * Create dummy → points to head
     * Move fast pointer n+1 steps ahead
     * Move slow and fast together
     * When fast == null, delete node next to slow:
     * <p>
     * example
     * List (size = 12):
     * 1 → 2 → 3 → 4 → 5 → 6 → 7 → 8 → 9 → 10 → 11 → 12
     * n = 5
     * 🎯 Which node should be deleted?
     * Count from the end:
     * 12 (1st)
     * 11 (2nd)
     * 10 (3rd)
     * 9  (4th)
     * 8  (5th)  ← DELETE THIS
     * <p>
     * So target = node with value 8
     * 🔁 Step 1: Initialize
     * dummy → 1 → 2 → ... → 12
     * ↑
     * slow, fast
     * Step 2: Move fast n+1 = 6 steps
     * <p>
     * Let’s count:
     * <p>
     * Step 0: dummy
     * Step 1: 1
     * Step 2: 2
     * Step 3: 3
     * Step 4: 4
     * Step 5: 5
     * Step 6: 6
     * <p>
     * So now:
     * <p>
     * slow → dummy
     * fast → 6
     * <p>
     * Distance between them = 6 nodes
     * <p>
     * 🔁 Step 3: Move both until fast hits null
     * <p>
     * We move together:
     * <p>
     * Iteration 1
     * slow → 1
     * fast → 7
     * Iteration 2
     * slow → 2
     * fast → 8
     * Iteration 3
     * slow → 3
     * fast → 9
     * Iteration 4
     * slow → 4
     * fast → 10
     * Iteration 5
     * slow → 5
     * fast → 11
     * Iteration 6
     * slow → 6
     * fast → 12
     * Iteration 7
     * slow → 7
     * fast → null  ← stop
     * 🎯 Where is slow now?
     * slow → 7
     * Which is:
     * <p>
     * just BEFORE node 8
     * ✂️ Step 4: Delete
     * slow.next = slow.next.next;
     * <p>
     * So:
     * <p>
     * 7 → 8 → 9   becomes   7 → 9
     * ✅ Final result
     * 1 → 2 → 3 → 4 → 5 → 6 → 7 → 9 → 10 → 11 → 12
     */


    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    /*we require dummy becasue
        We start with:
        dummy → head
        So even if we delete the head:
        dummy → 1 → 2 → 3
        ↑ slow

        We never lose a “previous node”.
        Otherise we require some other special logic to trck previous
         */
    public static ListNode removeNthFromEnd(ListNode head, int n) {

        // -------------------------
        // 1. INVALID CASE: n <= 0
        // -------------------------
        if (n <= 0 || head == null) return head;

        ListNode dummy = new ListNode(0);
        dummy.next = head;

        ListNode fast = dummy;
        ListNode slow = dummy;

        // -------------------------
        // 2. Move fast n steps
        // -------------------------
        for (int i = 0; i < n; i++) {
            fast = fast.next;

            // -------------------------
            // 3. INVALID CASE: n > length
            // -------------------------
            if (fast == null) {
                return head; // nothing removed
            }
        }

        // -------------------------
        // 4. Move both pointers
        // -------------------------
        while (fast.next != null) {
            fast = fast.next;
            slow = slow.next;
        }

        // -------------------------
        // 5. Delete node
        // -------------------------
        slow.next = slow.next.next;

        return dummy.next;
    }


    public static ListNode build(int[] arr) {
        ListNode dummy = new ListNode(0);
        ListNode curr = dummy;

        for (int n : arr) {
            curr.next = new ListNode(n);
            curr = curr.next;
        }
        return dummy.next;
    }

    public static void print(ListNode head) {
        while (head != null) {
            System.out.print(head.val + " → ");
            head = head.next;
        }
        System.out.println("null");
    }

    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 4, 5};
        ListNode head = build(arr);

        System.out.print("Original: ");
        print(head);

        head = removeNthFromEnd(head, 2);

        System.out.print("After Removal: ");
        print(head);
    }
}


