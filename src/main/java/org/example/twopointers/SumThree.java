package org.example.twopointers;

import java.util.Arrays;
import java.util.List;

import java.util.*;

/**
 * Given an integer array nums, return all the triplets [nums[i], nums[j], nums[k]]
 * such that i != j, i != k, and j != k, and nums[i] + nums[j] + nums[k] == 0.
 *
 * Notice that the solution set must not contain duplicate triplets.
 *
 * Example 1:
 *
 * Input: nums = [-1,0,1,2,-1,-4]
 * Output: [[-1,-1,2],[-1,0,1]]
 * Example 2:
 *
 * We reduce the problem to:
 *
 * For each element nums[i], find two numbers such that:
 *
 * nums[j] + nums[k] = -nums[i]
 *
 * This becomes a 2-pointer problem after sorting.
 */
public class SumThree {
    public List<List<Integer>> threeSum(int[] nums) {
        Arrays.sort(nums);
        List<List<Integer>> result = new ArrayList<>();

        for (int i = 0; i < nums.length - 2; i++) {

            // Skip duplicate i
            if (i > 0 && nums[i] == nums[i - 1]) continue;

            /* reason why we go left = i+1 and not previous values in array */
            /*
            When i = 0, the two-pointer (left, right) scanned every possible pair in the rest of the array.
            That includes the pair (index 1, index 5), (index 1, index 4), (index 1, index 3) — every combination involving
            index 1 was already tried.
            So when i = 1, the triplet (index 1, index 0, index X) — you're asking about — was already found as
            (index 0, index 1, index X) in the previous iteration. Same three numbers, just picked in a different order.
             */
            int left = i + 1;
            int right = nums.length - 1;

            while (left < right) {
                int sum = nums[i] + nums[left] + nums[right];

                if (sum == 0) {
                    result.add(Arrays.asList(nums[i], nums[left], nums[right]));

                    // Skip duplicates
                    while (left < right && nums[left] == nums[left + 1]) left++;
                    while (left < right && nums[right] == nums[right - 1]) right--;

                    left++;
                    right--;

                } else if (sum < 0) {
                    left++;
                } else {
                    right--;
                }
            }
        }

        return result;
    }
}

