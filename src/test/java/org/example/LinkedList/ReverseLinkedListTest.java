package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReverseLinkedListTest {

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
    void test_reverseIterative_fiveElements() {
        ListNode head = ReverseLinkedList.buildList(new int[]{1, 2, 3, 4, 5});
        assertArrayEquals(new int[]{5, 4, 3, 2, 1}, toArray(ReverseLinkedList.reverseIterative(head)));
    }

    @Test
    void test_reverseRecursive_fiveElements() {
        ListNode head = ReverseLinkedList.buildList(new int[]{1, 2, 3, 4, 5});
        assertArrayEquals(new int[]{5, 4, 3, 2, 1}, toArray(ReverseLinkedList.reverseRecursive(head)));
    }

    @Test
    void test_reverseIterative_singleElement() {
        ListNode head = new ListNode(42);
        assertArrayEquals(new int[]{42}, toArray(ReverseLinkedList.reverseIterative(head)));
    }
}
