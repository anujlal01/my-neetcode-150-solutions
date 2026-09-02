package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MergeKSortedListNoHeapTest {

    private ListNode build(int... vals) {
        ListNode dummy = new ListNode(0), curr = dummy;
        for (int v : vals) { curr.next = new ListNode(v); curr = curr.next; }
        return dummy.next;
    }

    private int[] toArray(ListNode head) {
        int count = 0;
        ListNode curr = head;
        while (curr != null) { count++; curr = curr.next; }
        int[] arr = new int[count];
        curr = head;
        for (int i = 0; i < count; i++) { arr[i] = curr.val; curr = curr.next; }
        return arr;
    }

    @Test
    void test_mergeKLists_threeLists() {
        MergeKSortedListNoHeap solution = new MergeKSortedListNoHeap();
        ListNode[] lists = {build(1, 4, 5), build(1, 3, 4), build(2, 6)};
        assertArrayEquals(new int[]{1, 1, 2, 3, 4, 4, 5, 6}, toArray(solution.mergeKLists(lists)));
    }

    @Test
    void test_mergeKLists_emptyArray() {
        MergeKSortedListNoHeap solution = new MergeKSortedListNoHeap();
        assertNull(solution.mergeKLists(new ListNode[]{}));
    }

    @Test
    void test_mergeKLists_singleList() {
        MergeKSortedListNoHeap solution = new MergeKSortedListNoHeap();
        assertArrayEquals(new int[]{1, 2, 3}, toArray(solution.mergeKLists(new ListNode[]{build(1, 2, 3)})));
    }
}
