package org.example.miscDSA;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FenWickTreeForPrefixSumTest {

    @Test
    void test_prefixSum_fullRange() {
        FenWickTreeForPrefixSum tree = new FenWickTreeForPrefixSum(new int[]{1,2,3,4,5});
        assertEquals(15, tree.prefixSum(5));
    }

    @Test
    void test_rangeSum_subRange() {
        FenWickTreeForPrefixSum tree = new FenWickTreeForPrefixSum(new int[]{1,2,3,4,5});
        assertEquals(14, tree.rangeSum(2, 5));
    }

    @Test
    void test_rangeSum_afterUpdate() {
        FenWickTreeForPrefixSum tree = new FenWickTreeForPrefixSum(new int[]{1,2,3,4,5});
        tree.update(3, 7);
        assertEquals(22, tree.prefixSum(5));
    }
}
