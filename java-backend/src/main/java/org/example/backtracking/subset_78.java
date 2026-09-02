package org.example.backtracking;

import java.util.ArrayList;
import java.util.List;

public class subset_78 {

    /*
    The Problem:
    Given an array of distinct integers, return all possible subsets (the power set).
    Input:  [2, 15, 9]
   Output: [], [2], [15], [9], [2,15], [2,9], [15,9], [2,15,9]
   Total subsets = 2^N → 2^3 = 8 ✓
     */
    public static void main(String[] args) {
        int[] num = { 2, 15,9 };

        int index = 0;
        List<List<Integer>> result = new ArrayList<List<Integer>>();
        subset(num, index, new ArrayList<>(), result);
        for (List<Integer> subset : result) {
            System.out.println(subset);
        }
    }

    static void subset(int num[],  int index , List<Integer> path, List<List<Integer>> result) {
        result.add(new ArrayList<>(path));
        //this wont work. result.add(path);  we need always new list
        for( int i = index; i < num.length; i++) {
          path.add(num[i]);
          subset(num, i +1 , path, result);
          path.remove(path.size() - 1);
      }
    }


     static void main1(String[] args) {
         int[] nums = {2, 15, 9};
         List<List<Integer>> result = new ArrayList<>();
         subset(nums, result);
         // print
         for (List<Integer> subset : result) {
             System.out.println(subset);
         }
     }

    static void subset(int nums[], List<List<Integer>> result) {
        //total number of subset for nums size = n is  2^n


        int total = 1 << nums.length;  // 2^n
        for (int mask = 0; mask < total; mask++) {
            List<Integer> subset = new ArrayList<>();
            for (int i = 0; i < nums.length; i++) {
                // check if ith bit is set in mask, if yes include
                if ((mask & (1 << i)) != 0) {
                    subset.add(nums[i]);
                }
            }
            result.add(subset);
        }


    }
   /*        backtrace       bit mask
    Time	O(n·2^n)	    O(n·2^n)
    Space   O(n) (stack)	O(n)

    both are same but back trace does
    Backtracking = controlled search (can stop early)
    Bitmask      = blind enumeration (checks everything)
    */

    }






