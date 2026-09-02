package org.example.ArraysAndHashing;

/*
An anagram is a word or phrase formed by rearranging the letters of another word or phrase,
typically using all the original letters exactly once.
 */
public class validAnagram {
/*
Frequency count array ← better
One pass through s: increment count
One pass through t: decrement count
If all counts = 0 → anagram

Time: O(n)  Space: O(1) — fixed 26-char array
 */


    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) return false;

        int[] count = new int[26];  // one slot per letter a-z

        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - 'a']++;  // increment for s
            count[t.charAt(i) - 'a']--;  // decrement for t
        }

        for (int c : count)
            if (c != 0) return false;  // mismatch found

        return true;
    }
}
