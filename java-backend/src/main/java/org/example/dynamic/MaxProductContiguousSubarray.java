package org.example.dynamic;

import java.sql.Array;

public class MaxProductContiguousSubarray {
    /**
     * Given an integer array nums, find a contiguous non-empty subarray within the array that
     * has the largest product, and return the product.
     *
     * The test cases are generated so that the answer will fit in a 32-bit integer.
     *
     * A subarray is a contiguous subsequence of the array.
     *
     * Example 1:
     *
     * Input: nums = [2,3,-2,4]
     * Output: 6
     * Explanation: [2,3] has the largest product 6.
     * Example 2:
     *
     * Input: nums = [-2,0,-1]
     * Output: 0
     * Explanation: The result cannot be 2, because [-2,-1] is not a subarray.
     * Constraints:
     */
    /**
     * At each new number, the new max could be one of three things:
     * 1. current number itself        → fresh start (previous products were bad)
     * 2. maxSoFar × current number   → extending the positive streak
     * 3. minSoFar × current number   → a negative flipped by this negative number
     * You pick the max of all three for the new max, and min of all three for the new min.
     * <p>
     * Special Cases to Think About
     * Zero → wipes out everything. Any product × 0 = 0. This is why you always include the current number itself as a candidate — it lets you start fresh after a zero.
     * Single negative → might just be the answer if all other products are worse.
     * <p>
     * Step by Step Plan
     * 1. Start with maxSoFar = nums[0], minSoFar = nums[0], result = nums[0]
     * <p>
     * 2. For each number from index 1 onwards:
     * a. candidates = (current, maxSoFar × current, minSoFar × current)
     * b. new maxSoFar = max of all three candidates
     * c. new minSoFar = min of all three candidates
     * d. update result = max(result, maxSoFar)
     * <p>
     * 3. Return result
     */

    static int solution(int[] nums) {
        int currentMax = nums[0];
        int currentMin = nums[0];
        int result = nums[0];

        for (int i = 1; i < nums.length; i++) {
            int currentNumber = nums[i];

            // Before overwriting currentMax, compute both candidates
            // using the OLD currentMax and OLD currentMin — we need
            // both untouched values for this step's math.
            int candidate1 = currentMax * currentNumber;
            int candidate2 = currentMin * currentNumber;

            // currentMax = the LARGEST of: starting fresh here,
            // extending the previous max, or extending the previous min
            // (a very negative min * a negative currentNumber can flip
            // to a large positive — that's why candidate2 is included here)
            currentMax = Math.max(currentNumber, Math.max(candidate1, candidate2));

            // currentMin = the SMALLEST of the same three options.
            // This must independently take the min across all three —
            // NOT reuse Math.max(candidate1, candidate2), which would
            // throw away the true minimum candidate.
            currentMin = Math.min(currentNumber, Math.min(candidate1, candidate2));

            result = Math.max(currentMax, result);
        }
        return result;
    }

    public static void main(String[] args) {



        // ── Test 1: Basic positive case ──────────────────────────────
        // [2,3] gives 6, the -2 and 4 don't help
        solution(new int[]{2, 3, -2, 4});
        System.out.println("=== Max Product Subarray Tests  6 ===\n"+ solution(new int[]{2, 3, -2, 4}));

        System.out.println("=== Max Product Subarray Tests  12 ===\n"+ solution(new int[]{0, 3, 4, 0, 2}));
    }
}
