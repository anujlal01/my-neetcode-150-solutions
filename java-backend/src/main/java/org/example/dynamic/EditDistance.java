package org.example.dynamic;

public class EditDistance {

    /*
    minimum step required to convert s1 into s2
    dp[i][j] = minimum operations to convert
           word1[0..i-1] → word2[0..j-1]

    if characters match:
        word1[i-1] == word2[j-1]
        dp[i][j] = dp[i-1][j-1]
    If different:
        dp[i][j] = 1 + min(    dp[i-1][j],     // delete
                             dp[i][j-1],     // insert
                             dp[i-1][j-1]    // replace)

📐
🧱 Base Cases
dp[0][j] = j → insert all characters
dp[i][0] = i → delete all characters



🚀 Algorithm


Create dp[m+1][n+1]
Initialize base cases
Fill table row by row
Answer = dp[m][n]

Take the minimum cost path.
⏱ Complexity
Time: O(m * n)
Space: O(m * n)
(can optimize to O(n) with rolling array)
🧪 Example
word1 = "horse"
word2 = "ros"

Lengths:

m = 5, n = 3
DP table size = (6 × 4)
🧱 Step 1: Initialize DP Table

dp[i][j] = min operations to convert word1[0..i-1] → word2[0..j-1]

Base cases:
First row (i=0): convert "" → "ros" → insert all
First column (j=0): convert "horse" → "" → delete all
      ""   r   o   s
""    0    1   2   3
h     1
o     2
r     3
s     4
e     5
🔄 Step 2: Fill the Table

We fill row by row.

👉 Row 1 (i=1, "h")

Compare "h" with "r","o","s"

(1,1): h vs r ❌
dp[1][1] = 1 + min(
    dp[0][1]=1,   // delete
    dp[1][0]=1,   // insert
    dp[0][0]=0    // replace
) = 1
(1,2): h vs o ❌
= 1 + min(2,1,1) = 2
(1,3): h vs s ❌
= 1 + min(3,2,2) = 3

      ""   r   o   s
""    0    1   2   3
h     1    1   2   3

👉 Row 2 (i=2, "ho")
(2,1): o vs r ❌
= 1 + min(1,2,1) = 2
(2,2): o vs o ✅
dp[2][2] = dp[1][1] = 1
(2,3): o vs s ❌
= 1 + min(3,1,2) = 2

      ""   r   o   s
""    0    1   2   3
h     1    1   2   3
o     2    2   1   2

👉 Row 3 (i=3, "hor")
(3,1): r vs r ✅
dp[3][1] = dp[2][0] = 2
(3,2): r vs o ❌
= 1 + min(1,2,2) = 2
(3,3): r vs s ❌
= 1 + min(2,2,1) = 2

      ""   r   o   s
""    0    1   2   3
h     1    1   2   3
o     2    2   1   2
r     3    2   2   2

👉 Row 4 (i=4, "hors")
(4,1): s vs r ❌
= 1 + min(2,4,3) = 3
(4,2): s vs o ❌
= 1 + min(2,3,2) = 3
(4,3): s vs s ✅
dp[4][3] = dp[3][2] = 2

      ""   r   o   s
""    0    1   2   3
h     1    1   2   3
o     2    2   1   2
r     3    2   2   2
s     4    3   3   2

👉 Row 5 (i=5, "horse")
(5,1): e vs r ❌
= 1 + min(3,5,4) = 4
(5,2): e vs o ❌
= 1 + min(3,4,3) = 4
(5,3): e vs s ❌
= 1 + min(2,4,3) = 3

✅ Final DP Table
      ""   r   o   s
""    0    1   2   3
h     1    1   2   3
o     2    2   1   2
r     3    2   2   2
s     4    3   3   2
e     5    4   4   3

🔁 Space Optimization (Important)
Only previous row is needed:
int[] prev = new int[n + 1];int[] curr = new int[n + 1];
     */

    public int minDistance(String word1, String word2) {
        int m = word1.length();
        int n = word2.length();


        //m+1 = row    word1 will be vertical and word2 = horizontal
        //n+1 = columns
        int[][] dp = new int[m + 1][n + 1];

        // Base cases
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {

                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1]; // no cost
                } else {
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j],      // delete
                            Math.min(
                                    dp[i][j - 1],  // insert
                                    dp[i - 1][j - 1] // replace
                            )
                    );
                }
            }
        }

        return dp[m][n];
    }
}