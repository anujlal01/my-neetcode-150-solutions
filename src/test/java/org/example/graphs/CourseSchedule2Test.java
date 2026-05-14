package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CourseSchedule2Test {

    @Test
    void test_findOrder_basicOrder() {
        int[] result = new CourseSchedule2().findOrder(2, new int[][]{{1,0}});
        assertArrayEquals(new int[]{0,1}, result);
    }

    @Test
    void test_findOrder_cycle() {
        int[] result = new CourseSchedule2().findOrder(2, new int[][]{{1,0},{0,1}});
        assertArrayEquals(new int[]{}, result);
    }

    @Test
    void test_findOrder_noPrereqs() {
        int[] result = new CourseSchedule2().findOrder(1, new int[][]{});
        assertArrayEquals(new int[]{0}, result);
    }
}
