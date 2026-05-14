package org.example.dynamic;

import java.util.*;

public class PartitionEqualSubsetSum {

    /*
    Compute the total sum. If it's odd → impossible, return false
    Set target = total / 2
    Use a boolean DP array where dp[j] = true means sum j is achievable
    Initialize dp[0] = true (sum 0 is always achievable — empty subset)
    For each number, iterate j from target down to num:

    dp[j] = dp[j] || dp[j - num]


        Return dp[target]

        Why iterate backwards? To avoid using the same element twice — iterating right-to-left ensures each item is only "used" once per pass.

    Full Dry Run: nums = [1, 5, 11, 5]
    Step 1: Total = 1+5+11+5 = 22, target = 11
    Step 2: Initialize dp[0..11]:
    Index   0  1  2  3  4  5  6  7  8  9  10  11
    Init    T  F  F  F  F  F  F  F  F  F  F   F

    Processing num = 1 =>  loop  from 11 → 1
    Only j=1 is affected: dp[1] = dp[1] || dp[1-1] = F || dp[0] = T

    Index   0  1  2  3  4  5  6  7  8  9  10  11
    After1  T  T  F  F  F  F  F  F  F   F  F   F
    We can make sum 1 using {1}

   Processing num = 5 — loop j from 11 → 5
    j       Formula                 Result
    11      dp[11] || dp[6]         F||F = F
    10      dp[10] || dp[5]         F||F = F
    9       dp[9] || dp[4]          F||F = F
    8       dp[8] || dp[3]          F||F = F
    7       dp[7] || dp[2]          F||F = F
    6       dp[6] || dp[1]          F||T = T
    5        dp[5] || dp[0]         F||T = T

    Index   0  1  2  3  4  5  6  7  8  9  10  11
    After5  T  T  F  F  F  T  T  F  F   F  F   F

     We can make sum 5 using {5}, and sum 6 using {1,5}

    Processing num = 11 — loop j from 11 → 11
    j       Formula                 Result

    Index       0  1  2  3  4  5  6  7  8  9  10  11
    After11     T  T  F  F  F  T  T  F  F  F  F   T

✅  dp[11] = true → Answer found! Return true immediately


Final Answer
Subset 1: { 11 }          → sum = 11 ✅
Subset 2: { 1, 5, 5 }     → sum = 11 ✅

Why Backwards Matters — Quick Illustration
If we looped forward with num = 5 starting from dp[0]=T:
j=5:  dp[5]  = T  (uses num=5 once) ✓
j=10: dp[10] = T  (uses dp[5] which already used 5) ✗ — same 5 used TWICE!
Looping backward prevents dp[5] from feeding into dp[10] in the same pass, ensuring each number is picked at most once.

Alternative reconstruction (more interesting)

Let’s ignore 11 and try building 11 using others.

Start:

target = 11
Try last 5
11 - 5 = 6
dp[6] = true

✔ include 5

subset = [5]
target = 6
Next 5
6 - 5 = 1
dp[1] = true

✔ include 5

subset = [5, 5]
target = 1
Next 1
1 - 1 = 0
dp[0] = true

✔ include 1

subset = [5, 5, 1]
target = 0

🎯 Done

Subset A = [1, 5, 5]
Subset B = [11]

     */

    public static int[] canPartition(int[] nums) {
        int total = 0;
        for (int num : nums) total += num;

        if (total % 2 != 0) return null; // Can't split

        int target = total / 2;
        int n = nums.length;

        // dp[i][j] = true if we can achieve sum j using first i elements
        // Extra row/col for base case (0 elements, sum 0)
        boolean[][] dp = new boolean[n + 1][target + 1];

        // Base case: sum 0 is always achievable (pick nothing)
        for (int i = 0; i <= n; i++) dp[i][0] = true;

        for (int i = 1; i <= n; i++) {
            int num = nums[i - 1];
            for (int j = 0; j <= target; j++) {
                dp[i][j] = dp[i - 1][j];                          // Don't pick nums[i-1]
                if (j >= num) dp[i][j] |= dp[i - 1][j - num];    // Pick nums[i-1]
            }
        }

        if (!dp[n][target]) return null; // No solution exists

        // ── Backtrack to find which elements were picked ──
        List<Integer> subset1 = new ArrayList<>();
        int j = target;
        for (int i = n; i >= 1; i--) {
            // If dp[i-1][j] is false, it means we MUST have picked nums[i-1]
            if (!dp[i - 1][j]) {
                subset1.add(nums[i - 1]);
                j -= nums[i - 1];
            }
        }

        // Subset 2 = all elements NOT in subset1
        List<Integer> subset2 = new ArrayList<>(Arrays.asList(
                Arrays.stream(nums).boxed().toArray(Integer[]::new)
        ));
        for (int val : subset1) subset2.remove(Integer.valueOf(val));

        System.out.println("Subset 1: " + subset1 + " → sum = " + subset1.stream().mapToInt(Integer::intValue).sum());
        System.out.println("Subset 2: " + subset2 + " → sum = " + subset2.stream().mapToInt(Integer::intValue).sum());

        return new int[]{1}; // Non-null means true
    }

    public static void main(String[] args) {

        System.out.println("═══ Test 1: [1, 5, 11, 5] ═══");
        canPartition(new int[]{1, 5, 11, 5});

        System.out.println("\n═══ Test 2: [1, 2, 3, 5] ═══");
        Object r2 = canPartition(new int[]{1, 2, 3, 5});
        if (r2 == null) System.out.println("Cannot be partitioned.");

        System.out.println("\n═══ Test 3: [4, 4] ═══");
        canPartition(new int[]{4, 4});

        System.out.println("\n═══ Test 4: [3, 3, 3, 3] ═══");
        canPartition(new int[]{3, 3, 3, 3});

        System.out.println("\n═══ Test 5: [2, 6, 4, 8, 10, 6] ═══");
        canPartition(new int[]{2, 6, 4, 8, 10, 6});
    }
}
