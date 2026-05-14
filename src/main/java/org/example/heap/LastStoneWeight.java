package org.example.heap;

/*
You are given an array of integers stones where stones[i] is the weight of the ith stone.

We are playing a game with the stones. On each turn, we choose the heaviest two stones and
smash them together. Suppose the heaviest two stones have weights x and y with x <= y.
The result of this smash is:

If x == y, both stones are destroyed, and If x != y, the stone of weight x is destroyed,
and the stone of weight y has new weight y - x. At the end of the game, there is at most
one stone left.

Return the smallest possible weight of the left stone. If there are no stones left, return 0.

Example 1:

Input: stones = [2,7,4,1,8,1]
Output: 1
Explanation:
We combine 7 and 8 to get 1 so the array converts to [2,4,1,1,1] then,
we combine 2 and 4 to get 2 so the array converts to [2,1,1,1] then,
we combine 2 and 1 to get 1 so the array converts to [1,1,1] then,
we combine 1 and 1 to get 0 so the array converts to [1] then that's the value of the last stone.
Example 2:

Input: stones = [1]
Output: 1
 */
public class LastStoneWeight {
    /*
    Algorithm (Subset DP approach for Last Stone Weight II)
1. Compute total sum

First, compute the total sum of all stones:

Let S be the sum of all elements in stones.
2. Define the target half

We aim to split the stones into two groups whose sums are as balanced as possible.

Set target = S / 2

This represents the best possible sum we can try to build for one subset.

3. Initialize DP array

Create a boolean array:

dp[s] = true means a subset exists that sums to s

Initialize:

dp[0] = true (we can always form sum 0 using no elements)
All other values are initially false
4. Process each stone

For each stone weight w in stones:

Iterate backwards from target down to w
For each sum s, update:

If dp[s - w] was previously true, then dp[s] becomes true

This means:

If we could form s - w before,
Then by adding w, we can form s.

We iterate backwards to ensure each stone is used at most once.

5. Find the best achievable subset sum

After processing all stones:

Scan from target down to 0
Find the largest s such that dp[s] == true

This s represents the closest achievable sum to half of the total.

6. Compute final answer

Once we find this best subset sum s, compute:

Other subset sum = S - s
Final difference = |S - 2 * s|

Return this value as the result.

Intuition Summary
We are dividing stones into two groups.
The closer the group sums are, the smaller the final remaining stone.
DP helps us find the most balanced possible partition.

stones = [2, 7, 4, 1, 8, 1]
total = 23
target = 11

We track reachable subset sums using DP.

Step-by-step summary
1. Start
dp = {0}
2. Add 2
New sums: 0 + 2 = 2
dp = {0, 2}
3. Add 7
From 0 → 7
From 2 → 9
dp = {0, 2, 7, 9}
4. Add 4
From 0 → 4
From 2 → 6
From 7 → 11
From 9 → 13 (ignored since > target 11)
dp = {0, 2, 4, 6, 7, 9, 11}
5. Add 1
Expand all existing:
0 → 1
2 → 3
4 → 5
6 → 7
7 → 8
9 → 10
11 → 12 (ignored > 11)
dp becomes:
{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11}
6. Add 8
No change (all sums already reachable up to 11)
7. Add final 1
No change
Final DP result

Best achievable subset sum ≤ 11 is:

s = 11
Final answer
result = 23 - 2 * 11 = 1
     */


    public int lastStoneWeightII(int[] stones) {

        // Step 1: Compute total sum of all stones
        // This represents S in the problem
        int totalSum = 0;
        for (int s : stones) {
            totalSum += s;
        }

        // Step 2: We try to split array into two groups as evenly as possible
        // So we aim for subset sum close to S/2
        int target = totalSum / 2;

        // dp[s] = true means:
        // "we can form sum s using some subset of stones so far"
        boolean[] dp = new boolean[target + 1];

        // Base case:
        // We can always form sum 0 by picking nothing
        dp[0] = true;

        // Step 3: Process each stone one by one
        for (int stone : stones) {

            // IMPORTANT:
            // We go backwards so each stone is used only once
            // (0/1 knapsack behavior)
            //stone is nit index of the store but value of the store
            for (int s = target; s >= stone; s--) {

                // If we could already form (s - stone),
                // then by adding this stone we can now form s

                // OR logic meaning:
                // - dp[s] was already true before OR
                // - we create a new way to form s using current stone

                dp[s] = dp[s] || dp[s - stone];
            }
        }

        // Step 4: Find the best achievable sum closest to target
        // We scan from top down because we want maximum possible s ≤ target
        int best = 0;
        for (int s = target; s >= 0; s--) {
            if (dp[s]) {
                best = s;
                break;
            }
        }

        // Step 5: Interpret result

        // We split totalSum into:
        // subset A = best
        // subset B = totalSum - best

        // Final remaining stone weight =
        // difference between two subsets

        return totalSum - 2 * best;
    }
}

