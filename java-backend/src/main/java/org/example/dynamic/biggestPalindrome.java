package org.example.dynamic;

import java.util.ArrayList;
import java.util.List;

/**
 * this explain why we need to do even as well as odd center
 * example r a c e c a r is for odd and a b b a is for even
 * when we select center we dont know whether palendorm is ordd or even so we check for both even and odd
 *
 * The Core Idea
 * A palindrome reads the same forwards and backwards. The key insight of this algorithm is:
 * every palindrome has a center, and it expands symmetrically outward from that center.
 * So instead of checking every possible substring (which is slow), we plant a flag at each possible center and
 * ask: "How far can I expand left and right while the characters still match?"
 *
 * The Tricky Part – Two Types of Centers
 * This is the most important thing to understand before anything else.
 * Palindromes come in two flavors:
 * Odd-length – have a single middle character
 * r a c e c a r
 *       ↑
 *     center
 * Even-length – have a "gap" between two middle characters
 * a b b a
 *    ↑↑
 *  center gap
 * So for a string of length n, there are 2n - 1 possible centers — n single characters + n-1 gaps between characters.
 * We must check both types.
 *
 * The Expansion Logic
 * Once you pick a center, you place two pointers — one going left, one going right — and keep expanding as long as:
 *
 * Both pointers are still within the string boundaries
 * The character on the left equals the character on the right
 *
 * The moment either condition breaks, you stop. The longest stretch before stopping is your palindrome for that center.
 *
 * Example 1 – Odd Length: "racecar"
 * Index:  0  1  2  3  4  5  6
 * Char:   r  a  c  e  c  a  r
 * We try center at index 3 (character e):
 * StepLeft pointerRight pointerCharactersMatch?Start33eseedExpand24c … c✅Expand15a … a✅Expand06r … r✅Expand-17out of bounds❌ stop
 * We went from index 0 to 6 → the whole word "racecar" is the answer ✅
 *
 * Example 2 – Even Length: "abba"
 * Index:  0  1  2  3
 * Char:   a  b  b  a
 * We try the gap between index 1 and 2 (between the two bs):
 * StepLeft pointerRight pointerCharactersMatch?Start12b … b✅ seedExpand03a … a✅Expand-14out of bounds❌ stop
 * We went from index 0 to 3 → "abba" is the answer ✅
 *
 * Example 3 – Multiple Candidates: "babad"
 * Index:  0  1  2  3  4
 * Char:   b  a  b  a  d
 * We try every center and track the longest result:
 *
 * Center 0 (b) → just "b", length 1
 * Center 1 (a) → expand: b…b ✅ → gives "bab", length 3
 * Center 2 (b) → expand: a…a ✅ → then b…? → out of bounds → gives "aba", length 3
 * Center 3 (a) → expand: b…d ❌ immediately → just "a", length 1
 * Center 4 (d) → just "d", length 1
 * All gaps → nothing longer than length 2
 *
 * Winner: "bab" (or "aba" — both length 3) ✅
 *
 * The Overall Flow (Plain English)
 *
 * Walk through every position in the string
 * At each position, run two expansions — one treating it as an odd-center, one as an even-center (gap)
 * Keep a running record of the longest palindrome found so far
 * After visiting all centers, return the longest one
 *
 *
 * The algorithm is O(n²) time, O(1) space.
 *
 */
public class biggestPalindrome {

    public static String longestPalindrome(String s) {
        if (s == null || s.length() < 1) return "";

        String best = "";

        for (int i = 0; i < s.length(); i++) {

            // Try odd-length palindrome (single character center)
            String odd = expand(s, i, i);

            // Try even-length palindrome (gap between i and i+1)
            String even = expand(s, i, i + 1);

            // Update best if we found something longer
            if (odd.length() > best.length()) {
                best = odd;
            }
            if (even.length() > best.length()) {
                best = even;
            }
        }

        return best;
    }

    private static String expand(String s, int left, int right) {

        // Keep expanding as long as:
        // 1. We are within bounds
        // 2. Characters on both sides match
        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {
            left--;   // move left pointer outward
            right++;  // move right pointer outward
        }

        // When we exit the loop, left and right have gone ONE step too far
        // So the actual palindrome is from left+1 to right-1
        return s.substring(left + 1, right);
    }

    public static void main(String[] args) {
        System.out.println(longestPalindrome("dgsghjajhgkiol")); // → "ghjajhg"
        System.out.println(longestPalindrome("babad"));          // → "bab"
        System.out.println(longestPalindrome("racecar"));        // → "racecar"
        System.out.println(longestPalindrome("abba"));           // → "abba"
    }


    //count of palindromes
    private int count = 0;

    public int countSubstrings(String s) {
        for (int i = 0; i < s.length(); i++) {
            expandCount(s, i, i);       // Odd-length: center at i
            expandCount(s, i, i + 1);   // Even-length: center between i and i+1
        }
        return count;
    }

    private void expandCount(String s, int l, int r) {
        while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) {
            count++;
            l--;
            r++;
        }
    }

    private List<String> result = new ArrayList<>();

    public List<String> getAllPalindromes(String s) {
        for (int i = 0; i < s.length(); i++) {
            expandAndCollect(s, i, i);       // Odd-length
            expandAndCollect(s, i, i + 1);   // Even-length
        }
        return result;
    }

    private void expandAndCollect(String s, int l, int r) {
        while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) {
            result.add(s.substring(l, r + 1));
            l--;
            r++;
        }
    }
}


