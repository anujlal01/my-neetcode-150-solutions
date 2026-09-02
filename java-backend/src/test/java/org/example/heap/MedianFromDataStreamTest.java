package org.example.heap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MedianFromDataStreamTest {

    @Test
    void test_findMedian_evenCount() {
        MedianFromDataStream mf = new MedianFromDataStream();
        mf.addNum(1); mf.addNum(2);
        assertEquals(1.5, mf.findMedian());
    }

    @Test
    void test_findMedian_oddCount() {
        MedianFromDataStream mf = new MedianFromDataStream();
        mf.addNum(1); mf.addNum(2); mf.addNum(3);
        assertEquals(2.0, mf.findMedian());
    }

    @Test
    void test_findMedian_singleElement() {
        MedianFromDataStream mf = new MedianFromDataStream();
        mf.addNum(42);
        assertEquals(42.0, mf.findMedian());
    }
}
