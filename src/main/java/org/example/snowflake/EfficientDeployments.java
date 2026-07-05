package org.example.snowflake;
/*
You have n processors sitting in a row, numbered 1 to n. You get to choose the order in
which to deploy them, one at a time — basically, a permutation of 1..n describing
which processor goes first, second, third, etc.
Here's the twist: each processor's efficiency value isn't fixed — it depends on what's a
lready happened by the time that specific processor gets deployed. Specifically,
look at its row-neighbors (the processor directly to its left and the one directly to its right,
if they exist):

If neither neighbor has been deployed yet (at the moment this processor is deployed)
 → efficiency = no_adjacent[i]
If exactly one neighbor has already been deployed → efficiency = one_adjacent[i]
If both neighbors have already been deployed → efficiency = both_adjacent[i]

The endpoints (processor 1 and processor n) only have one neighbor each
(nothing to their left/right respectively), so they can never hit the "both" case — they're only ever scored via no_adjacent or one_adjacent.
Goal: pick the deployment order that maximizes the sum of all n processors' efficiency values.

n = 4, with:
no_adjacent  = [1, 2, 3, 4]
one_adjacent = [4, 4, 2, 1]
both_adjacent = [0, 1, 1, 0]

Take the order 1 → 3 → 4 → 2 from the problem text:
Step    Processor deployed      Its neighbors       Already deployed?       Mode             Value
1       1                       {2}                   none yet              no_adjacent[1]      1
2       3                       {2, 4}                neither yet           no_adjacent[3]      3
3       4                       {3}                   3 already deployed    one_adjacent[4]     1
4       2                       {1, 3}                both already deployed both_adjacent[2]    1
Total = 1 + 3 + 1 + 1 = 6.
This single example happens to touch all three modes (no/one/both adjacent),
which is handy for seeing the mechanic clearly — but it's nowhere near the best you can do.
 */
/*
Complexity

States: O(n) choices for l, O(n) for r, × 4 boundary-flag combinations → O(n²) states.
Per state: loop over k → O(n) work.
Total: O(n³) time, O(n²) space (the memo table).
 */

import java.util.*;

public class EfficientDeployments {

    private static int n;
    private static int[] noAdjacent, oneAdjacent, bothAdjacent;

    // memo[l+1][r][LD][RD]: l ranges -1..n-1 (shifted by +1 to stay
    // non-negative), r ranges 0..n, LD/RD are 0 (not yet deployed) or
    // 1 (already deployed) for the left/right boundary of this range.
    private static Long[][][][] memo;

    /**
     * Returns the maximum possible sum of efficiencies across all possible
     * deployment orders of n processors in a row, where each processor's
     * efficiency depends on how many of its row-neighbors were deployed
     * before it: 0 -> no_adjacent[i], 1 -> one_adjacent[i], 2 -> both_adjacent[i].
     *
     * APPROACH: interval DP (same family as "Burst Balloons"). For any
     * contiguous range of processors, we ask "who in this range is
     * deployed FIRST?" Whoever goes first is guaranteed no other processor
     * INSIDE the range has been deployed yet -- so the only way that
     * processor sees an "already deployed" neighbor is if that neighbor
     * IS the range's outer boundary, and that boundary was already
     * deployed from outside this range's own processing. This splits the
     * range cleanly into two independent sub-ranges around the
     * first-deployed processor.
     *
     * Since a range's boundary may or may not already be deployed
     * (depending on the rest of the recursion), the state needs two
     * boolean flags per range: is the left boundary already deployed?
     * is the right boundary already deployed?
     */
    public static int getMaximumSum(int[] no_adjacent, int[] one_adjacent, int[] both_adjacent) {
        n = no_adjacent.length;
        noAdjacent = no_adjacent;
        oneAdjacent = one_adjacent;
        bothAdjacent = both_adjacent;
        memo = new Long[n + 1][n + 1][2][2];

        // Top-level call: the whole row, processors 0..n-1. l=-1 and r=n
        // are IMAGINARY boundaries (no real processor exists there), so
        // they're always "not yet deployed" -- this is what correctly
        // prevents the two endpoint processors from ever reaching
        // both_adjacent (their missing-side neighbor never counts).
        return (int) solve(-1, n, false, false);
    }

    /**
     * Max total efficiency from deploying all processors strictly between
     * positions l and r (i.e. l+1 .. r-1), given:
     *   leftDeployed:  has the position-l boundary already been deployed?
     *   rightDeployed: has the position-r boundary already been deployed?
     */
    private static long solve(int l, int r, boolean leftDeployed, boolean rightDeployed) {
        if (l + 1 > r - 1) {
            return 0; // empty range, nothing to deploy
        }

        int li = l + 1; // shift so -1 maps to memo index 0
        int ld = leftDeployed ? 1 : 0;
        int rd = rightDeployed ? 1 : 0;
        if (memo[li][r][ld][rd] != null) {
            return memo[li][r][ld][rd];
        }

        long best = Long.MIN_VALUE;

        // Try every processor k in this range as the one deployed FIRST.
        for (int k = l + 1; k <= r - 1; k++) {
            // A neighbor counts as "already deployed" only if it's this
            // range's boundary AND that boundary's flag says so. Any
            // neighbor that's an interior processor of this range is
            // automatically "not yet deployed" since k goes first here.
            boolean leftNeighborDeployed = (k == l + 1) && leftDeployed;
            boolean rightNeighborDeployed = (k == r - 1) && rightDeployed;

            int deployedCount = (leftNeighborDeployed ? 1 : 0) + (rightNeighborDeployed ? 1 : 0);
            int efficiency = (deployedCount == 0) ? noAdjacent[k]
                    : (deployedCount == 1) ? oneAdjacent[k]
                    : bothAdjacent[k];

            // k just became "already deployed", so it's passed as the new
            // shared boundary's deployed flag for both halves.
            long leftHalf = solve(l, k, leftDeployed, true);
            long rightHalf = solve(k, r, true, rightDeployed);

            long total = efficiency + leftHalf + rightHalf;
            if (total > best) {
                best = total;
            }
        }

        memo[li][r][ld][rd] = best;
        return best;
    }

    public static void main(String[] args) {
        runTest(new int[]{1, 2, 3, 4}, new int[]{4, 4, 2, 1}, new int[]{0, 1, 1, 0}, 14); // given example
        runTest(new int[]{5}, new int[]{0}, new int[]{0}, 5);                              // single processor
        runTest(new int[]{1, 1}, new int[]{9, 9}, new int[]{0, 0}, 10);                    // two processors
    }

    private static void runTest(int[] noAdj, int[] oneAdj, int[] bothAdj, int expected) {
        int actual = getMaximumSum(noAdj, oneAdj, bothAdj);
        String status = (actual == expected) ? "PASS" : "FAIL";
        System.out.println("noAdj=" + Arrays.toString(noAdj) + " -> " + actual
                + " [expected=" + expected + ", " + status + "]");
    }
}