package org.example.dynamic;

public class HouseRobber {

    /*
    This is LeetCode 198 — House Robber.

Problem: Given nums[i] = money in house i, you cannot rob two adjacent houses.
Return the maximum amount of money you can rob.

Example:
    you are given an array nums where:
    nums[i] = money in house i
    You cannot rob adjacent houses
    Return maximum money you can rob

    Input: [2,7,9,3,1]
    Build DP:
    dp[0] = 2
    dp[1] = 7
    dp[2] = max(7, 2+9) = 11
    dp[3] = max(11, 7+3) = 11
    dp[4] = max(11, 11+1) = 12

    in general
    Base Cases
    dp[0] = nums[0]
    dp[1] = max(nums[0], nums[1])
    dp[i] = max(
    dp[i-1],          // skip current house
    nums[i] + dp[i-2] // rob current house

    we cannot just aod odd or even as for example nums = [2, 1, 1, 2]
     max number will b num[0] + num[3] = 4
     */

    public static void main(String[] args) {
        int[] nums = {2, 7, 9, 3, 1};

        int result = maxAmount(nums);

        System.out.println("Maximum money: " + result);
    }

    static int maxAmount(int[] num) {

        int dp_iminus1;
        int dp_iminus2;
        int result;
        int index = num.length;

        if (index == 0) return 0;
        else if (index == 1) return  num[0];
        else if (index == 2) return Math.max(num[0], num[1]);
        else {
            dp_iminus2 = num[0];
            dp_iminus1 = Math.max(num[0], num[1]);
            for (int i = 2; i < index; i++) {
                result = Math.max(dp_iminus1, num[i] + dp_iminus2);
                dp_iminus2 = dp_iminus1;
                dp_iminus1 = result;
            }
            return dp_iminus1;
        }
    }
}

