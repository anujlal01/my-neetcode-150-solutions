package org.example.backtracking;

import java.util.ArrayList;
import java.util.List;

public class wordSearchInMatrix {
    /**
     * LeetCode #79 — Word Search.The Problemboard = [
     *   ['A','B','C','E'],
     *   ['S','F','C','S'],
     *   ['A','D','E','E']
     * ]
     * word = "ABCCED"  → true
     * word = "SEE"     → true
     * word = "ABCB"    → false  (can't reuse B)
     *
     *
     * Given an m x n grid of characters board and a string word, return true if word exists in the grid.
     *
     * The word can be constructed from letters of sequentially adjacent cells, where adjacent cells
     * are horizontally or vertically neighboring. The same letter cell may not be used more than once.
     *
     * Example 1:
     *
     * Input: board = [["A","B","C","E"],
     *                 ["S","F","C","S"],
     *                 ["A","D","E","E"]], word = "ABCCED"
     * Output: true
     * Example 2:
     *
     * Input: board = [["A","B","C","E"],
     *                 ["S","F","C","S"],
     *                 ["A","D","E","E"]], word = "SEE"
     * Output: true
     * Example 3:
     *
     * Input: board = [["A","B","C","E"],
     *                  ["S","F","C","S"],
     *                  ["A","D","E","E"]], word = "ABCB"
     * Output: false
     * Constraints:
     * @param args
     */

    public static void main(String[] args) {
        char[][] board = {
                {'A','B','C','E'},
                {'S','F','C','S'},
                {'A','D','E','E'}
        };

        System.out.println(exist(board, "ABCCED")); // true
        System.out.println(exist(board, "SEE"));    // true
        System.out.println(exist(board, "ABCB"));   // false
    }

    public static boolean exist(char[][] board, String word) {

       int rows = board.length;
       int columns = board[0].length;

       for (int i =0 ; i< rows; i++) {
           for (int j = 0; j < columns; j++) {
               if (dfs(board, word,i,j,0))
                   return true;
           }
       }
       return false;
    }

    private static boolean dfs(char[][] board, String word, int i, int j, int index) {

        // base case: all characters matched
        if (index == word.length()) return true;

        // out of bounds or character mismatch
        if (i < 0 || j < 0 || i >= board.length || j >= board[0].length ||
                board[i][j] != word.charAt(index)) {
            return false;
        }

        // mark visited
        char temp = board[i][j];
        board[i][j] = '#';
        // explore 4 directions
        boolean found = dfs(board, word, i + 1, j, index + 1)
                || dfs(board, word, i - 1, j, index + 1)
                || dfs(board, word, i, j + 1, index + 1)
                || dfs(board, word, i, j - 1, index + 1);

        // backtrack
        board[i][j] = temp;

        return found;

    }
    /**
     * Time and Space Complexity
     * Time Complexity: O(m * n * 4^L)
     * L = length of the word
     * Each cell can go in 4 directions at each step.
     * Space Complexity: O(L) for recursion stack.
     */
}