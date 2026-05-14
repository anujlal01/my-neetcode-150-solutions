package org.example.slidingwindow;

import java.util.HashMap;
import java.util.Map;

/**
 * Given two strings s and t of lengths m and n respectively, return the minimum window substring of s such that every character in t (including duplicates) is included in the window. If there is no such substring, return the empty string "".
 *
 * The testcases will be generated such that the answer is unique.
 *
 * A substring is a contiguous sequence of characters within the string.
 *
 * Example 1:
 *
 * Input: s = "ADOBECODEBANC", t = "ABC"
 * Output: "BANC"
 * Explanation: The minimum window substring "BANC" includes 'A', 'B', and 'C' from string t.
 * Example 2:
 *
 * Input: s = "a", t = "a"
 * Output: "a"
 * Explanation: The entire string s is the minimum window.
 */
public class MinimumWindowSubstring {

    /**
     * You expand the window to satisfy the requirement, and then shrink it to minimize it.
     *

     * Algorithm (High-level)
     * 1. Build frequency map need from t
     * 2. Use two pointers left = 0, right = 0
     * 3. Expand right:
     * 4. Add character to window
     * If frequency matches need, increment have
     * When have == required:
     * 5. Try shrinking from left
     * 6 Update minimum window if smaller
     * 7. Remove left char from window
     * 8 If condition breaks, decrement have
     * 9 Continue until right reaches end
     *
     * in the code,
     * a. window will have count of each char
     * b.
     * b: required: will be distinct cahracter
     * but have is statisfied only when window[char] >= need[char]
     *
     * s = "AAABBCABB"
     * t = "ABCB"
     * need map:
     * A:1, B:2, C:1
     * required = 3


    partial example is here
    able Legend
    L = left pointer
    R = right pointer
    have = how many chars satisfy required frequency
    Only showing A, B, C counts (ignore others)
    Full Trace
    Step	R	Char	Window (A,B,C)	have	Action
    1	    0	A	    (1,0,0)	        1	A satisfied
    2	    1	A	    (2,0,0)	        1	extra A
    3	    2	A	    (3,0,0)	        1	extra A
    4	    3	B	    (3,1,0)	        1	B not enough (need 2)
    5	    4	B	    (3,2,0)	        2	B satisfied
    6	    5	C	    (3,2,1)	        3	✅ VALID → start shrinking

     */

    public String minWindow(String s, String t) {
        if (s.length() < t.length()) return "";

        //frequency of each character needed
        Map<Character, Integer> need = new HashMap<>();
        //frequency of character in current window
        Map<Character, Integer> window = new HashMap<>();

        //get char count of string t
        for (char c : t.toCharArray()) {
            need.put(c, need.getOrDefault(c, 0) + 1);
        }

        int have = 0; //count of distinct charaacter and we will decrement only if complete count of each charater is reached
        //for example if
        int required = need.size();  // if t is AABC then need is {A:2,B1,C1} but required is 3 ie unique A,B,C

        int left = 0;
        int minLen = Integer.MAX_VALUE;
        int start = 0;

        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            //window will have count of each char.
            window.put(c, window.getOrDefault(c, 0) + 1);

            if (need.containsKey(c) &&
                    window.get(c).intValue() == need.get(c).intValue()) {
                //have is incremented only when window and need have same count
                have++;
            }

            // Try shrinking
            while (have == required) {
                // Update result
                if (right - left + 1 < minLen) {
                    minLen = right - left + 1;
                    start = left;
                }

                char leftChar = s.charAt(left);
                window.put(leftChar, window.get(leftChar) - 1);

                if (need.containsKey(leftChar) &&
                        window.get(leftChar) < need.get(leftChar)) {
                    have--;
                }

                left++;
            }
        }

        return minLen == Integer.MAX_VALUE ? "" : s.substring(start, start + minLen);
    }
}
