package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CourseSchedule1Test {

    @Test
    void test_canFinish_noCycle() {
        assertTrue(new CourseSchedule1().canFinish(2, new int[][]{{1,0}}));
    }

    @Test
    void test_canFinish_cycle() {
        assertFalse(new CourseSchedule1().canFinish(2, new int[][]{{1,0},{0,1}}));
    }

    @Test
    void test_canFinish_noPrereqs() {
        assertTrue(new CourseSchedule1().canFinish(3, new int[][]{}));
    }
}
