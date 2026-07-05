package org.example.miscDSA;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LruCacheTreeTest {

    @Test
    void test_rangeSum_fullRange() {
        SegmentTree tree = new SegmentTree(new int[]{1,2,3,4,5});
        assertEquals(15, tree.rangeSum(0, 4));
    }

    @Test
    void test_rangeSum_subRange() {
        SegmentTree tree = new SegmentTree(new int[]{1,2,3,4,5});
        assertEquals(12, tree.rangeSum(2, 4));
    }

    @Test
    void test_rangeSum_afterUpdate() {
        SegmentTree tree = new SegmentTree(new int[]{1,2,3,4,5});
        tree.update(2, 10);
        assertEquals(19, tree.rangeSum(2, 4));
    }
}
