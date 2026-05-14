package org.example.heap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class kthlargestElementInaStreamTest {

    @Test
    void test_add_returnsKthLargest() {
        kthlargestElementInaStream kth = new kthlargestElementInaStream(3, new int[]{4, 5, 8, 2});
        assertEquals(4, kth.add(3));
        assertEquals(5, kth.add(5));
        assertEquals(5, kth.add(10));
    }

    @Test
    void test_add_singleElementStream() {
        kthlargestElementInaStream kth = new kthlargestElementInaStream(1, new int[]{});
        assertEquals(5, kth.add(5));
        assertEquals(10, kth.add(10));
    }

    @Test
    void test_add_continuesCorrectly() {
        kthlargestElementInaStream kth = new kthlargestElementInaStream(3, new int[]{4, 5, 8, 2});
        kth.add(3); kth.add(5); kth.add(10);
        assertEquals(8, kth.add(9));
        assertEquals(8, kth.add(4));
    }
}
