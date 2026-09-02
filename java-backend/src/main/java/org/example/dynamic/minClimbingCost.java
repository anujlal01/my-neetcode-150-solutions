package org.example.dynamic;

public class minClimbingCost {

    /*
    You are given an integer array cost where cost[i] is the cost of ith step on a staircase.
     Once you pay the cost, you can either climb one or two steps.

You can either start from the step with index 0, or the step with index 1.

Return the minimum cost to reach the top of the floor.

cost[i] = cost to step on stair i
From any step, you can move:
1 step
2 steps
You can start at:
index 0 OR 1

Goal:

Reach top (beyond last index) with minimum cost
Input: cost = [10, 15, 20]
Output: 15

Explanation:
Start at index 1 → pay 15 → jump to top
Base Cases
dp[0] = cost[0]
dp[1] = cost[1]
dp[i] = cost[i] + min(dp[i-1], dp[i-2])

*/


    public static int minCost(int[] cost) {
        int prev2 = cost[0];
        int prev1 = cost[1];

        for (int i = 2; i < cost.length; i++) {
            int curr = cost[i] + Math.min(prev1, prev2);
            prev2 = prev1;
            prev1 = curr;
        }

        return Math.min(prev1, prev2);
    }

    public static void main(String[] args) {
        int[] cost = {10, 15, 20};

        int result = minCost(cost);

        System.out.println("Minimum cost: " + result);
    }
}

