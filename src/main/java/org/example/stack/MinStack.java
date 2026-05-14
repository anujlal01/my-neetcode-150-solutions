package org.example.stack;

import java.util.ArrayList;
import java.util.List;

/*
Design a stack that supports push, pop, top, and retrieving the minimum element in constant time.

Implement the MinStack class:

MinStack() initializes the stack object.
void push(int val) pushes the element val onto the stack.
void pop() removes the element on the top of the stack.
int top() gets the top element of the stack.
int getMin() retrieves the minimum element in the stack.
 */
public class MinStack {
/*
very important
A Min Stack does NOT remove the lowest value automatically.

It only removes the top element (LIFO order) like a normal stack.

The “min” part is just something it can report in O(1), not something it deletes.
it means “stack that can tell you the minimum at any time in O(1)”
 */

    //what we store is pair value and current min

    List<int[]> list;

    public MinStack() {
        list = new ArrayList<>();
    }


    public void push(int val) {
        int min = list.isEmpty() ? val : Math.min(val, list.get(list.size() - 1)[1]);
        list.add(new int[]{val, min});
    }


    public void pop() {
        list.remove(list.size() - 1);
    }

    public int top() {
        return list.get(list.size() - 1)[0];
    }

    public int getMin() {
        return list.get(list.size() - 1)[1];
    }
}

