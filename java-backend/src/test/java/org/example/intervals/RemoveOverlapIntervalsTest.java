package org.example.intervals;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RemoveOverlapIntervalsTest {

    @Test
    void test_eraseOverlapIntervals_oneRemoval() {
        assertEquals(1, RemoveOverlapIntervals.eraseOverlapIntervals(new int[][]{{1,2},{2,3},{3,4},{1,3}}));
    }

    @Test
    void test_eraseOverlapIntervals_noOverlap() {
        assertEquals(0, RemoveOverlapIntervals.eraseOverlapIntervals(new int[][]{{1,2},{3,4},{5,6}}));
    }

    @Test
    void test_eraseOverlapIntervals_twoRemovals() {
        assertEquals(2, RemoveOverlapIntervals.eraseOverlapIntervals(new int[][]{{1,2},{1,2},{1,2}}));
    }
}
