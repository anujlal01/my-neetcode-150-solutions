package org.example.LinkedList;

import java.util.PriorityQueue;

/**
 * You are given an array of k linked-lists lists, each linked-list is sorted in ascending order.
 *
 * Merge all the linked-lists into one sorted linked-list and return it.
 *
 * Example 1:
 *
 * Input: lists = [[1,4,5],[1,3,4],[2,6]]
 * Output: [1,1,2,3,4,4,5,6]
 * Explanation: The linked-lists are:
 * [
 *   1->4->5,
 *   1->3->4,
 *   2->6
 * ]
 * merging them into one sorted list:
 * 1->1->2->3->4->4->5->6
 */
public class MergeKSortedListWithMinHeap {
    /**
     * Each list is already sorted.
     * The smallest element overall must be among the heads of the k lists.
     * Use a min heap to always extract the smallest current node.
     * Algorithm
     * Push the head of each non-empty list into a min heap.
     * Create a dummy node for the result.
     * While heap is not empty:
     * Extract the smallest node
     * Append it to result
     * If that node has a next → push it into heap
     * Return dummy.next
     *
     * Time: O(N log k)
     * (N = total nodes, k = number of lists)
     * Space: O(k) (heap)
     *
     */

    class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
            this.next = null;
        }
    }

    public class MergeKLists {

        public ListNode mergeKLists(ListNode[] lists) {
            if (lists == null || lists.length == 0) return null;

            PriorityQueue<ListNode> minHeap =
                    new PriorityQueue<>((a, b) -> a.val - b.val);

            // Step 1: Add all heads
            for (ListNode head : lists) {
                if (head != null) {
                    minHeap.offer(head);
                }
            }

            // Step 2: Dummy node
            ListNode dummy = new ListNode(0);
            ListNode curr = dummy;

            // Step 3: Process heap
            while (!minHeap.isEmpty()) {
                ListNode node = minHeap.poll();
                curr.next = node;
                curr = curr.next;

                if (node.next != null) {
                    minHeap.offer(node.next);
                }
            }

            return dummy.next;
        }
    }
}
