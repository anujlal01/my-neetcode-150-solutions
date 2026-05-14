package org.example.slidingwindow;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * You are given an array of integers nums, there is a sliding window of size k
 * which is moving from the very left of the array to the very right.
 * You can only see the k numbers in the window.
 * Each time the sliding window moves right by one position, Return the max of sliding window.
 *
 * Example 1:
 *
 * Input: nums = [1,3,-1,-3,5,3,6,7], k = 3
 * Output: [3,3,5,5,6,7]
 * Explanation:
 * Window position                Max
 * ---------------               -----
 * [1  3  -1] -3  5  3  6  7       3
 *  1 [3  -1  -3] 5  3  6  7       3
 *  1  3 [-1  -3  5] 3  6  7       5
 *  1  3  -1 [-3  5  3] 6  7       5
 *  1  3  -1  -3 [5  3  6] 7       6
 *  1  3  -1  -3  5 [3  6  7]      7
 *
 *
 */
public class SlidingWindowMaximum {
    /*
    wo strict rules:
✅ Rule 1 — Remove out-of-window elements

If an index is outside the current window, remove it from the front.

index < i - k + 1  → remove
✅ Rule 2 — Maintain decreasing order

Before inserting a new element:

while last element < current element → remove it

👉 Why?
Because a smaller number can never become max again once a bigger number comes after it.

✅ Rule 3 — Front is always max
nums[dq.front()] = max of current window

Table Legend
dq stores indices

Front = current max

Remove out-of-window
Remove smaller (maintain decreasing)
Add current
Record max

Full Step-by-Step Table
i	nums[i]	Remove Out-of-Window	Remove Smaller (from back)	dq after insert	        Window	    Max
0	1	     —	                     —	                        [0(1)]	                 —	        —
1	3	     —	                     remove 0(1)	            [1(3)]	                 —	        —
2	-1	     —	                     none	                    [1(3), 2(-1)]	        [1,3,-1]	3
3	-3	    none (1 in range)	     none	                    [1(3), 2(-1), 3(-3)]	[3,-1,-3]	3
4	5	    remove 1(3)	             remove 3(-3), 2(-1)	    [4(5)]	                [-1,-3,5]	5
5	3	    none	                 none (5 > 3)	            [4(5), 5(3)]	        [-3,5,3]	5
6	6	    none	                 remove 5(3), 4(5)	        [6(6)]	                [5,3,6]	    6
7	7	    none	                 remove 6(6)	            [7(7)]	                [3,6,7]	    7
Output
[3,3,5,5,6,7]
🔑 How to Read This Table (Important)
Focus on one row, e.g. i = 4 (value = 5)

Before step:

dq = [1(3), 2(-1), 3(-3)]

🔥 Key Pattern You Should Internalize

At every index i:

1. Kick out old indices (left side of window)
2. Kick out smaller values (they are useless)
3. Add current index
4. Front = answer
Why This Works (one-line intuition)

The deque always holds only candidates that could be max in future windows

If you want next step:
I can convert this into a clean reusable template you can memorize for interviews, or give you a hard var

dq.offerLast(x);   // add to back
dq.offerFirst(x);  // add to front
Remove
dq.pollFirst();    // remove from front
dq.pollLast();     // remove from back
Peek (read without removing)
dq.peekFirst();    // front element
dq.peekLast();     // back element
     */

    public int[] maxSlidingWindow(int[] nums, int k) {
        Deque<Integer> dq = new ArrayDeque<>();
        int[] result = new int[nums.length - k + 1];
        int idx = 0;

        for (int i = 0; i < nums.length; i++) {

            //it removes indices that are outside the current sliding window.
            //means the index at the front is too far left (no longer in [i-k+1, i]),
            if (!dq.isEmpty() && dq.peekFirst() < i - k + 1) {
                //remove from first
                dq.pollFirst();
            }

            // Maintain decreasing order
            /*
            While the last element in the deque is smaller than the current value, remove it—because
            it can never be the maximum in this or any future window that includes the current element.
            After removing all smaller elements, the deque’s values
            from front → back are non-increasing. When you then append i,
            you guarantee:nums[dq[0]] ≥ nums[dq[1]] ≥ ... ≥ nums[dq[last]]
            The front always holds the index of the maximum for the current window, and
            you never keep useless (dominated) elements.
             */
            while (!dq.isEmpty() && nums[dq.peekLast()] < nums[i]) {
                dq.pollLast();
            }
            //now add at the last
            dq.offerLast(i);

            // Record result
            //Start recording results only when the window size reaches k,
            // and take the max from the front of deque.
            //every time you slide right you need to get that except in the beging wheb you are inserting and
            //window size not reached.
            if (i >= k - 1) {
                result[idx++] = nums[dq.peekFirst()];
            }
        }

        return result;
    }
}
