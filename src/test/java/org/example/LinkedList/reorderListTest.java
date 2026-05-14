package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class reorderListTest {

    private int[] toArray(reorderList.ListNode head) {
        int count = 0;
        reorderList.ListNode curr = head;
        while (curr != null) { count++; curr = curr.next; }
        int[] arr = new int[count];
        curr = head;
        for (int i = 0; i < count; i++) { arr[i] = curr.val; curr = curr.next; }
        return arr;
    }

    @Test
    void test_reorderList_evenLength() {
        reorderList.ListNode head = reorderList.build(new int[]{1, 2, 3, 4});
        reorderList.reorderList(head);
        assertArrayEquals(new int[]{1, 4, 2, 3}, toArray(head));
    }

    @Test
    void test_reorderList_oddLength() {
        reorderList.ListNode head = reorderList.build(new int[]{1, 2, 3, 4, 5});
        reorderList.reorderList(head);
        assertArrayEquals(new int[]{1, 5, 2, 4, 3}, toArray(head));
    }

    @Test
    void test_reorderList_twoElements() {
        reorderList.ListNode head = reorderList.build(new int[]{1, 2});
        reorderList.reorderList(head);
        assertArrayEquals(new int[]{1, 2}, toArray(head));
    }
}
