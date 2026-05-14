package org.example.dynamic;


import java.util.*;

public class longestCommonSubsequencePathDFS {

    /*
    Backtracking Logic
Starting at dp[m][n], work backwards:
if text1[i-1] == text2[j-1]  → this char is part of LCS, go diagonal (i-1, j-1)
else if dp[i-1][j] > dp[i][j-1]  → go up (i-1, j)
else                               → go left (i, j-1)


    ""  a  c  e
""    0  0  0  0
a     0  1  1  1
b     0  1  1  1
c     0  1  2  2
d     0  1  2  2
e     0  1  2  3

Trace for "abcde" and "ace":
dp[5][3] = 3 → 'e' matches → take 'e', go to dp[4][2]
dp[4][2] = 2 → 'd'!='c'  → dp[3][2]=2 vs dp[4][1]=1 → go up dp[3][2]
dp[3][2] = 2 → 'c' matches → take 'c', go to dp[2][1]
dp[2][1] = 1 → 'b'!='a'  → dp[1][1]=1 vs dp[2][0]=0 → go up dp[1][1]
dp[1][1] = 1 → 'a' matches → take 'a', go to dp[0][0]
dp[0][0] = 0 → stop

     */

    public static int[] lcsCountAndSequence(String text1, String text2) {
        int m = text1.length();
        int n = text2.length();
        int[][] dp = new int[m + 1][n + 1];

        // Fill the table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        // Backtrack to find sequence
        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                sb.append(text1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] > dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }

        String sequence = sb.reverse().toString();
        int count = dp[m][n];

        System.out.println("Count: " + count);
        System.out.println("Sequence: " + (sequence.isEmpty() ? "none" : sequence));

        return new int[]{count};  // return count; sequence printed above
    }

    public static void main(String[] args) {
        lcsCountAndSequence("abcde", "ace");
        System.out.println();
        lcsCountAndSequence("abc", "abc");
        System.out.println();
        lcsCountAndSequence("abc", "def");
    }
}
