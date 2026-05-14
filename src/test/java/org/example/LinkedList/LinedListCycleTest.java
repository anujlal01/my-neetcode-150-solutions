package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LinedListCycleTest {

    @Test
    void test_hasCycle_withCycle() {
        LinedListCycle solution = new LinedListCycle();
        ListNode n1 = new ListNode(3);
        ListNode n2 = new ListNode(2);
        ListNode n3 = new ListNode(0);
        ListNode n4 = new ListNode(-4);
        n1.next = n2; n2.next = n3; n3.next = n4; n4.next = n2; // cycle at n2
        assertTrue(solution.hasCycle(n1));
    }

    @Test
    void test_hasCycle_noCycle() {
        LinedListCycle solution = new LinedListCycle();
        ListNode n1 = new ListNode(1);
        n1.next = new ListNode(2);
        assertFalse(solution.hasCycle(n1));
    }

    @Test
    void test_hasCycle_nullHead() {
        LinedListCycle solution = new LinedListCycle();
        assertFalse(solution.hasCycle(null));
    }
}
