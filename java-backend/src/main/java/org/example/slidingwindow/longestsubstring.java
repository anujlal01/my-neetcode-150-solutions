package org.example.slidingwindow;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.*;

/*
Given a string s, find the length of the longest substring without repeating characters.
ie Longest substring (continuous) with all unique characters
Example 1:

Input: s = "abcabcbb"
Output: 3
Explanation: The answer is "abc", with the length of 3.
Example 2:

Input: s = "bbbbb"
Output: 1
Explanation: The answer is "b", with the length of 1.
Example 3:

Input: s = "pwwkew"
Output: 3
Explanation: The answer is "wke", with the length of 3.
Notice that the answer must be a substring, "pwke" is a subsequence and not a substring.
 */
public class longestsubstring {

    /*
    We maintain a window:

[left .... right]

Such that:

all characters inside window are unique
🧠 Key Insight

When we expand the window (right++):

If the character is not seen before in the window → safe, expand
If the character is duplicate → we must shrink from left until valid again
⚙️ Algorithm (High-level)
Use:
left pointer
right pointer
a set or map to track characters in current window
Iterate right from 0 → n-1:
If s[right] is not in window:
add it
update max length
If s[right] is already in window:
move left forward
remove characters until duplicate is gone

Walkthrough Example: "abcabcbb"
Step-by-step intuition:
Window grows: "a" → "ab" → "abc"
Now:
next char = 'a' (duplicate)
So:
shrink from left until 'a' is removed
New window:
"bca"
Continue...
     */


    public static int lengthOfLongestSubstring(String s) {
        Map<Character, Integer> map = new HashMap<>();
        int left = 0;
        int maxLength = 0;

        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);

            // If character seen before, move left pointer
            if (map.containsKey(c)) {
                left = Math.max(left, map.get(c) + 1);
            }

            map.put(c, right);

            int currentLength = right - left + 1;
            maxLength = Math.max(maxLength, currentLength);
        }

        return maxLength;
    }

    public static void main(String[] args) {
        String s1 = "abcabcbb";
        String s2 = "bbbbb";
        String s3 = "pwwkew";

        System.out.println(lengthOfLongestSubstring(s1)); // 3
        System.out.println(lengthOfLongestSubstring(s2)); // 1
        System.out.println(lengthOfLongestSubstring(s3)); // 3
    }
}