package org.example.dynamic;

import java.util.ArrayList;
import java.util.List;

public class climbingStairs {

    /**
     * You are climbing a staircase. It takes n steps to reach the top.
     * <p>
     * Each time you can either climb 1 or 2 steps. In how many distinct ways can you climb to the top?
     * <p>
     * Example 1:
     * Input: n = 2
     * Output: 2
     * Explanation: There are two ways to climb to the top.
     * 1. 1 step + 1 step
     * 2. 2 steps
     * <p>
     * Example 2:
     * Input: n = 3
     * Output: 3
     * Explanation: There are three ways to climb to the top.
     * 1. 1 step + 1 step + 1 step
     * 2. 1 step + 2 steps
     * 3. 2 steps + 1 step
     * <p>
     * <p>
     * Build solution
     * <p>
     * Example for n = 5:
     * <p>
     * dp[0] = 1
     * dp[1] = 1
     * dp[2] = 2
     * dp[3] = 3    111, 1,2, 2,1
     * dp[4] = 5    1111,112, 22, 121, 211
     * dp[5] = 8
     * <p>
     * basicall it is like fibonaci solution
     */


    // 1. Pure Recursion
    // lot of steps are recalculated
    public static int climbStairsRec(int n) {
        if (n <= 1) return 1;
        return climbStairsRec(n - 1) + climbStairsRec(n - 2);
    }

    // 2. Memoization (Top-down DP) recursion with Memoization
    public static int climbStairsMemo(int n) {
        int[] memo = new int[n + 1];
        return dfs(n, memo);
    }

    private static int dfs(int n, int[] memo) {
        if (n <= 1) return 1;

        if (memo[n] != 0) return memo[n];

        memo[n] = dfs(n - 1, memo) + dfs(n - 2, memo);
        return memo[n];
    }

    // 3. Bottom-up DP Memoization without recursion
    public static int climbStairsDP(int n) {
        if (n <= 1) return 1;

        int[] dp = new int[n + 1];
        dp[0] = 1;
        dp[1] = 1;

        for (int i = 2; i <= n; i++) {
            dp[i] = dp[i - 1] + dp[i - 2];
        }

        return dp[n];
    }

    // 4. Space Optimized DP
    public static int climbStairsOptimized(int n) {
        if (n <= 1) return 1;

        int prev2 = 1;
        int prev1 = 1;

        for (int i = 2; i <= n; i++) {
            int curr = prev1 + prev2;
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    public static void main(String[] args) {
        int n = 5;

        System.out.println("Input: n = " + n);

        System.out.println("Recursion: " + climbStairsRec(n));
        System.out.println("Memoization: " + climbStairsMemo(n));
        System.out.println("Bottom-up DP: " + climbStairsDP(n));
        System.out.println("Optimized DP: " + climbStairsOptimized(n));

        List<List<Integer>> results = new ArrayList<>();
        List<Integer> path = new ArrayList<>();

        climbStairsPath(5, 0, path, results);
        for (List<Integer> steps : results) {
            System.out.println(steps);
        }
    }


    //what if we want exact steps not just count. it becomes backtracking
    //For n = 3, instead of returning 3, you want:
    //
    //[1,1,1]
    //[1,2]
    //[2,1]

    static void climbStairsPath(int n, int index, List<Integer> path, List<List<Integer>> results) {
        // invalid path
        if (index > n) return;

        if (index == n) {
            results.add(new ArrayList<>(path));
            return;
        }

        //we dont require for llop as we have only two choices 1 step or 2 steps
        // Choose 1 step
        path.add(1);
        climbStairsPath(n, index + 1, path, results);
        path.remove(path.size() - 1); // backtrack

        // Choose 2 step
        path.add(2);
        climbStairsPath(n, index + 2, path, results);
        path.remove(path.size() - 1); // backtrack


    }

}