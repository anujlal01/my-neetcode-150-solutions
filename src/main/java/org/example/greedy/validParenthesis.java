package org.example.greedy;

/*
Given a string s containing only three types of characters: '(', ')' and '*', return true if s is valid.

The following rules define a valid string:

Any left parenthesis '(' must have a corresponding right parenthesis ')'. Any right parenthesis ')' must have a corresponding left parenthesis '('. Left parenthesis '(' must go before the corresponding right parenthesis ')'. '*' could be treated as a single right parenthesis ')' or a single left parenthesis '(' or an empty string "".

Example 1:

Input: s = "()"
Output: true
Example 2:

Input: s = "(*)"
Output: true
Example 3:

Input: s = "(*))"
Output: true
 */
public class validParenthesis {
    /*
    At any index, we don’t know exactly what * is, so we track:

low → minimum possible open '(' count
high → maximum possible open '(' count
Why a range?

Because * can be:

'(' → increases open count
')' → decreases open count
'' → no effect

So instead of picking one, we keep all possibilities compressed into a range.

Rules per character
1. If '('
low++
high++
2. If ')'
low--
high--


If '*'
low--   // if '*' acts like ')'
high++  // if '*' acts like '('
Important Corrections
1. high must never go below 0

If:

high < 0

👉 Too many ) → invalid immediately

2. low must not go below 0

If:

low < 0 → set low = 0

Because:

Minimum open parentheses can't be negativ

At the end:

low == 0 → valid

Meaning:

There exists at least one interpretation where all parentheses are matched

Walkthrough Example
Input:
s = "(*))"
Start:
low = 0, high = 0
i = 0 → '('
low = 1
high = 1
i = 1 → '*'
low = 1 - 1 = 0
high = 1 + 1 = 2

Range = [0, 2]

i = 2 → ')'
low = 0 - 1 = -1 → reset to 0
high = 2 - 1 = 1

Range = [0, 1]

i = 3 → ')'
low = 0 - 1 = -1 → reset to 0
high = 1 - 1 = 0

Range = [0, 0]

End:
low == 0 → valid
Intuition (Very Important)
high = “best case (max opens possible)”
low = “worst case (min opens possible)”

     */


    /**
     * Greedy solution using range [low, high]
     * <p>
     * low  = minimum possible number of open '('
     * high = maximum possible number of open '('
     */
    public static boolean checkValidString(String s) {
        int low = 0;   // minimum open '(' possible
        int high = 0;  // maximum open '(' possible

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            if (c == '(') {
                // Must increase open count
                low++;
                high++;
            } else if (c == ')') {
                // Must decrease open count
                low--;
                high--;
            } else { // c == '*'
                // '*' can be '(', ')' or empty
                low--;    // if treated as ')'
                high++;   // if treated as '('
            }

            // If high < 0 → too many ')'
            if (high < 0) {
                return false;
            }

            // low cannot go below 0 (minimum open count can't be negative)
            if (low < 0) {
                low = 0;
            }
        }

        // If low == 0 → valid configuration exists
        return low == 0;
    }

    public static void main(String[] args) {
        String s1 = "()";
        String s2 = "(*)";
        String s3 = "(*))";
        String s4 = "(*()(";

        System.out.println(s1 + " → " + checkValidString(s1)); // true
        System.out.println(s2 + " → " + checkValidString(s2)); // true
        System.out.println(s3 + " → " + checkValidString(s3)); // true
        System.out.println(s4 + " → " + checkValidString(s4)); // false
    }
}
