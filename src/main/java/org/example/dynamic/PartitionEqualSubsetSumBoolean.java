package org.example.dynamic;


/*
LeetCode 416 - Partition Equal Subset Sum.
Problem statement: Given an integer array nums, return true if you can partition it into two subsets
with equal sum, false otherwise.
Example:
Input:  [1, 5, 11, 5]
Output: true   → [1, 5, 5] and [11]

Input:  [1, 2, 3, 5]
Output: false
Why the algorithm works:
You don't need to find both subsets — if one subset sums to total/2,
the remaining elements automatically form the other half. So the problem reduces to:
can any subset sum to target = total/2?

What does dp[j] mean?
dp[j] = true means: "using the numbers seen SO FAR,
                     it is possible to form sum j"
Every time we process a new number, we update the array to reflect: what new sums become reachable by including this number?

The update rule:
dp[j] = dp[j] || dp[j - num]
Read it as:
"Can I make sum j?"  =  "Could I already make sum j WITHOUT this num?"
                        OR
                        "Could I make sum (j - num) before,
                         and now I ADD this num to reach j?"


           After num=1:
dp = [T, T, F, F, F, F, F, F, F, F, F, F]
      0  1  2  3  4  5  6  7  8  9  10 11
After num=5:
  dp = [T, T, F, F, F, T, T, F, F, F, F, F]
        0  1  2  3  4  5  6  7  8  9  10 11

 After num=11:
dp = [T, T, F, F, F, T, T, F, F, F, F, T]
      0  1  2  3  4  5  6  7  8  9  10 11
Translation: Using {1, 5, 11}, we can now form sums {0, 1, 5, 6, 11}.

After second num=5:
dp = [T, T, F, F, F, T, T, F, F, F, T, T]
      0  1  2  3  4  5  6  7  8  9  10 11
Translation: Using {1, 5, 11, 5}, reachable sums are {0, 1, 5, 6, 10, 11}.

Final answer:
dp[11] = true → return true ✓





The imp rule:
        dp[j] = dp[j] || dp[j - num]

ie
"Can I make sum j?"  =  "Could I already make sum j WITHOUT this num?"
                        OR
                        "(j - num) was made before,
                         and now I ADD this num to reach j?"



Time:  O(n × target)   — n elements, each scans up to target slots
Space: O(target)       — single 1D array, no 2D table needed
 */

import java.util.*;

public class PartitionEqualSubsetSumBoolean {

    public static boolean canPartition(int[] nums) {

        // ----------------------------------------------------------------
        // STEP 1: Compute total sum
        // ----------------------------------------------------------------
        int total = 0;
        for (int num : nums) {
            total += num;
        }

        // ----------------------------------------------------------------
        // STEP 2: Odd total → impossible to split into two equal halves
        // e.g. total=7 → no integer target exists
        // ----------------------------------------------------------------
        if (total % 2 != 0) {
            return false;
        }

        // ----------------------------------------------------------------
        // STEP 3: Set target
        // We only need ONE subset that sums to total/2.
        // The remaining elements automatically form the other half.
        // ----------------------------------------------------------------
        int target = total / 2;

        // ----------------------------------------------------------------
        // STEP 4: Initialize DP array
        //
        // dp[j] = true means: "is it possible to form sum j
        //                      using elements seen so far?"
        //
        // Size = target + 1  (indices 0 .. target)
        // dp[0] = true  → sum 0 is always achievable (empty subset)
        // dp[1..target] = false initially
        // ----------------------------------------------------------------
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;

        // ----------------------------------------------------------------
        // STEP 5: Process each number
        //
        // For each num, we ask: "what new sums become reachable
        //                        if we INCLUDE this num?"
        //
        // Update rule:
        //   dp[j] = dp[j]           → reachable WITHOUT taking num
        //        || dp[j - num]      → reachable by taking num
        //                              (we could already make j-num,
        //                               now we add num to reach j)
        //
        // WHY REVERSE (j from target down to num)?
        //   Forward pass would let us use the SAME num multiple times.
        //   e.g. num=5: j=5 sets dp[5]=T, then j=10 sees dp[5]=T
        //        → counts num=5 twice. WRONG for 0/1 knapsack.
        //   Reverse pass reads dp[j-num] from the PREVIOUS iteration's
        //   state, so each num is used at most once.
        // ----------------------------------------------------------------
        for (int num : nums) {

            // Iterate from target down to num (no point going below num,
            // since j - num would be negative → out of bounds)
            for (int j = target; j >= num; j--) {

                // Can we form sum j?
                //   Either we already could (dp[j] stays true)
                //   Or we could form (j - num) before, and now add num
                dp[j] = dp[j] || dp[j - num];
            }

            // Early exit optimization: if target is already reachable,
            // no need to process remaining numbers
            if (dp[target]) {
                return true;
            }
        }

        // ----------------------------------------------------------------
        // STEP 6: Return answer
        // dp[target] = true  → a valid subset exists → partition possible
        // dp[target] = false → no subset sums to target → impossible
        // ----------------------------------------------------------------
        return dp[target];
    }

    // --------------------------------------------------------------------
    // Driver — test multiple cases
    // --------------------------------------------------------------------
    public static void main(String[] args) {

        // Test 1: [1, 5, 11, 5]
        // total=22, target=11
        // Subset {11} sums to 11 → true
        int[] nums1 = {1, 5, 11, 5};
        System.out.println("Test 1: " + canPartition(nums1)); // true

        // Test 2: [1, 2, 3, 5]
        // total=11, odd → false immediately
        int[] nums2 = {1, 2, 3, 5};
        System.out.println("Test 2: " + canPartition(nums2)); // false

        // Test 3: [2, 2, 1, 1]
        // total=6, target=3
        // Subset {2,1} sums to 3 → true
        int[] nums3 = {2, 2, 1, 1};
        System.out.println("Test 3: " + canPartition(nums3)); // true

        // Test 4: [1, 1]
        // total=2, target=1
        // Subset {1} sums to 1 → true
        int[] nums4 = {1, 1};
        System.out.println("Test 4: " + canPartition(nums4)); // true

        // Test 5: [1, 2]
        // total=3, odd → false immediately
        int[] nums5 = {1, 2};
        System.out.println("Test 5: " + canPartition(nums5)); // false

        // Test 6: single element [5]
        // total=5, odd → false
        int[] nums6 = {5};
        System.out.println("Test 6: " + canPartition(nums6)); // false
    }
}


