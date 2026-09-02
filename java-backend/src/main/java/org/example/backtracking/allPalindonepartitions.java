package org.example.backtracking;

import java.util.ArrayList;
import java.util.List;
/*
Palindrome Partitioning — LeetCode #131.
input string s,
return all possible ways to split it such that every substring in the partition is a palindrome.
 */
public class allPalindonepartitions {

    public static void main(String[] args) {
        String s = "level";

        /**
         * s = "aab"
         *
         * All palindrome partitions:
         *
         * ["a","a","b"] → splits: "a" | "a" | "b"
         * ["aa","b"] → splits: "aa" | "b"
         *
         *
         * s = "level"
         *
         * Palindrome partitions:
         *
         * ["l","e","v","e","l"] → splits every single character
         * ["l","eve","l"] → splits "l" | "eve" | "l"
         * ["level"] → no split, whole string is a palindrome
         *
         *
         *
         *
         *
         * Time complexity:
         * Worst case: exponential O(2^(n-1)) because every split is possible.
         * Space complexity:
         * O(n) recursion stack + storing results.
         */

        List<List<String>> result = new ArrayList<>();
        partition(s, 0, new ArrayList<>(), result);

        for (List<String> list : result) {
            System.out.println(list);
        }
    }

    static void partition(String s, int index,
                          List<String> path,
                          List<List<String>> result) {
        // base case: reached end of string
        if (index == s.length()) {
            result.add(new ArrayList<>(path));
            return;
        }

        // try all substrings starting from index
        for (int i = index; i < s.length(); i++) {

            // check if substring is palindrome
            if (isPalindrome(s, index, i)) {

                // choose
                path.add(s.substring(index, i + 1));

                // explore
                partition(s, i + 1, path, result);

                // backtrack
                path.remove(path.size() - 1);
            }
        }
    }

    // helper function to check palindrome
    static boolean isPalindrome(String s, int left, int right) {
        while (left < right) {
            if (s.charAt(left) != s.charAt(right)) return false;
            left++;
            right--;
        }
        return true;
    }
}
