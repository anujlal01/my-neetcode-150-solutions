package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MergeTwoLinkListTest {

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
    void test_mergeTwoLists_typicalCase() {
        MergeTwoLinkList solution = new MergeTwoLinkList();
        assertArrayEquals(new int[]{1, 1, 2, 3, 4, 4},
                toArray(solution.mergeTwoLists(build(1, 2, 4), build(1, 3, 4))));
    }

    @Test
    void test_mergeTwoLists_oneEmpty() {
        MergeTwoLinkList solution = new MergeTwoLinkList();
        assertArrayEquals(new int[]{1, 2, 3},
                toArray(solution.mergeTwoLists(null, build(1, 2, 3))));
    }

    @Test
    void test_mergeTwoLists_bothEmpty() {
        MergeTwoLinkList solution = new MergeTwoLinkList();
        assertNull(solution.mergeTwoLists(null, null));
    }
}
