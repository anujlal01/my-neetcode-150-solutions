package org.example.dynamic;

import java.util.Arrays;

public class MaxIncreasingSubSeq {
    /**
     * 300. Longest Increasing Subsequence
     * Medium
     * <p>
     * Given an integer array nums, return the length of the longest strictly increasing subsequence.
     * <p>
     * A subsequence is a sequence that can be derived from an array by deleting some or no elements without changing the order of the remaining elements. For example, [3,6,2,7] is a subsequence of the array [0,3,1,6,2,2,7].
     * <p>
     * Example 1:
     * <p>
     * Input: nums = [10,9,2,5,3,7,101,18]
     * Output: 4
     * Explanation: The longest increasing subsequence is [2,3,7,101], therefore the length is 4.
     * Example 2:
     * <p>
     * Input: nums = [0,1,0,3,2,3]
     * Output: 4
     * Example 3:
     * <p>
     * Input: nums = [7,7,7,7,7,7,7]
     * Output: 1
     * <p>
     * Algorithm
     * Let's use Example 1: [10, 9, 2, 5, 3, 7, 101, 18] — it covers all the interesting cases.
     * <p>
     * The Core Idea (DP approach)
     * Define dp[i] = length of the longest increasing subsequence ending at index i.
     * The key insight: for every element nums[i], look back at all previous elements nums[j] where j < i. If nums[j] < nums[i], then we can extend that subsequence by appending nums[i] to it.
     * So: dp[i] = max(dp[j] + 1) for all j < i where nums[j] < nums[i]
     * Every element is at minimum a subsequence of length 1 by itself, so dp[i] starts at 1.
     * <p>
     * <p>
     * Walking Through Example 1
     * nums = [10, 9, 2, 5, 3, 7, 101, 18]
     * i    nums[i]     Look back at j < i where nums[j] < nums[i]      dp[i]
     * 0    10            nothing to look back at                        1
     * 1    9             no j where nums[j] < 9                         1
     * 2    2             no j where nums[j] < 2                         1
     * 3    5             j=2 → nums[2]=2 < 5 → dp[2]+1=2                2
     * 4    3             j=2 → nums[2]=2 < 3 → dp[2]+1=2                2
     * 5    7              j=2→2<7✓, j=3→5<7✓(dp=2), j=4→3<7✓(dp=2) →
     * best is 2+1=3                                 3
     * 6    101            all previous are < 101 → best dp is
     * dp[5]=3 → 3+1=4                               4
     * 7    18               j=2,3,4,5 qualify → best is dp[5]=3 → 3+1=4  4
     * <p>
     * dp = [1, 1, 1, 2, 2, 3, 4, 4]
     * Answer = max(dp) = 4 ✅ — the subsequence being [2, 3, 7, 101]
     */


    public static void main(String[] args) {

        int[] nums = {10, 9, 2, 5, 3, 7, 101, 18};
        int size = calculateSubSeq(nums);  //4
        System.out.println (size);

        System.out.println(calculateSubSeq(new int[]{0, 1, 0, 3, 2, 3}));           // 4
        System.out.println(calculateSubSeq(new int[]{7, 7, 7, 7, 7, 7, 7}));  //1

    }

    static int calculateSubSeq(int[] nums) {
        int result = 1;
        int[] dp = new int[nums.length];
        Arrays.fill(dp, 1);
        int maxsofar = 1;
        for (int i = 1; i < nums.length; i++) {
            maxsofar = 1;
            boolean found = false;
            for (int j = 0; j <= i; j++) {
                if (nums[j] < nums[i]) {
                    if (dp[j] > maxsofar) {
                        maxsofar = dp[j] ;
                    }
                    found = true;
                }
                if(found) {
                    dp[i]  = maxsofar +1;
                }
            }
            result = Math.max(result, dp[i]); // track max as we go
        }
        return result;
    }

    public static int lengthOfLIS(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        int max = 1;

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
            max = Math.max(max, dp[i]); // track max as we go
        }

        return max;
    }


}



