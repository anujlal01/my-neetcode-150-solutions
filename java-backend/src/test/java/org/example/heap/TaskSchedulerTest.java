package org.example.heap;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskSchedulerTest {

    @Test
    void test_leastInterval_withCooldown() {
        TaskScheduler solution = new TaskScheduler();
        assertEquals(8, solution.leastInterval(new char[]{'A', 'A', 'A', 'B', 'B', 'B'}, 2));
    }

    @Test
    void test_leastInterval_zeroCooldown() {
        TaskScheduler solution = new TaskScheduler();
        assertEquals(6, solution.leastInterval(new char[]{'A', 'A', 'A', 'B', 'B', 'B'}, 0));
    }

    @Test
    void test_leastInterval_manyDistinct() {
        TaskScheduler solution = new TaskScheduler();
        assertEquals(16, solution.leastInterval(
                new char[]{'A', 'A', 'A', 'A', 'A', 'A', 'B', 'C', 'D', 'E', 'F', 'G'}, 2));
    }
}
