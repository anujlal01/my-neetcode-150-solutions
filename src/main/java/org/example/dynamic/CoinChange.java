package org.example.dynamic;

import java.util.Arrays;

public class CoinChange {

    /*
    You are given an integer array coins representing coins of different denominations and an integer amount representing a total amount of money.

Return the fewest number of coins that you need to make up that amount. If that amount of money cannot be made up by any combination of the coins, return -1.

You may assume that you have an infinite number of each kind of coin.

Example 1:

Input: coins = [1,2,5], amount = 11
Output: 3
Explanation: 11 = 5 + 5 + 1
Example 2:

Input: coins = [2], amount = 3
Output: -1
Example 3:

Input: coins = [1], amount = 0
Output: 0


    Full Walkthrough: coins = [1, 2, 5], amount = 11
    <br>
    Starting State
    Amount  0  1 2 3 4 5 6 7 8 9 10 11
     dp     0 ∞∞∞∞∞∞∞∞∞∞∞
     Only dp[0] = 0 is known. Everything else is unsolved. dp[0] = 0 ie zero coin required for 0$

    formulae is
    dp[amount - coin] + 1

    Amount = 1
    Try each coin:
    dp[1-1] = amount 1 require how many coins of 1
    Coin 1: 1 ≤ 1 ✅ → dp[amount - coin] + 1 = dp[1-1] + 1 = dp[0] + 1  = 0 + 1 = 1
    Coin 2: 2 > 1 ❌ skip
    Coin 5: 5 > 1 ❌ skip
    dp[1] = 1

    Amount = 2. =>
    Coin 1: dp[2-1] +1  = dp[1] +1  =  1 + 1 = 2
    Coin 2: dp[2-2] + 1 = dp[0]  + 1 = 1 ⭐ better!
    Coin 5: 5 > 2 ❌ skip
    dp[2] = 1

    Amount = 3
    Coin 1: dp[2] = 1 → 1 + 1 = 2
    Coin 2: dp[1] = 1 → 1 + 1 = 2 (same)
    Coin 5: ❌ skip
    dp[3] = 2


    Amount = 4
    Coin 1: dp[3] = dp[3-1] +1 = dp[2] +1 =  2 + 1 = 3
    Coin 2: dp[2] = dp[2-2] +1 = dp[0] + 1= 1 + 1 = 2 ⭐ better!
    Coin 5: ❌ skip
    Best = 2 → dp[4] = 2

    Amount = 5
    Coin 1: dp[5-1]+1 = dp[4] +1 =  2 + 1 = 3
    Coin 2: dp[5-2]+1 = dp[3]+1 = 2 + 1 = 3 (same)
    Coin 5: dp[5-5]+1 = dp[0]+1 =  0 + 1 = 1 ⭐ way better!
    dp[5]= 1

.....
    Amount = 11 (The Final Answer!)
    Coin 1: dp[11-1] +1= dp[10] +1= 2 + 1 = 3
    Coin 2: dp[11-2] +1 = dp[9] +1= 3 + 1 = 4
    Coin 5: dp[11-5]+1 = dp[6]+1 =  2 + 1 = 3 (ties with coin 1)
     dp[11] = 3

    Best = 3 → dp[11] = 3 ✅


     */

    /**
     * Returns the fewest number of coins needed to make up the given amount.
     * Uses bottom-up dynamic programming.
     *
     * @param coins  array of coin denominations
     * @param amount target amount
     * @return minimum coins needed, or -1 if impossible
     */
    public static int coinChange(int[] coins, int amount) {
        // dp[i] = min coins needed to make amount i
        int[] dp = new int[amount + 1];

        // Fill with amount+1 as a stand-in for "infinity"
        // (you can never need more than `amount` coins of denomination 1)
        Arrays.fill(dp, amount + 1);

        // Base case: 0 coins needed to make amount 0
        dp[0] = 0;

        // Build up solutions for every sub-amount from 1 to amount
        for (int i = 1; i <= amount; i++) {
            for (int coin : coins) {
                if (coin <= i) {
                    // Can we do better by using this coin?
                    dp[i] = Math.min(dp[i], dp[i - coin] + 1);
                }
            }
        }

        // If still "infinity", the amount cannot be formed
        return dp[amount] > amount ? -1 : dp[amount];
    }

    // ----------------------------------------------------------------
    // Test Cases
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        int passed = 0;
        int failed = 0;

        // ── Test 1: Example from problem – classic case ──────────────
        int[] r1 = {1, 2, 5};
        int result1 = coinChange(r1, 11);
        boolean t1 = result1 == 3;
        System.out.printf("Test 1 [coins=[1,2,5], amount=11]    → %d | %s%n",
                result1, t1 ? "PASS ✓" : "FAIL ✗ (expected 3)");
        if (t1) passed++;
        else failed++;

        // ── Test 2: Impossible case ───────────────────────────────────
        int[] r2 = {2};
        int result2 = coinChange(r2, 3);
        boolean t2 = result2 == -1;
        System.out.printf("Test 2 [coins=[2], amount=3]          → %d | %s%n",
                result2, t2 ? "PASS ✓" : "FAIL ✗ (expected -1)");
        if (t2) passed++;
        else failed++;
    }


}
