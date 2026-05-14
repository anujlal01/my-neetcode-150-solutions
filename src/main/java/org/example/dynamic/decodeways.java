package org.example.dynamic;

public class decodeways {
/*

String:   "2  2  6"
           |  |  |
s index:   0  1  2      ← string indices (0-based)
           |  |  |
dp index:  1  2  3      ← dp[i] = ways to decode first i characters

dp[0] = 1               ← base case (empty string), not tied to any character


At position i, we look back 1 digit and back 2 digits:

Rule 1 — Single digit (s[i-1] alone):

Valid if s[i-1] != '0' (since '0' has no mapping)
Add dp[i-1] to dp[i]

Rule 2 — Two digits (s[i-2..i-1] together):

Valid if the two-digit number is between 10 and 26
Add dp[i-2] to dp[i]


Walkthrough — "226"
String:  "2  2  6"
s-index:  0  1  2

Initialize:
dp = [1, 0, 0, 0]
      ↑
      dp[0] = 1 (base case)

i=1, reading s[0]='2':

  Single digit:
    s[0]='2' != '0' → valid
    dp[1] = dp[1] + dp[0]
    dp[1] = 0 + 1 = 1

  Two digit:
    i<2, skip

dp = [1, 1, 0, 0]

i=2, reading s[1]='2':

  Single digit:
    s[1]='2' != '0' → valid
    dp[2] = dp[2] + dp[1]
    dp[2] = 0 + 1 = 1

  Two digit:
    s[0]s[1] = "22" = 22 → in [10,26] → valid
    dp[2] = dp[2] + dp[0]
    dp[2] = 1 + 1 = 2

dp = [1, 1, 2, 0]

i=3, reading s[2]='6':

  Single digit:
    s[2]='6' != '0' → valid
    dp[3] = dp[3] + dp[2]
    dp[3] = 0 + 2 = 2

  Two digit:
    s[1]s[2] = "26" = 26 → in [10,26] → valid
    dp[3] = dp[3] + dp[1]
    dp[3] = 2 + 1 = 3

dp = [1, 1, 2, 3]

 */


    public static void main(String[] args) {


        System.out.println(numDecodings("12"));    // Expected: 2
        System.out.println(numDecodings("226"));   // Expected: 3
        System.out.println(numDecodings("06"));    // Expected: 0
        System.out.println(numDecodings("10"));    // Expected: 1
        System.out.println(numDecodings("11106")); // Expected: 2
    }


    public static int numDecodings(String s) {
        int n = s.length();
        int[] dp = new int[n + 1];
        dp[0] = 1;
        dp[1] = s.charAt(0) == '0' ? 0 : 1;

        for (int i = 2; i <= n; i++) {
            int oneDigit = s.charAt(i - 1) - '0';
            int twoDigit = Integer.parseInt(s.substring(i - 2, i));

            if (oneDigit >= 1)
                dp[i] += dp[i - 1];

            if (twoDigit >= 10 && twoDigit <= 26)
                dp[i] += dp[i - 2];
        }

        return dp[n];
    }
}

