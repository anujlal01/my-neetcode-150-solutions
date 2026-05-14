package org.example.LinkedList;

/**
 * Given the head of a linked list, reverse the nodes of the list k at a time, and return the modified list.
 * <p>
 * k is a positive integer and is less than or equal to the length of the linked list. If the number of nodes is not a multiple of k then left-out nodes, in the end, should remain as it is.
 * <p>
 * You may not alter the values in the list's nodes, only nodes themselves may be changed.
 * <p>
 * Example 1:
 * <p>
 * Input: head = [1,2,3,4,5], k = 2
 * Output: [2,1,4,3,5]
 * Example 2:
 * <p>
 * Input: head = [1,2,3,4,5], k = 3
 * Output: [3,2,1,4,5]
 */
public class ReversNodesinKGroup {

    /*
    You process the list in chunks of size k:

 1. Check if there are at least k nodes left
        → if not, stop (leave remainder as-is)
2.  Reverse those k nodes
3.  Connect:
        previous group → new head of reversed group
        tail of reversed group → next group

Key pointers
1.  dummy → helps handle head changes cleanly
2.  groupPrev → node before current group
3.  kth → last node of the current group
4.  groupNext → node after the group

Time: O(n) (each node visited once)
Space: O(1) (in-place)

     */


    public ListNode reverseKGroup(ListNode head, int k) {
        if (head == null || k <= 1) return head;

        ListNode dummy = new ListNode(0);
        dummy.next = head;

        ListNode groupBeforeStart = dummy;

        while (true) {

            // Step 1: find kth node
            ListNode kthNode = getKthNode(groupBeforeStart, k);
            if (kthNode == null) break;

            ListNode nextGroupStart = kthNode.next;

            // Step 2: standard reversal (READABLE)
            ListNode current = groupBeforeStart.next;
            ListNode previous = null;

            for (int i = 0; i < k; i++) {
                ListNode nextTemp = current.next;
                current.next = previous;
                previous = current;
                current = nextTemp;
            }

            // Step 3: reconnect explicitly

            ListNode oldGroupHead = groupBeforeStart.next; // becomes tail after reversal
            ListNode newGroupHead = previous;

            groupBeforeStart.next = newGroupHead;   // connect left part → reversed group
            oldGroupHead.next = nextGroupStart;     // connect tail → right part

            // Step 4: move forward
            groupBeforeStart = oldGroupHead;
        }

        return dummy.next;
    }

    private ListNode getKthNode(ListNode start, int k) {
        while (start != null && k > 0) {
            start = start.next;
            k--;
        }
        return start;
    }
}
