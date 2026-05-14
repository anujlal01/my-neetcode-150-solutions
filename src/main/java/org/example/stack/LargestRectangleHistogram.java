package org.example.stack;

import java.util.Stack;

/**
 * Given an array of integers heights representing the histogram's bar height where
 * the width of each bar is 1, return the area of the largest rectangle in the histogram.
 *
 * Example 1:
 *
 * Input: heights = [2,1,5,6,2,3]
 * Output: 10
 * Explanation: The above is a histogram where width of each bar is 1.
 * The largest rectangle is shown in the red area, which has an area = 10 units.
 * Example 2:
 *
 * Input: heights = [2,4]
 * Output: 4
 */
public class LargestRectangleHistogram {
/*
For each index i:

While stack not empty AND current height < height at stack top:
    pop index
    calculate area using popped height
Push current index

After loop:

Process remaining stack

Index:   0  1  2  3  4  5
Value:   2  1  5  6  2  3

We maintain:
stack → stores indices
stack is increasing by height

i = 0 → height = 2
stack = [0(2)]
i = 1 → height = 1

1 < 2 → pop 0

popped index = 0, height = 2

width = i = 1   (stack empty)
area = 2 × 1 = 2

Now:

stack = []
push 1 → stack = [1(1)]
i = 2 → height = 5
stack = [1(1), 2(5)]
i = 3 → height = 6
stack = [1(1), 2(5), 3(6)]
i = 4 → height = 2

Now we pop until stack is increasing again.

Step 1:

2 < 6 → pop index 3

popped = 3(6)

width = i - prev_smaller_index - 1
      = 4 - 2 - 1 = 1

area = 6 × 1 = 6
Step 2:

2 < 5 → pop index 2

popped = 2(5)

width = 4 - 1 - 1 = 2
area = 5 × 2 = 10 ✅
Stop:

2 ≥ 1 → stop popping

Now push:

stack = [1(1), 4(2)]
i = 5 → height = 3

3 > 2 → push

stack = [1(1), 4(2), 5(3)]
i = 6 (virtual) → height = 0

We use 0 to flush remaining stack.

Step 1:

0 < 3 → pop index 5

popped = 5(3)

width = 6 - 4 - 1 = 1
area = 3 × 1 = 3
Step 2:

0 < 2 → pop index 4

popped = 4(2)

width = 6 - 1 - 1 = 4
area = 2 × 4 = 8
Step 3:

0 < 1 → pop index 1

popped = 1(1)

width = 6   (stack empty)
area = 1 × 6 = 6
✅ Final Answer
max area = 10
🧠 Key Insight (CRITICAL)

For each popped index:

height = heights[popped index]

width =
    if stack empty → i
    else → i - stack.peek() - 1

 */

    public int largestRectangleArea(int[] heights) {
        Stack<Integer> stack = new Stack<>();
        int maxArea = 0;
        int n = heights.length;

        for (int i = 0; i <= n; i++) {
            int currHeight = (i == n) ? 0 : heights[i];

            while (!stack.isEmpty() && currHeight < heights[stack.peek()]) {
                int height = heights[stack.pop()];

                int width = stack.isEmpty() ? i : i - stack.peek() - 1;

                maxArea = Math.max(maxArea, height * width);
            }

            stack.push(i);
        }

        return maxArea;
    }
}
