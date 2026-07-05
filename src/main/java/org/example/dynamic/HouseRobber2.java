package org.example.dynamic;

public class HouseRobber2 {
    /*
    You are a professional robber planning to rob houses along a street.
    Each house has a certain amount of money stashed. All houses at this place are arranged in a circle.
    That means the first house is the neighbor of the last one. Meanwhile, adjacent houses have a
    security system connected, and it will automatically contact the police if two adjacent houses
    were broken into on the same night.

Given an integer array nums representing the amount of money of each house,
return the maximum amount of money you can rob tonight without alerting the police.

Example 1:

Input: nums = [2,3,2]
Output: 3
Explanation: You cannot rob house 1 (money = 2) and then rob house 3 (money = 2),
because they are adjacent houses.
     */

    /*
    In the original problem:

Houses are linear
Now:
Houses are in a circle
So:
first house ↔ last house (adjacent)

2. Why This Breaks the Original DP
In House Robber I, we could safely do:
dp[i] = max(dp[i-1], nums[i] + dp[i-2])

But now:
If you rob house 0, you cannot rob house n-1
So:
You cannot take both first and last

Core Insight (Very Important)
Convert circular → linear by splitting into two cases:

Case 1: Exclude last house
nums[0 ... n-2]
Case 2: Exclude first house
nums[1 ... n-1]
Final Answer:
max(case1, case2)


     */


    public static int rob(int[] nums) {
        int n = nums.length;

        if (n == 1) return nums[0];

        // Case 1: exclude last
        int case1 = robLinear(nums, 0, n - 2);

        // Case 2: exclude first
        int case2 = robLinear(nums, 1, n - 1);

        return Math.max(case1, case2);
    }

    // Same as House Robber I
    private static int robLinear(int[] nums, int start, int end) {
        int prev2 = 0;
        int prev1 = 0;

        for (int i = start; i <= end; i++) {
            int curr = Math.max(prev1, prev2 + nums[i]);
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    public static void main(String[] args) {
        int[] nums = {2, 3, 2};

        int result = rob(nums);

        System.out.println("Maximum money: " + result);
    }
}

