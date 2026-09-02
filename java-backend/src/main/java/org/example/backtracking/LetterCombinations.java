package org.example.backtracking;

import java.util.*;

/*
Given a string containing digits from 2-9 inclusive, return all possible letter combinations that
the number could represent. Return the answer in any order.
A mapping of digit to letters (just like on the telephone buttons) is given below.
Note that 1 does not map to any letters.
        map.put('2', "abc");
        map.put('3', "def");
        map.put('4', "ghi");
        map.put('5', "jkl");
        map.put('6', "mno");
        map.put('7', "pqrs");
        map.put('8', "tuv");
        map.put('9', "wxyz");

Example 1:
Input: digits = "23"
Output: ["ad","ae","af","bd","be","bf","cd","ce","cf"]

Example 2:
Input: digits = ""
Output: []

Example 3:
Input: digits = "2"
Output: ["a","b","c"]
*/

public class LetterCombinations {

    public static void main(String[] args) {
        LetterCombinations solver = new LetterCombinations();

        String digits = "23"; // change to test
        List<List<Character>> result = solver.letterCombinations(digits);

        System.out.println("Input: " + digits);
        System.out.println("Output: " + result);
    }

    public List<List<Character>> letterCombinations(String digits) {
        List<List<Character>> result = new ArrayList<>();

        if (digits == null || digits.length() == 0) {
            return result;
        }

        Map<Character, String> map = new HashMap<>();
        map.put('2', "abc");
        map.put('3', "def");
        map.put('4', "ghi");
        map.put('5', "jkl");
        map.put('6', "mno");
        map.put('7', "pqrs");
        map.put('8', "tuv");
        map.put('9', "wxyz");

        backtrack(0, digits, new ArrayList<Character>(), result, map);

        return result;
    }

    private void backtrack(int index, String digits,
                           List<Character> path,
                           List<List<Character>> result,
                           Map<Character, String> map) {

        // base case
        if (index == digits.length()) {
            result.add(new ArrayList<>(path));
            return;
        }

        String letters = map.get(digits.charAt(index));

        for (char ch : letters.toCharArray()) {
            path.add(ch);              // choose
            backtrack(index + 1, digits, path, result, map); // explore
            path.remove(path.size() - 1); // un-choose
        }
    }
}