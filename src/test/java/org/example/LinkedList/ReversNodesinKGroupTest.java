package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReversNodesinKGroupTest {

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
    void test_reverseKGroup_kTwo() {
        ReversNodesinKGroup solution = new ReversNodesinKGroup();
        assertArrayEquals(new int[]{2, 1, 4, 3, 5},
                toArray(solution.reverseKGroup(build(1, 2, 3, 4, 5), 2)));
    }

    @Test
    void test_reverseKGroup_kThree() {
        ReversNodesinKGroup solution = new ReversNodesinKGroup();
        assertArrayEquals(new int[]{3, 2, 1, 4, 5},
                toArray(solution.reverseKGroup(build(1, 2, 3, 4, 5), 3)));
    }

    @Test
    void test_reverseKGroup_kOne() {
        ReversNodesinKGroup solution = new ReversNodesinKGroup();
        assertArrayEquals(new int[]{1, 2, 3},
                toArray(solution.reverseKGroup(build(1, 2, 3), 1)));
    }
}
