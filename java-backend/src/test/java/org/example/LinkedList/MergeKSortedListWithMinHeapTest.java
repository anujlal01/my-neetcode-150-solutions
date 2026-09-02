package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MergeKSortedListWithMinHeapTest {

    private MergeKSortedListWithMinHeap.ListNode build(MergeKSortedListWithMinHeap outer, int... vals) {
        MergeKSortedListWithMinHeap.ListNode dummy = outer.new ListNode(0);
        MergeKSortedListWithMinHeap.ListNode curr = dummy;
        for (int v : vals) { curr.next = outer.new ListNode(v); curr = curr.next; }
        return dummy.next;
    }

    private int[] toArray(MergeKSortedListWithMinHeap.ListNode head) {
        int count = 0;
        MergeKSortedListWithMinHeap.ListNode curr = head;
        while (curr != null) { count++; curr = curr.next; }
        int[] arr = new int[count];
        curr = head;
        for (int i = 0; i < count; i++) { arr[i] = curr.val; curr = curr.next; }
        return arr;
    }

    @Test
    @SuppressWarnings("unchecked")
    void test_mergeKLists_threeLists() {
        MergeKSortedListWithMinHeap outer = new MergeKSortedListWithMinHeap();
        MergeKSortedListWithMinHeap.MergeKLists solution = outer.new MergeKLists();
        MergeKSortedListWithMinHeap.ListNode[] lists = new MergeKSortedListWithMinHeap.ListNode[]{
            build(outer, 1, 4, 5), build(outer, 1, 3, 4), build(outer, 2, 6)
        };
        assertArrayEquals(new int[]{1, 1, 2, 3, 4, 4, 5, 6}, toArray(solution.mergeKLists(lists)));
    }

    @Test
    void test_mergeKLists_emptyInput() {
        MergeKSortedListWithMinHeap outer = new MergeKSortedListWithMinHeap();
        MergeKSortedListWithMinHeap.MergeKLists solution = outer.new MergeKLists();
        assertNull(solution.mergeKLists(new MergeKSortedListWithMinHeap.ListNode[]{}));
    }

    @Test
    void test_mergeKLists_singleList() {
        MergeKSortedListWithMinHeap outer = new MergeKSortedListWithMinHeap();
        MergeKSortedListWithMinHeap.MergeKLists solution = outer.new MergeKLists();
        MergeKSortedListWithMinHeap.ListNode[] lists = new MergeKSortedListWithMinHeap.ListNode[]{build(outer, 1, 2, 3)};
        assertArrayEquals(new int[]{1, 2, 3}, toArray(solution.mergeKLists(lists)));
    }
}
