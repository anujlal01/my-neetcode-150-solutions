package org.example.intervals;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MergeIntervalsTest {

    @Test
    void test_merge_basicMerge() {
        int[][] result = MergeIntervals.merge(new int[][]{{1,3},{2,6},{8,10},{15,18}});
        assertArrayEquals(new int[][]{{1,6},{8,10},{15,18}}, result);
    }

    @Test
    void test_merge_touching() {
        int[][] result = MergeIntervals.merge(new int[][]{{1,4},{4,5}});
        assertArrayEquals(new int[][]{{1,5}}, result);
    }

    @Test
    void test_merge_noOverlap() {
        int[][] result = MergeIntervals.merge(new int[][]{{1,2},{3,4},{5,6}});
        assertArrayEquals(new int[][]{{1,2},{3,4},{5,6}}, result);
    }
}
