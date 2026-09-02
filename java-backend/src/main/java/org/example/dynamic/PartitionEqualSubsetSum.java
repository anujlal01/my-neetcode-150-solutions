package org.example.dynamic;

import java.util.*;


    /*LeetCode 416 - Partition Equal Subset Sum. but provide subset also not just bollean


     */

    import java.util.*;

public class PartitionEqualSubsetSum {

    /*
     dp[i][j] = true means: "using the first i elements,
        //                         can we form sum j?"
        //j is the index in dp table and num is from array

    The imp rule:
        dp[j] = dp[j] || dp[j - num]

ie
"Can I make sum j?"  =  "Could I already make sum j WITHOUT this num?"
                        OR
                        "(j - num) was made before,
                         and now I ADD this num to reach j?"



Time:  O(n × target)   — n elements, each scans up to target slots
Space: O(target)       — single 1D array, no 2D table needed


Col:   0  1  2  3  4  5  6  7  8  9  10 11
Row 0: T  F  F  F  F  F  F  F  F  F  F  F
Row 1: T  T  F  F  F  F  F  F  F  F  F  F
Row 2: T  T  F  F  F  T  T  F  F  F  F  F
Row 3: T  T  F  F  F  T  T  F  F  F  F  T
Row 4: T  T  F  F  F  T  T  F  F  F  T  T
Reachable sums after {1, 5, 11, 5}: {0, 1, 5, 6, 10, 11}


now back tracing
At row i, remaining sum j:

  dp[i-1][j] = T  →  element i was SKIPPABLE  →  subset2
                      (sum j was reachable even without it)

  dp[i-1][j] = F  →  element i was NECESSARY  →  subset1
                      (only way to reach j was by taking it)
                      j -= nums[i-1]

  j == 0           →  target fully covered
                      all remaining elements → subset2

 Complexity:
Time:  O(n × target)   — fill every cell of the 2D table
Space: O(n × target)   — must keep full table for backtracking
                         (can't compress to 1D like the true/false version)
     */

    public static int[][] canPartition(int[] nums) {

        // ----------------------------------------------------------------
        // STEP 1: Compute total sum
        // ----------------------------------------------------------------
        int total = 0;
        for (int num : nums) total += num;

        // ----------------------------------------------------------------
        // STEP 2: Odd total → impossible
        // ----------------------------------------------------------------
        if (total % 2 != 0) return null;

        int target = total / 2;
        int n = nums.length;

        // ----------------------------------------------------------------
        // STEP 3: Build 2D DP table
        //
        // dp[i][j] = true means: "using the first i elements,
        //                         can we form sum j?"
        //
        // We need the FULL 2D table (not the 1D optimization) because
        // we must backtrack row-by-row to reconstruct which elements
        // were picked.
        //
        // Size: (n+1) rows × (target+1) cols
        //   Row 0    = no elements considered yet
        //   Row i    = first i elements considered
        //   Col j    = target sum j
        // ----------------------------------------------------------------
        boolean[][] dp = new boolean[n + 1][target + 1];

        // Base case: sum 0 is achievable with ANY number of elements
        // (just pick the empty subset)
        for (int i = 0; i <= n; i++) {
            dp[i][0] = true;
        }

        // ----------------------------------------------------------------
        // STEP 4: Fill the DP table
        //
        // For each element nums[i-1], and each possible sum j:
        //
        //   Option A — SKIP nums[i-1]:
        //     dp[i][j] = dp[i-1][j]
        //     (whatever was achievable before, still is)
        //
        //   Option B — TAKE nums[i-1] (only if j >= nums[i-1]):
        //     dp[i][j] = dp[i-1][j - nums[i-1]]
        //     (if we could make j-num before, we can make j now)
        //
        //   dp[i][j] = Option A || Option B
        // ----------------------------------------------------------------
        for (int i = 1; i <= n; i++) {
            int num = nums[i - 1];  // current element (1-indexed rows)

            for (int j = 0; j <= target; j++) {

                // Option A: skip current element
                dp[i][j] = dp[i - 1][j];

                // Option B: take current element (if it fits)
                if (j >= num) {
                    dp[i][j] = dp[i][j] || dp[i - 1][j - num];
                }
            }
        }

        // ----------------------------------------------------------------
        // STEP 5: Check if partitioning is even possible
        // ----------------------------------------------------------------
        if (!dp[n][target]) return null;

        // ----------------------------------------------------------------
        // STEP 6: Backtrack to find which elements form subset1
        //
        // Start at dp[n][target] and walk backwards row by row.
        //
        // At each row i with remaining sum j:
        //
        //   Check dp[i-1][j]:
        //     → true:  we COULD have skipped nums[i-1] and still
        //               reached sum j. So nums[i-1] was NOT needed.
        //               → assign to subset2
        //
        //     → false: we COULD NOT skip nums[i-1]. The only way
        //               dp[i][j]=true is because we TOOK nums[i-1].
        //               → assign to subset1, reduce j by nums[i-1]
        //
        // When j reaches 0, remaining elements all go to subset2.

      /*  Let's walk through this with the exact array from the code's own comment: nums = [1, 5, 11, 5], target = 11, n = 4, using the DP table already given:
        Col:   0  1  2  3  4  5  6  7  8  9  10 11
        Row 0: T  F  F  F  F  F  F  F  F  F  F  F
        Row 1: T  T  F  F  F  F  F  F  F  F  F  F
        Row 2: T  T  F  F  F  T  T  F  F  F  F  F
        Row 3: T  T  F  F  F  T  T  F  F  F  F  T
        Row 4: T  T  F  F  F  T  T  F  F  F  T  T
        The core question backtracking answers, at every row: "Did I actually need nums[i-1]
        to reach sum j, or could I have gotten here without it?" We answer that by checking dp[i-1][j] —
         the state before this element was considered.

                If dp[i-1][j] is true → sum j was already reachable without this element →
                it wasn't necessary → put it in subset2, and j stays the same.
        If dp[i-1][j] is false → the only reason dp[i][j] became true is because we added this element →
        it was necessary → put it in subset1, and reduce j by nums[i-1] (since we've now "used up"
        that much of the target).

        Start: j = target = 11, walk i from n=4 down to 1.

        i=4, num = nums[3] = 5
        Check dp[i-1][j] = dp[3][11]. Look at Row 3, column 11 → T.
                Since dp[3][11] is true, sum 11 was reachable using only the first 3 elements —
                meaning this 4th element (value 5) wasn't required to hit 11. → subset2, j stays at 11.

i=3, num = nums[2] = 11
Check dp[i-1][j] = dp[2][11]. Look at Row 2, column 11 → F.
dp[2][11] is false — using only the first 2 elements, sum 11 was not reachable. So the only way dp[3][11] became true is because this element (value 11) was taken.
→ subset1, and j -= 11 → j = 11 - 11 = 0.

i=2, num = nums[1] = 5
Now j = 0. The condition is if (j > 0 && !dp[i-1][j]) — since j is already 0, this is false regardless of the dp value (short-circuits on j > 0).
→ falls to else → subset2.
(Makes sense: once j hits 0, the target sum is fully accounted for — everything remaining just needs to go somewhere, and that "somewhere" is subset2, since subset1 is already complete.)

i=1, num = nums[0] = 1
j is still 0 → same as above → subset2.


       */

        // ----------------------------------------------------------------
        List<Integer> subset1 = new ArrayList<>();
        List<Integer> subset2 = new ArrayList<>();

        int j = target;
        for (int i = n; i >= 1; i--) {
            int num = nums[i - 1];

            if (j > 0 && !dp[i - 1][j]) {
                // Must have taken nums[i-1] to reach current sum j
                subset1.add(num);
                j -= num;   // reduce remaining target
            } else {
                // Could skip nums[i-1] → it goes to the other partition
                subset2.add(num);
            }
        }

        // ----------------------------------------------------------------
        // STEP 7: Return both subsets as 2D array
        // result[0] = subset1 (sums to target)
        // result[1] = subset2 (sums to target)
        // ----------------------------------------------------------------
        return new int[][] {
            subset1.stream().mapToInt(Integer::intValue).toArray(),
            subset2.stream().mapToInt(Integer::intValue).toArray()
        };
    }

    // --------------------------------------------------------------------
    // Helper: print result cleanly
    // --------------------------------------------------------------------
    static void printResult(String label, int[] nums) {
        System.out.println("\n" + label + ": " + Arrays.toString(nums));

        int[][] result = canPartition(nums);

        if (result == null) {
            System.out.println("  Cannot partition equally.");
        } else {
            int sum1 = Arrays.stream(result[0]).sum();
            int sum2 = Arrays.stream(result[1]).sum();
            System.out.println("  Subset1: " + Arrays.toString(result[0]) + "  (sum=" + sum1 + ")");
            System.out.println("  Subset2: " + Arrays.toString(result[1]) + "  (sum=" + sum2 + ")");
        }
    }

    // --------------------------------------------------------------------
    // Driver
    // --------------------------------------------------------------------
    public static void main(String[] args) {

        // [1,5,11,5] → {11} and {1,5,5}
        printResult("Test1", new int[]{1, 5, 11, 5});

        // [1,2,3,5] → odd total → impossible
        printResult("Test2", new int[]{1, 2, 3, 5});

        // [2,2,1,1] → {2,1} and {2,1}
        printResult("Test3", new int[]{2, 2, 1, 1});

        // [3,3,3,4,5] → {3,3,4} and {3,5}  target=9? No, total=18 target=9
        printResult("Test4", new int[]{3, 3, 3, 4, 5});

        // [1] → odd → impossible
        printResult("Test5", new int[]{1});
    }
}