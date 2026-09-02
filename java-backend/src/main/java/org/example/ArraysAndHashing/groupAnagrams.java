package org.example.ArraysAndHashing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class groupAnagrams {

    /*
    Given an array of strings strs, group the anagrams together. You can return the answer in any order.


    An Anagram is a word or phrase formed by rearranging the letters of a different word or phrase,
    typically using all the original letters exactly once.

            Example 1:
    Input: strs = ["eat","tea","tan","ate","nat","bat"]
    Output: [["bat"],["nat","tan"],["ate","eat","tea"]]

    Example 2:
    Input: strs = [""]
    Output: [[""]]

     */
    public static List<List<String>>  getGroupAnagrams(String[] strs) {

        /*
        Since there are only 26 letters, represent each word as a count of its letters:
        "eat" → [1,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0]
                 a       e                             t
"tea" → [1,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0]
Same array → same key → same group. No sorting needed.

So after processing ["eat","tea","tan","ate","nat","bat"], the map internally looks like:
"#1#0..#1..#1.." → ["eat", "tea", "ate"]
"#0#0..#1..#2.."  (a,n,t counts) → ["tan", "nat"]
"#1#1..#1.."      (a,b,t counts) → ["bat"]

         */
        List<List<String>> result = new ArrayList<>();
        Map<String, List<String>> map = new HashMap<>();
        for (String str : strs) {
            int[] charBit= new int[26];
            for (int i = 0; i < str.length(); i++) {
                charBit[str.charAt(i) - 'a']++;
            }
            StringBuilder key = new StringBuilder();
            for (int n : charBit)
                key.append('#').append(n);

            map.computeIfAbsent(key.toString(), k -> new ArrayList<>())
                    .add(str);
        }
      return new ArrayList<>(map.values());
    }

    public static void main(String[] args) {
        groupAnagrams sol = new groupAnagrams();

        System.out.println(groupAnagrams.getGroupAnagrams(
                new String[]{"eat","tea","tan","ate","nat","bat"}
        ));  // [[bat],[nat,tan],[ate,eat,tea]]

        System.out.println(sol.getGroupAnagrams(
                new String[]{""}
        ));  // [[""]]
    }


}
