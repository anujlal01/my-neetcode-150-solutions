package org.example.dynamic;

/*
 Coin Change 2
Medium

You are given an integer array coins representing coins of different denominations and
 an integer amount representing a total amount of money.

Return the number of combinations that make up that amount. If that amount of money cannot
be made up by any combination of the coins, return 0.

You may assume that you have an infinite number of each kind of coin.

The answer is guaranteed to fit into a signed 32-bit integer.

Example 1:
Input: amount = 5, coins = [1,2,5]
Output: 4
Explanation: there are four ways to make up the amount:
5=5
5=2+2+1
5=2+1+1+1
5=1+1+1+1+1

Example 2:
Input: amount = 3, coins = [2]
Output: 0
Explanation: the amount of 3 cannot be made up just with coins of 2.

Example 3:
Input: amount = 10, coins = [10]
Output: 1


For each coin:
dp[i] += dp[i - coin]
👉 Meaning:
If I use this coin, remaining amount is i - coin
Add all ways to make that

Input:
amount = 5
coins = [1,2,5]

Step 0:
dp = [1, 0, 0, 0, 0, 0]
👉 dp[0] = 1 → one way to make 0 (choose nothing)

🪙 Coin = 1
Update:
dp[1] +=  dp[1-1]= dp[0] → 1
dp[2] += dp[2-1] = dp[1] → 1
dp[3] += dp[2] → 1
dp[4] += dp[3] → 1
dp[5] += dp[4] → 1
Now:
dp = [1,1,1,1,1,1]

Coin = 2
dp[2] += dp[0] →  dp[2] + dp[0] = 1+1=2
dp[3] += dp[1] → 2
dp[4] += dp[2] → 3
dp[5] += dp[3] → 3
Now:
dp = [1,1,2,2,3,3]

🪙 Coin = 5
dp[5] += dp[0] → dp[5]+dp[0] = 3+1= 4

Final:
dp = [1,1,2,2,3,4]

Answer
dp[5] = 4

 */
public class CoinChange2 {

    public static int change(int amount, int[] coins) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;

        for (int coin : coins) {
            for (int i = coin; i <= amount; i++) {
                dp[i] += dp[i - coin];
            }
        }

        return dp[amount];
    }

    public static void main(String[] args) {

        // Test Case 1
        int[] coins1 = {1, 2, 5};
        System.out.println("Test 1 Expected: 4, Got: " + change(5, coins1));

        // Test Case 2
        int[] coins2 = {2};
        System.out.println("Test 2 Expected: 0, Got: " + change(3, coins2));

        // Test Case 3
        int[] coins3 = {10};
        System.out.println("Test 3 Expected: 1, Got: " + change(10, coins3));

        // Test Case 4 (more variety)
        int[] coins4 = {1, 3, 4};
        System.out.println("Test 4 Expected: 4, Got: " + change(5, coins4));
    }
}