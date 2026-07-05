package org.example.dynamic;

import java.util.List;
import java.util.Arrays;

public class WordBreak {

    /**
     *
     * Given a string s and a dictionary of strings wordDict, return true
     * if s can be segmented into a space-separated sequence of one or more dictionary words.
     * <p>
     * Note that the same word in the dictionary may be reused multiple times in the segmentation.
     * <p>
     * Example 1:
     * <p>
     * Input: s = "leetcode", wordDict = ["leet","code"]
     * Output: true
     * Explanation: Return true because "leetcode" can be segmented as "leet code".
     * Example 2:
     * <p>
     * Input: s = "applepenapple", wordDict = ["apple","pen"]
     * Output: true
     * Explanation: Return true because "applepenapple" can be segmented as "apple pen apple".
     * Note that you are allowed to reuse a dictionary word.
     * Example 3:
     * <p>
     * Input: s = "catsandog", wordDict = ["cats","dog","sand","and","cat"]
     * Output: false
     *
     *
     * For every position i, you ask:
     *
     * "Is there any word in the dictionary that ENDS here, and whose START position is already reachable?"
     *
     * In other words, for a word of length L ending at position i:
     * if dp[i - L] is true        ← start of word was reachable
     * AND s[i-L .. i] == word     ← the characters match the word
     * THEN dp[i] = true           ← this position is now reachable!
     *
     * reason dp[i - L]  si required if we do that first we mach abc and c is already consumed an di fwe dont do thsi check the cdef will also match
     *
     * s = "abcdef"
     * wordDict = ["abc", "cdef"]
     *
     * Special Cases
     * Reusing words → no problem, because we check every position independently, and the same word can match at different positions.
     * Overlapping words → handled naturally, because we check ALL words at EVERY position.
     * No match anywhere → dp[n] stays false → return false.
     *
     * Create dp array of size n+1, all false
     * 2. Set dp[0] = true  (empty string start point)
     * 3. For every position i from 1 to n:
     *      For every word in dictionary:
     *          L = word length
     *          if i >= L
     *          AND dp[i - L] == true
     *          AND s.substring(i-L, i).equals(word):
     *              dp[i] = true
     *              break  (no need to check more words)
     * 4. Return dp[n]
     *
     * example walk through
     *
     * Walkthrough 2: s = "catsandog", wordDict = ["cats","dog","sand","and","cat"]
     * Position: 0  1  2  3  4  5  6  7  8  9
     * dp:       T  F  F  F  F  F  F  F  F  F
     * Position 3 — "cat"
     *
     * Try "cat" (length 3): dp[0]=T ✅ + s[0..3]="cat" ✅ → Match!
     *
     * dp[3] = true
     * Position 4 — "cats"
     *
     * Try "cats" (length 4): dp[0]=T ✅ + s[0..4]="cats" ✅ → Match!
     *
     * dp[4] = true
     * Position: 0  1  2  3  4  5  6  7  8  9
     * dp:       T  F  F  T  T  F  F  F  F  F
     * Position 7 — "catsand" or "catsdog"?
     *
     * Try "and" (length 3): dp[7-3]=dp[4]=true ✅ + s[4..7]="san"=="and"? ❌
     * Try "sand" (length 4): dp[7-4]=dp[3]=true ✅ + s[3..7]="sand"=="sand" ✅ → Match!
     *
     * dp[7] = true
     *
     * Position 9 — "catsandog"
     *
     * Try "dog" (length 3): dp[9-3]=dp[6]=false ❌
     * Try "and" (length 3): dp[9-3]=dp[6]=false ❌
     * Try "cats" (length 4): dp[9-4]=dp[5]=false ❌
     * Try "sand" (length 4): dp[9-4]=dp[5]=false ❌
     * Try "cat" (length 3): dp[9-3]=dp[6]=false ❌
     *
     * dp[9] = false — nobody can reach the end!
     * Final Answer = dp[9] = false ✅
     *
     *
     *
     */


    public static boolean wordBreak(String s, List<String> wordDict) {
        int n = s.length();
        boolean[] dp = new boolean[n + 1];

        // Base case: empty string start is always reachable
        dp[0] = true;

        for (int i = 1; i <= n; i++) {
            for (String word : wordDict) {
                int L = word.length();

                // Check:
                // 1. word fits ending at position i
                // 2. start of word was reachable
                // 3. characters actually match
                if (i >= L
                        && dp[i - L]
                        && s.substring(i - L, i).equals(word)) {
                    dp[i] = true;
                    break; // no need to try more words
                }
            }
        }

        return dp[n];
    }

    // ----------------------------------------------------------------
    // Helper
    // ----------------------------------------------------------------
    static void check(String label, boolean expected, boolean actual) {
        String status = (actual == expected) ? "PASS ✓" : "FAIL ✗";
        System.out.printf("%-50s → expected: %-5s got: %-5s [%s]%n",
                label, expected, actual, status);
    }

    // ----------------------------------------------------------------
    // Test Cases
    // ----------------------------------------------------------------
    public static void main(String[] args) {

        System.out.println("=== Word Break Tests ===\n");

        // ── Test 1: Basic two-word split ─────────────────────────────
        check("Test 1:  leetcode        [leet, code]",
                true,
                wordBreak("leetcode", Arrays.asList("leet", "code")));

        // ── Test 2: Reusing a word ────────────────────────────────────
        check("Test 2:  applepenapple  [apple, pen]",
                true,
                wordBreak("applepenapple", Arrays.asList("apple", "pen")));

        // ── Test 3: Impossible segmentation ──────────────────────────
        check("Test 3:  catsandog      [cats,dog,sand,and,cat]",
                false,
                wordBreak("catsandog", Arrays.asList("cats", "dog", "sand", "and", "cat")));

        // ── Test 4: Single character match ───────────────────────────
        check("Test 4:  a              [a]",
                true,
                wordBreak("a", Arrays.asList("a")));

        // ── Test 5: Single character no match ────────────────────────
        check("Test 5:  b              [a]",
                false,
                wordBreak("b", Arrays.asList("a")));

        // ── Test 6: Word reused many times ───────────────────────────
        check("Test 6:  aaaaaa         [a, aa, aaa]",
                true,
                wordBreak("aaaaaa", Arrays.asList("a", "aa", "aaa")));

        // ── Test 7: Overlapping words, correct one wins ───────────────
        // "cars" can be split as "car"+"s"? No — "s" not in dict
        // but "cars" itself is → true
        check("Test 7:  cars           [car, ca, cars]",
                true,
                wordBreak("cars", Arrays.asList("car", "ca", "cars")));

        // ── Test 8: Needs backtracking ────────────────────────────────
        // "aaab" — try aaa+b? b not in dict. aa+ab? no. a+a+ab? no.
        check("Test 8:  aaab           [a, aa, aaa]",
                false,
                wordBreak("aaab", Arrays.asList("a", "aa", "aaa")));

        // ── Test 9: Entire string is one word ─────────────────────────
        check("Test 9:  hello          [hello]",
                true,
                wordBreak("hello", Arrays.asList("hello")));

        // ── Test 10: Empty dictionary ─────────────────────────────────
        check("Test 10: abc            []",
                false,
                wordBreak("abc", Arrays.asList()));
    }


}

