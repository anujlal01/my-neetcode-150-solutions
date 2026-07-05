package org.example.snowflake;
/*
You're given an array and a threshold = the maximum length any subarray can have.
Your job: partition the entire array into contiguous subarrays (every element used exactly once,
in order — no skipping, no reordering) where:

Each subarray's length is ≤ threshold.
Each subarray's cost = the maximum value inside it.
Total cost = sum of all the subarrays' costs.

You want the partition that makes the total cost as small as possible, and you return that minimum.

Walking through the example
arr = [1, 3, 4, 5, 2, 6], threshold = 3
The four options shown in the problem illustrate the trade-off:
Partition                                           Chunk maxes             Total
[1],[3],[4],[5],[2],[6] (6 chunks of length 1)      1+3+4+5+2+6             21
[1,3],[4],[5],[2,6] (mixed lengths)                 3+4+5+6                 18
[1,3],[4,5],[2,6] (3 chunks of length 2)            3+5+6                   14
[1,3,4],[5,2,6] (2 chunks of length 3, max allowed) 4+6                     10 ✓ optimal
 */

import java.util.Arrays;

public class ArraySubsetCost {

    /*

Walking through it on arr = [1,3,4,5,2,6], threshold = 3
dp[0] = 0 — zero elements, zero cost. Nothing to compute.
dp[1] — only element [1] exists, so the last chunk can only be length 1:
k           last chunk      chunk max       dp[i-k]         total
1           [1]             1               dp[0]=0           1
dp[1] = 1
dp[2] — elements [1,3], last chunk can be length 1 or 2:
k           last chunk      chunk max       dp[i-k]         total
1           [3]             3               dp[1]=1         4
2           [1,3]           3               dp[0]=0         3

.....
dp[5] = 8 (tie between two options, both give 8)

dp[6] — the whole array [1,3,4,5,2,6]:
k           last chunk      chunk max       dp[i-k]     TOTAL
1           [6]             6               dp[5]=8     14
2           [2,6]           6               dp[4]=6     12
3           [5,2,6]         6               dp[3]=4     10
dp[6] = 10 ✓ — matches the expected answer,
and it reconstructs exactly the optimal partition shown in the problem: [1,3,4] (cost 4, captured in dp[3])
followed by [5,2,6] (cost 6).
Notice the pattern at each step: a few candidate "last chunk lengths" get tried,
the running max for the chunk is tracked as it grows, and whichever combination of
"already-solved prefix + this chunk's max" is cheapest wins — that's the entire recurrence


     */


    /**
     * dp[i] = minimum total cost to optimally partition the first i
     * elements of arr (arr[0..i-1]) into contiguous chunks of length
     * <= threshold, where each chunk's cost is its maximum value.
     * <p>
     * Base case: dp[0] = 0 (no elements, no cost).
     * <p>
     * Recurrence: dp[i] = min over k = 1..min(threshold, i) of
     * dp[i-k] + max(arr[i-k .. i-1])
     * where k is the length of the LAST chunk, the one
     * ending right at index i-1.
     * <p>
     * Answer = dp[n].
     */
    public static int calculateCost(int[] arr, int threshold) {
        int n = arr.length;
        int[] dp = new int[n + 1];
        dp[0] = 0;

        for (int i = 1; i <= n; i++) {
            int best = Integer.MAX_VALUE;
            int runningMax = Integer.MIN_VALUE;

            // Try every possible length k for the LAST chunk, growing the
            // window backward one element at a time from index i-1. We
            // track the max incrementally instead of recomputing
            // max(arr[i-k..i-1]) from scratch for every k -- doing that
            // naively would make this O(n * threshold^2) instead of
            // O(n * threshold).
            int maxChunkLen = Math.min(threshold, i);
            for (int k = 1; k <= maxChunkLen; k++) {
                int idx = i - k; // newly included index as window extends backward
                runningMax = Math.max(runningMax, arr[idx]);

                int candidate = dp[i - k] + runningMax;
                if (candidate < best) {
                    best = candidate;
                }
            }

            dp[i] = best;
        }

        return dp[n];
    }

    public static void main(String[] args) {
        runTest(new int[]{1, 3, 4, 5, 2, 6}, 3, 10);  // given example
        runTest(new int[]{1, 2}, 1, 3);                // sample case 0
        runTest(new int[]{5}, 1, 5);
        runTest(new int[]{5}, 3, 5);
        runTest(new int[]{4, 1, 1, 1, 4}, 5, 4);       // whole array as one chunk wins
    }

    private static void runTest(int[] arr, int threshold, int expected) {
        int actual = calculateCost(arr, threshold);
        String status = (actual == expected) ? "PASS" : "FAIL";
        System.out.println("arr=" + Arrays.toString(arr) + ", threshold=" + threshold
                + " -> " + actual + " [expected=" + expected + ", " + status + "]");
    }
}

