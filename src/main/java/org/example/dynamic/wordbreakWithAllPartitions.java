package org.example.dynamic;

import java.util.*;

/**
 * string "catsand" [ dic: cat,cats,sand,and,hfh]
 * segment1: [cat, sand]
 * segment2  [cats,and]
 * previous wWordBreak with DP can only tess whethet it can be segmented or not and not all segmets
 * for all segmet we are going to use dfs with mnemonic
 * <p>
 * walk through for
 * string catsand  dic ( cat,cats, sand, and,]
 * <p>
 * String positions for "catsand"
 * c  a  t  s  a  n  d
 * 0  1  2  3  4  5  6
 * <p>
 * dfs(0)
 * │
 * ├── "cat" ✅ → dfs(3)  [remaining: "sand"]
 * │               │
 * │               ├── "s"    ❌
 * │               ├── "sa"   ❌
 * │               ├── "san"  ❌
 * │               └── "sand" ✅ → dfs(7) → END! return [""]
 * │                             combine → "sand"
 * │               C: memo[3] = ["sand"]
 * │               combine → "cat sand"
 * │
 * ├── "cats" ✅ → dfs(4)  [remaining: "and"]
 * │               │
 * │               ├── "a"   ❌
 * │               ├── "an"  ❌
 * │               └── "and" ✅ → dfs(7) → CACHED! return [""]
 * │                             combine → "and"
 * │               C: memo[4] = ["and"]
 * │               combine → "cats and"
 * │
 * C: memo[0] = ["cat sand", "cats and"]
 * Result → ["cat sand", "cats and"]
 * <p>
 * <p>
 * <p>
 * <p>
 * String positions for "catsandcat"
 * c  a  t  s  a  n  d  c  a  t
 * 0  1  2  3  4  5  6  7  8  9
 * <p>
 * Tree for "catsandcat"
 * dfs(0)
 * │
 * ├── "cat" ✅ → dfs(3)  [remaining: "sandcat"]
 * │               │
 * │               ├── "s"       ❌
 * │               ├── "sa"      ❌
 * │               ├── "san"     ❌
 * │               ├── "sand" ✅ → dfs(7)  [remaining: "cat"]
 * │               │               │
 * │               │               ├── "c"   ❌
 * │               │               ├── "ca"  ❌
 * │               │               └── "cat" ✅ → dfs(10) → END! return [""]
 * │               │                             combine → "cat"
 * │               │               C: memo[7] = ["cat"]
 * │               │               combine → "sand cat"
 * │               ├── "sandc"    ❌
 * │               ├── "sandca"   ❌
 * │               └── "sandcat"  ❌
 * │               C: memo[3] = ["sand cat"]
 * │               combine → "cat sand cat"
 * │
 * ├── "cats" ✅ → dfs(4)  [remaining: "andcat"]
 * │               │
 * │               ├── "a"   ❌
 * │               ├── "an"  ❌
 * │               ├── "and" ✅ → dfs(7) → ALREADY CACHED! ["cat"] ← REUSE!
 * │               │             combine → "and cat"
 * │               ├── "andc"  ❌
 * │               ├── "andca" ❌
 * │               └── "andcat"❌
 * │               C: memo[4] = ["and cat"]
 * │               combine → "cats and cat"
 * │
 * C: memo[0] = ["cat sand cat", "cats and cat"]
 * Result → ["cat sand cat", "cats and cat"]
 *
 *
 */
public class wordbreakWithAllPartitions {


    static Set<String> wordSet;
    static Map<Integer, List<String>> memo;

    public static List<String> wordBreak(String s, List<String> wordDict) {
        wordSet = new HashSet<>(wordDict);
        memo = new HashMap<>();
        return dfs(s, 0);
    }

    private static List<String> dfs(String s, int index) {
        if (memo.containsKey(index)) {
            System.out.println("  REUSING memo[" + index + "] = " + memo.get(index));
            return memo.get(index);
        }

        List<String> results = new ArrayList<>();

        if (index == s.length()) {
            results.add("");
            return results;
        }

        for (int end = index + 1; end <= s.length(); end++) {
            String word = s.substring(index, end);
            if (wordSet.contains(word)) {
                System.out.println("  found word: \"" + word + "\" at index " + index + "-" + end);
                List<String> subResults = dfs(s, end);
                for (String sub : subResults) {
                    if (sub.isEmpty()) {
                        results.add(word);
                    } else {
                        results.add(word + " " + sub);
                    }
                }
            }
        }

        System.out.println("  caching memo[" + index + "] = " + results);
        memo.put(index, results);
        return results;
    }

    public static void main(String[] args) {

        List<String> dict = Arrays.asList("cat", "cats", "sand", "and");

        // Example 1
        System.out.println("=== Example 1: catsand ===");
        List<String> result1 = wordBreak("catsand", dict);
        System.out.println("Result: " + result1);

        System.out.println();

        // Example 2
        System.out.println("=== Example 2: catsandcat ===");
        List<String> result2 = wordBreak("catsandcat", dict);
        System.out.println("Result: " + result2);
    }
}