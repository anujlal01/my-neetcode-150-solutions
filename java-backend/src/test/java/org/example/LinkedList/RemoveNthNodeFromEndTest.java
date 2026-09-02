package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RemoveNthNodeFromEndTest {

    private int[] toArray(RemoveNthNodeFromEnd.ListNode head) {
        int count = 0;
        RemoveNthNodeFromEnd.ListNode curr = head;
        while (curr != null) { count++; curr = curr.next; }
        int[] arr = new int[count];
        curr = head;
        for (int i = 0; i < count; i++) { arr[i] = curr.val; curr = curr.next; }
        return arr;
    }

    @Test
    void test_removeNthFromEnd_middleElement() {
        RemoveNthNodeFromEnd.ListNode head = RemoveNthNodeFromEnd.build(new int[]{1, 2, 3, 4, 5});
        assertArrayEquals(new int[]{1, 2, 3, 5}, toArray(RemoveNthNodeFromEnd.removeNthFromEnd(head, 2)));
    }

    @Test
    void test_removeNthFromEnd_headElement() {
        RemoveNthNodeFromEnd.ListNode head = RemoveNthNodeFromEnd.build(new int[]{1, 2});
        assertArrayEquals(new int[]{2}, toArray(RemoveNthNodeFromEnd.removeNthFromEnd(head, 2)));
    }

    @Test
    void test_removeNthFromEnd_singleNode() {
        RemoveNthNodeFromEnd.ListNode head = RemoveNthNodeFromEnd.build(new int[]{1});
        assertNull(RemoveNthNodeFromEnd.removeNthFromEnd(head, 1));
    }
}
