package org.example.stack;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MinStackTest {

    @Test
    void test_minStack_basicOperations() {
        MinStack stack = new MinStack();
        stack.push(-2);
        stack.push(0);
        stack.push(-3);
        assertEquals(-3, stack.getMin());
        stack.pop();
        assertEquals(0, stack.top());
        assertEquals(-2, stack.getMin());
    }

    @Test
    void test_minStack_singleElement() {
        MinStack stack = new MinStack();
        stack.push(5);
        assertEquals(5, stack.top());
        assertEquals(5, stack.getMin());
    }

    @Test
    void test_minStack_minUpdatesOnPush() {
        MinStack stack = new MinStack();
        stack.push(3);
        stack.push(1);
        stack.push(2);
        assertEquals(1, stack.getMin());
        stack.pop();
        assertEquals(1, stack.getMin());
    }
}
