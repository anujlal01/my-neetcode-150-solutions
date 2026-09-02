package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeepCopyListTest {

    @Test
    void test_copyRandomList_nullInput() {
        DeepCopyList outer = new DeepCopyList();
        assertNull(outer.copyRandomList(null));
    }

    @Test
    void test_copyRandomList_singleNode() {
        DeepCopyList outer = new DeepCopyList();
        DeepCopyList.Node node = outer.new Node(7);
        DeepCopyList.Node copy = outer.copyRandomList(node);
        assertNotNull(copy);
        assertEquals(7, copy.val);
        assertNotSame(node, copy);
    }

    @Test
    void test_copyRandomList_twoNodes() {
        DeepCopyList outer = new DeepCopyList();
        DeepCopyList.Node n1 = outer.new Node(1);
        DeepCopyList.Node n2 = outer.new Node(2);
        n1.next = n2;
        n1.random = n2;
        n2.random = n1;
        DeepCopyList.Node copy = outer.copyRandomList(n1);
        assertEquals(1, copy.val);
        assertEquals(2, copy.next.val);
        assertNotSame(n1, copy);
        assertNotSame(n2, copy.next);
        assertSame(copy.next, copy.random);
    }
}
