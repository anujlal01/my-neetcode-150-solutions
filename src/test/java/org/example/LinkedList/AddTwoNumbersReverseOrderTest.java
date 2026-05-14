package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AddTwoNumbersReverseOrderTest {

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
    void test_addTwoNumbers_basicCase() {
        // 342 + 465 = 807
        ListNode l1 = AddTwoNumbersReverseOrder.buildList(new int[]{2, 4, 3});
        ListNode l2 = AddTwoNumbersReverseOrder.buildList(new int[]{5, 6, 4});
        assertArrayEquals(new int[]{7, 0, 8}, toArray(AddTwoNumbersReverseOrder.addTwoNumbers(l1, l2)));
    }

    @Test
    void test_addTwoNumbers_zeros() {
        ListNode l1 = AddTwoNumbersReverseOrder.buildList(new int[]{0});
        ListNode l2 = AddTwoNumbersReverseOrder.buildList(new int[]{0});
        assertArrayEquals(new int[]{0}, toArray(AddTwoNumbersReverseOrder.addTwoNumbers(l1, l2)));
    }

    @Test
    void test_addTwoNumbers_differentLengths() {
        // 9999999 + 9999 = 10009998 → [8,9,9,9,0,0,0,1]
        ListNode l1 = AddTwoNumbersReverseOrder.buildList(new int[]{9, 9, 9, 9, 9, 9, 9});
        ListNode l2 = AddTwoNumbersReverseOrder.buildList(new int[]{9, 9, 9, 9});
        assertArrayEquals(new int[]{8, 9, 9, 9, 0, 0, 0, 1}, toArray(AddTwoNumbersReverseOrder.addTwoNumbers(l1, l2)));
    }
}
