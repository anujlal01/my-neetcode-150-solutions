package org.example.slidingwindow;
/*
You are given a string s and an integer k. You can choose any character of the string and change it to any other uppercase English character. You can perform this operation at most k times.

Return the length of the longest substring containing the same letter you can get after performing the above operations.

Example 1:

Input: s = "ABAB", k = 2
Output: 4
Explanation: Replace the two 'A's with two 'B's or vice versa.
Example 2:

Input: s = "AABABBA", k = 1
Output: 4
Explanation: Replace the one 'A' in the middle with 'B' and form "AABBBBA".
The substring "BBBB" has the longest repeating letters, which is 4.
 */
public class LongestRepeatingSubstring {

    /**
     * Use two pointers: left = 0
     * Maintain:
     * freq[26] → count of characters in window
     * maxFreq → max frequency of any character in window
     * Expand right pointer:
     * Update freq and maxFreq
     * If window invalid:
     * Shrink from left
     * Track max window length
     * ⚠️ Important Optimization
     *
     * We do NOT decrease maxFreq when shrinking.
     *
     * Why?
     *
     * Even if maxFreq becomes slightly outdated, it doesn't break correctness.
     * It just means we may allow a slightly larger window temporarily, but result remains valid.
     */
    public int characterReplacement(String s, int k) {
        int[] freq = new int[26];
        int left = 0;
        int maxFreq = 0;
        int maxLength = 0;

        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            freq[c - 'A']++;

            maxFreq = Math.max(maxFreq, freq[c - 'A']);

            // If invalid window, shrink
            while ((right - left + 1) - maxFreq > k) {
                freq[s.charAt(left) - 'A']--;
                left++;
            }

            maxLength = Math.max(maxLength, right - left + 1);
        }

        return maxLength;
    }
}
