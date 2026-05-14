package org.example.greedy;
/*
Given an integer array nums, find the contiguous subarray (containing at least one number) which has the largest sum and return its sum.

A subarray is a contiguous part of an array.

Example 1:

Input: nums = [-2,1,-3,4,-1,2,1,-5,4]
Output: 6
Explanation: [4,-1,2,1] has the largest sum = 6.
 */

import java.util.Arrays;


public class maxSubarray {
    /*
    Kadane's AlgorithmThe key insight is: at each position, decide whether to
    extend the existing subarray or start fresh.
    For every element,
    you have two choices:
a. Add it to the current running subarray
b. Start a new subarray from this element (if the previous sum became a liability)
You pick whichever gives a larger value — and continuously track the
global best seen so far.
The Decision RulecurrentSum = max(nums[i], currentSum + nums[i])
maxSum     = max(maxSum, currentSum) If currentSum goes negative, it's dead weight — drop it
and restart from the current element.

Walkthrough: [-2, 1, -3, 4, -1, 2, 1, -5, 4]
i   nums[i]     currentSum (extend vs restart)      maxSum
0   -2          max(-2, -∞+-2) = -2                 -2
1   1           max(1, -2+1) = 1 ✅ restart          1
2   -3          max(-3, 1-3) = -2                    1
3   4           max(4, -2+4) = 4 ✅ restart          4
4   -1          max(-1, 4-1) = 3                     4
5   2           max(2, 3+2) = 5                      5
6   1           max(1, 5+1) = 6                     6 ✅
7   -5          max(-5, 6-5) = 1                    6
8   4           max(4, 1+4) = 5                     6
Answer: 6 → subarray [4, -1, 2, 1]
     */


    /**
     * Kadane's Algorithm — O(n) time, O(1) space
     * <p>
     * Core insight: at each index, decide whether to:
     * (A) extend the current running subarray, or
     * (B) start fresh from this element
     * <p>
     * If currentSum ever goes negative, it becomes dead weight.
     * Starting fresh from the next element is always better.
     */
    public static int maxSubArray(int[] nums) {

        // Edge case: if the array is empty, no subarray exists
        if (nums == null || nums.length == 0) {
            throw new IllegalArgumentException("Array must not be empty");
        }

        // Initialize both trackers to the first element.
        // We can't use 0 here — all values might be negative,
        // and we must pick at least one element (problem constraint).
        int currentSum = nums[0];   // Best sum ending AT the current position
        int maxSum = nums[0];       // Best sum seen across the ENTIRE array

        // Start from index 1 — index 0 is already captured above
        for (int i = 1; i < nums.length; i++) {

            // Decision: extend the previous subarray, OR restart here?
            // If adding nums[i] to currentSum is worse than just nums[i] alone,
            // the old subarray is a liability — drop it and start fresh.
            currentSum = Math.max(nums[i], currentSum + nums[i]);

            // Keep a running record of the best sum we've ever seen
            maxSum = Math.max(maxSum, currentSum);
        }

        return maxSum;
    }

    public static void main(String[] args) {

        // --- Test 1: Classic example from the problem statement ---
        int[] test1 = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        // Best subarray is [4, -1, 2, 1] = 6
        System.out.println("Test 1: " + Arrays.toString(test1));
        System.out.println("Expected: 6 | Got: " + maxSubArray(test1));

        // --- Test 2: All positive numbers ---
        // The entire array is the best subarray
        int[] test2 = {1, 2, 3, 4, 5};
        System.out.println("\nTest 2: " + Arrays.toString(test2));
        System.out.println("Expected: 15 | Got: " + maxSubArray(test2));

        // --- Test 3: All negative numbers ---
        // Must return the least-negative single element (-1)
        int[] test3 = {-5, -3, -1, -4};
        System.out.println("\nTest 3: " + Arrays.toString(test3));
        System.out.println("Expected: -1 | Got: " + maxSubArray(test3));

        // --- Test 4: Single element ---
        int[] test4 = {42};
        System.out.println("\nTest 4: " + Arrays.toString(test4));
        System.out.println("Expected: 42 | Got: " + maxSubArray(test4));

        // --- Test 5: Large negative at the start —
        // Algorithm should skip it and start fresh at 5
        int[] test5 = {-100, 5, 3, -2, 8};
        System.out.println("\nTest 5: " + Arrays.toString(test5));
        System.out.println("Expected: 14 | Got: " + maxSubArray(test5));

        // --- Test 6: Best subarray is at the very end ---
        int[] test6 = {-1, -2, -3, 10, 20};
        System.out.println("\nTest 6: " + Arrays.toString(test6));
        System.out.println("Expected: 30 | Got: " + maxSubArray(test6));
    }
}

