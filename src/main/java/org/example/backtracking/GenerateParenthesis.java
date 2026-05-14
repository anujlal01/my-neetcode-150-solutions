package org.example.backtracking;

import java.util.ArrayList;
import java.util.List;

/**
 * Given n pairs of parentheses, write a function to generate all combinations of well-formed parentheses.
 * <p>
 * Feels like mismatch for the pattern satck
 * <p>
 * Example 1:
 * <p>
 * Input: n = 3
 * Output: ["((()))","(()())","(())()","()(())","()()()"]
 * Example 2:
 * <p>
 * Input: n = 1
 * Output: ["()"]
 */
public class GenerateParenthesis {

 /*   Backtracking
- add '(' always and add ')' only if count('(') > count(')')
- add the string into the result when count('(') > count(')') && count('(') == n
- base case: count('(') > n || count(')') > n
*/


    public static List<String> generateParenthesis(int n) {
        List<String> result = new ArrayList<>();
        backtrack(n, 0,0, new StringBuilder(), result);
        return result;
    }

    private static void backtrack(int n, int open , int close , StringBuilder path,
                            List<String> result) {

        // base case: valid full-length string
       /* if (path.length() == 2 * n) {
            result.add(path.toString());
            return;
        }*/

        if(open > n || close > n)
            return;
        if(open == close && open == n) {
            result.add(path.toString());
            return;
        }

        // add '(' if we still have some left
        if (open < n) {
            path.append('(');
            backtrack(n, open+1, close, path, result);
            path.deleteCharAt(path.length() - 1); // undo (backtrack)
        }

        // add ')' only if it won’t break validity
        if (close < open) {
            path.append(')');
            backtrack(n, open, close+1, path, result);
            path.deleteCharAt(path.length() - 1); // undo (backtrack)
        }
    }

    public static void main(String[] args) {
        int n = 3;

        List<String> result = generateParenthesis(n);

        System.out.println(result);
    }
}
