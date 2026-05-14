package org.example.intervals;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InsertIntervalTest {

    @Test
    void test_insert_basicMerge() {
        int[][] result = InsertInterval.insert(new int[][]{{1,3},{6,9}}, new int[]{2,5});
        assertArrayEquals(new int[][]{{1,5},{6,9}}, result);
    }

    @Test
    void test_insert_multiOverlap() {
        int[][] result = InsertInterval.insert(
            new int[][]{{1,2},{3,5},{6,7},{8,10},{12,16}}, new int[]{4,8});
        assertArrayEquals(new int[][]{{1,2},{3,10},{12,16}}, result);
    }

    @Test
    void test_insert_noOverlap() {
        int[][] result = InsertInterval.insert(new int[][]{{1,3},{6,9}}, new int[]{10,12});
        assertArrayEquals(new int[][]{{1,3},{6,9},{10,12}}, result);
    }
}
