package org.example.ArraysAndHashing;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class TwoSum {
    /*
    For every number you see, calculate the complement — what number is needed to reach the target.
    Check if that complement already exists as a key in the map.
    If yes, you found the pair — return the current index and the value s
    stored in the map (which is the complement's index).
    If no, store the current number as the key and its index as
    the value in the map, then move on.

    Map<Integer,Integer>

    key is the numfrom array
    value is index
    every time we insert num, before that we check targer -num[] exits in map,
    if yes, current index or num and targer -num[] ( an d the index) is the oen which givs you tww sum

     */

    int[] getTwoSum(int[] nums, int target) {
        Map<Integer,Integer> numToIndexMap = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
          Integer remaining  = target - nums[i];
          Integer index = numToIndexMap.get(remaining);
          if(index != null) {
              //we got the sum
              return new int[] {index,i};
          } else {
              numToIndexMap.put(nums[i],i);
          }
        }
        return new int[]{-1, -1};
    }

    public static void main(String[] args) {
        TwoSum sol = new TwoSum();

        System.out.println(Arrays.toString(sol.getTwoSum(new int[]{2,7,11,15}, 9)));  // [0, 1]
        System.out.println(Arrays.toString(sol.getTwoSum(new int[]{3,2,4},     6)));  // [1, 2]
        System.out.println(Arrays.toString(sol.getTwoSum(new int[]{3,3},       6)));  // [0, 1]
    }
}
