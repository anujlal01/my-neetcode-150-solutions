package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PartitionEqualSubsetSumTest {

    @Test
    void test_canPartition_possible() {
        int[][] result = PartitionEqualSubsetSum.canPartition(new int[]{1,5,11,5});
        assertNotNull(result);
    }

    @Test
    void test_canPartition_impossible() {
        int[][] result = PartitionEqualSubsetSum.canPartition(new int[]{1,2,3,5});
        assertNull(result);
    }

    @Test
    void test_canPartition_twoEqual() {
        int[][] result = PartitionEqualSubsetSum.canPartition(new int[]{3,3});
        assertNotNull(result);
    }
}
