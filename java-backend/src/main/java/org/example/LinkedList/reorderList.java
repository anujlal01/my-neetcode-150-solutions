package org.example.LinkedList;

/**
 * You are given the head of a singly linked-list. The list can be represented as:
 * <p>
 * L0 → L1 → … → Ln - 1 → Ln Reorder the list to be on the following form:
 * <p>
 * L0 → Ln → L1 → Ln - 1 → L2 → Ln - 2 → … You may not modify the values in the list's nodes. Only nodes themselves may be changed.
 * <p>
 * Example 1:
 * <p>
 * Input: head = [1,2,3,4]
 * Output: [1,4,2,3]
 * Example 2:
 * <p>
 * Input: head = [1,2,3,4,5]
 * Output: [1,5,2,4,3]
 */
public class reorderList {
    /**
     * For:
     * <p>
     * 1 → 2 → 3 → 4 → 5
     * We do:
     * 1) Find middle
     * 1 → 2 → 3   |   4 → 5
     * 2) Reverse second half
     * 5 → 4
     * 3) Interleave (zip merge)
     * 1 → 5 → 2 → 4 → 3
     * <p>
     * <p>
     * first:   1 → 2 → 3 → null
     * second:  5 → 4 → null
     * <p>
     * We maintain:
     * <p>
     * first → current node in first half
     * second → current node in reversed second half
     * 🔁 Merge Pattern (repeat this template)
     * <p>
     * At every step:
     * <p>
     * t1 = first.next
     * t2 = second.next
     * <p>
     * first.next = second
     * second.next = t1
     * <p>
     * move first = t1
     * move second = t2
     */


    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    public static void reorderList(ListNode head) {
        if (head == null || head.next == null) return;

        // 1) Find middle (slow/fast)
        ListNode slow = head, fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        // Split into two lists
        ListNode second = slow.next;
        slow.next = null;   // IMPORTANT: break the list

        // 2) Reverse second half
        second = reverse(second);

        // 3) Merge alternately
        ListNode first = head;
        while (second != null) {
            ListNode t1 = first.next;
            ListNode t2 = second.next;

            first.next = second;
            second.next = t1;

            first = t1;
            second = t2;
        }
    }

    private static ListNode reverse(ListNode head) {
        ListNode prev = null, curr = head;
        while (curr != null) {
            ListNode next = curr.next;
            curr.next = prev;
            prev = curr;
            curr = next;
        }
        return prev;
    }

    // Helpers for testing
    public static ListNode build(int[] a) {
        ListNode d = new ListNode(0), c = d;
        for (int v : a) {
            c.next = new ListNode(v);
            c = c.next;
        }
        return d.next;
    }

    public static void print(ListNode h) {
        while (h != null) {
            System.out.print(h.val + " → ");
            h = h.next;
        }
        System.out.println("null");
    }

    public static void main(String[] args) {
        ListNode h1 = build(new int[]{1, 2, 3, 4});
        reorderList(h1);
        print(h1); // 1 → 4 → 2 → 3 → null

        ListNode h2 = build(new int[]{1, 2, 3, 4, 5});
        reorderList(h2);
        print(h2); // 1 → 5 → 2 → 4 → 3 → null
    }
}

