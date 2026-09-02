package org.example.servicenow;

/*
Given an array of non-negative integers and an integer k, split the array into exactly k
contiguous subarrays such that the largest subarray sum is as small as possible.

Example:

nums = [7, 2, 5, 10, 8]
k = 2
We need to split the array into 2 contiguous parts.

Possible splits:

[7] | [2, 5, 10, 8]
 7        25

largest sum = 25
[7, 2] | [5, 10, 8]
   9         23

largest sum = 23
[7, 2, 5] | [10, 8]
     14        18

largest sum = 18
[7, 2, 5, 10] | [8]
       24         8

largest sum = 24

The best split is:

[7, 2, 5] | [10, 8]

sums = 14, 18
maximum = 18

Therefore:

answer = 18
 */
public class ArrayWithKSplitWithMinSum {

    /*
    Instead of directly trying every possible split, we binary-search the answer.

Ask:
"Can I split the array into at most k subarrays such that no subarray has sum greater than X?"

plit Array Largest Sum — Algorithm

Given nums and k:

1. Define search range
left = max(nums) — minimum possible maximum sum.
right = sum(nums) — maximum possible answer.

2. Binary search
mid = left + (right - left) / 2.
Treat mid as the maximum allowed subarray sum.
3. heck feasibility
4. Traverse the array and greedily build each subarray.
If adding an element makes sum > mid, start a new subarray.
Count how many subarrays are required.
5. Adjust binary search
If required subarrays <= k:
mid is feasible → try smaller.
right = mid.
6 If required subarrays > k:
mid is not feasible → need larger.
left = mid + 1.
Return left
7 When left == right, that value is the minimum possible largest subarray sum.

Complexity: O(N log S) time, O(1) space, where S = sum(nums).


     */


    /*
     * Finds the minimum possible value of the largest
     * subarray sum when the array is split into k
     * contiguous subarrays.
     *
     * Example:
     *
     * nums = [7, 2, 5, 10, 8]
     * k = 2
     *
     * Answer = 18
     */
    public static long splitArray(int[] nums, int k) {

        /*
         * The smallest possible answer must be at least
         * the largest individual element.
         *
         * Why?
         *
         * We cannot split an individual element.
         *
         * Example:
         *
         * [7, 2, 5, 10, 8]
         *
         * No matter how we split the array, the subarray
         * containing 10 will have sum >= 10.
         */
        long left = 0;


        /*
         * The largest possible answer is the sum of the
         * entire array.
         *
         * This corresponds to putting everything into
         * one subarray.
         */
        long right = 0;


        /*
         * Calculate the initial binary-search boundaries.
         */
        for (int num : nums) {

            // Largest individual element.
            left = Math.max(left, num);

            // Sum of the entire array.
            right += num;
        }


        /*
         * Binary search for the smallest feasible
         * maximum subarray sum.
         */
        while (left < right) {

            /*
             * Calculate the middle value.
             *
             * We use this form instead of:
             *
             * (left + right) / 2
             *
             * to avoid integer overflow.
             */
            long mid = left + (right - left) / 2;


            /*
             * Check whether it is possible to divide
             * the array into at most k subarrays such that
             * no subarray has sum greater than 'mid'.
             */
            if (canSplit(nums, k, mid)) {

                /*
                 * 'mid' is feasible.
                 *
                 * Therefore, the answer could be mid,
                 * or something smaller.
                 *
                 * Keep mid in the search space.
                 */
                right = mid;

            } else {

                /*
                 * 'mid' is NOT feasible.
                 *
                 * We need more than k subarrays.
                 *
                 * Therefore every value <= mid is also
                 * impossible.
                 *
                 * Discard the left half including mid.
                 */
                left = mid + 1;
            }
        }


        /*
         * When left == right, we have found the smallest
         * feasible maximum subarray sum.
         */
        return left;
    }


    /*
     * Determines whether the array can be split into
     * AT MOST k contiguous subarrays where the sum of
     * every subarray is <= maxAllowed.
     *
     * This is the feasibility check used by binary search.
     */
    private static boolean canSplit(
            int[] nums,
            int k,
            long maxAllowed) {

        /*
         * We start with one subarray.
         */
        int subarrays = 1;


        /*
         * Sum of the current subarray.
         */
        long currentSum = 0;


        /*
         * Process the array from left to right.
         */
        for (int num : nums) {

            /*
             * If adding this number would exceed the
             * allowed maximum, we must start a new
             * subarray.
             */
            if (currentSum + num > maxAllowed) {

                /*
                 * Start a new subarray with 'num'.
                 */
                subarrays++;

                currentSum = num;


                /*
                 * We already need more than k subarrays.
                 *
                 * Therefore maxAllowed is too small.
                 */
                if (subarrays > k) {
                    return false;
                }

            } else {

                /*
                 * The number fits into the current
                 * subarray, so add it.
                 */
                currentSum += num;
            }
        }


        /*
         * We successfully divided the array using
         * no more than k subarrays.
         *
         * Therefore maxAllowed is feasible.
         */
        return true;
    }


    public static void main(String[] args) {

        int[] nums = {7, 2, 5, 10, 8};

        int k = 2;

        long result = splitArray(nums, k);

        System.out.println("Minimum largest sum = " + result);
    }
}
