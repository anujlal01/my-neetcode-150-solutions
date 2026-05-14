package org.example.dynamic;

/*
Given two strings text1 and text2, return the length of their longest common subsequence. If there is no common subsequence, return 0.

A subsequence of a string is a new string generated from the original string with some characters (can be none) deleted without changing the relative order of the remaining characters.

For example, "ace" is a subsequence of "abcde". A common subsequence of two strings is a subsequence that is common to both strings.

Example 1:

Input: text1 = "abcde", text2 = "ace"
Output: 3
Explanation: The longest common subsequence is "ace" and its length is 3.
Example 2:

Input: text1 = "abc", text2 = "abc"
Output: 3
Explanation: The longest common subsequence is "abc" and its length is 3.
Example 3:

Input: text1 = "abc", text2 = "def"
Output: 0
Explanation: There is no such common subsequence, so the result is 0.
 */

import java.util.ArrayList;
import java.util.List;

public class longestCommonSubsequenceDP {
/*
At each position, we compare characters from both strings. There are only two cases:
Case 1: Characters match — text1[i] == text2[j]

This character is part of the LCS
Move both pointers forward
1 + LCS(i+1, j+1)

Case 2: Characters don't match — text1[i] != text2[j]

Skip one character from either string, take the best result
max(LCS(i+1, j), LCS(i, j+1))

dp[i][j] = length of LCS of text1[0..i-1] and text2[0..j-1]


     ""  a  c  e
""    0  0  0  0
a     0  1  1  1
b     0  1  1  1
c     0  1  2  2
d     0  1  2  2
e     0  1  2  3


Answer = dp[5][3] = 3 ✓


 */

    // Returns only the length
    public static int lcs(String text1, String text2) {
        int m = text1.length();
        int n = text2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        return dp[m][n];
    }

    public static void main(String[] args) {
        System.out.println(lcs("abcde", "ace")); // 3
        System.out.println(lcs("abc", "abc"));   // 3
        System.out.println(lcs("abc", "def"));   // 0
    }
}




