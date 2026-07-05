package org.example.backtracking;

import java.util.ArrayList;
import java.util.List;

/**
 * LeetCode #51The
 * Problem: Place N queens on an N×N chessboard such that no two queens attack each other.
 * A queen attacks anything in the same row, column, or diagonal.
 * Return all valid board configurations.
 *
 * if queen at row r, col c:
 * we can not other queen for following coniditions
 * Same column:        any (x, c)        → col == c
 * Diagonal ↘ (down-right): (r+1,c+1)   → row - col == constant
 * Diagonal ↗ (down-left):  (r+1,c-1)   → row + col == constant
 *
 * explanation of row-col and row+col for daignols
 *
 * Main Diagonal ( row - col )
 *
 * All cells on the same ↘ diagonal have the same value of:
 * row−col
 * Example (n = 4)
 *
 * Let’s compute row - col:
 *
 * (0,0) →  0
 * (1,1) →  0
 * (2,2) →  0
 * (3,3) →  0
 *
 * 👉 All lie on same diagonal
 *
 * Another diagonal:
 *
 *   (0,0)  (0,1) (0,2)  (0,3)
 *   (1,0)  (1,1) (1,2)  (1,3)
 *   (2,0)  (2.1)  (2,2) (2,3)
 *
 * (0,1) → -1
 * (1,2) → -1
 * (2,3) → -1
 *
 * 👉 Same diagonal again
 *
 * 2. Anti-Diagonal ( row + col )
 *
 * All cells on the ↙ diagonal have same:
 * row+col
 * Example
 * (0,3) → 3
 * (1,2) → 3
 * (2,1) → 3
 * (3,0) → 3
 *
 * 👉 Same anti-diagonal
 *
 * summary
 * Main diagonal ↘	row - col	(0,0), (1,1), (2,2)
 * Anti diag ↙	row + col	(0,3), (1,2), (2,1)
 */

import java.util.HashSet;
import java.util.Set;

public class NQueens {

    /**
     * PROBLEM: LC #51 - N-Queens
     *
     * Place N queens on NxN board such that no two queens
     * attack each other. Return all valid board layouts.
     *
     * APPROACH: Backtracking row by row
     * - One queen per row (guaranteed by structure)
     * - Track blocked cols, diagonals via HashSets
     * - Try each column in current row
     * - If safe → place queen → recurse to next row → remove queen
     *
     * TIME:  O(N!) — N choices row 0, N-1 row 1, etc.
     * SPACE: O(N) recursion depth + O(N^2) per solution stored
     */
    public List<List<String>> solveNQueens(int n) {
        List<List<String>> result = new ArrayList<>();

        // track what's currently under attack
        Set<Integer> blockedCols  = new HashSet<>();  // columns with a queen
        Set<Integer> blockedDiag1 = new HashSet<>();  // (row - col) for ↘ diagonals
        Set<Integer> blockedDiag2 = new HashSet<>();  // (row + col) for ↗ diagonals

        // board[r] = column where queen is placed in row r
        int[] board = new int[n];

        backtrack(0, n, board, blockedCols, blockedDiag1, blockedDiag2, result);

        return result;
    }

    /**
     * BACKTRACK — try to place a queen in every column of `row`
     *
     * @param row          current row we're placing a queen in
     * @param n            board size
     * @param board        board[r] = col of queen in row r
     * @param blockedCols  set of columns already occupied
     * @param blockedDiag1 set of (row-col) values already occupied ↘
     * @param blockedDiag2 set of (row+col) values already occupied ↗
     * @param result       all valid board configurations found
     */
    private void backtrack(int row,
                           int n,
                           int[] board,
                           Set<Integer> blockedCols,
                           Set<Integer> blockedDiag1,
                           Set<Integer> blockedDiag2,
                           List<List<String>> result) {

        // BASE CASE: placed queens in all N rows → valid solution
        if (row == n) {
            result.add(buildBoard(board, n));  // convert int[] to List<String>
            return;
        }

        // try placing queen in each column of current row
        for (int col = 0; col < n; col++) {

            // CHECK: is this square under attack?
            boolean colBlocked   = blockedCols.contains(col);
            boolean diag1Blocked = blockedDiag1.contains(row - col);
            boolean diag2Blocked = blockedDiag2.contains(row + col);

            if (colBlocked || diag1Blocked || diag2Blocked) {
                continue;  // square is attacked → skip
            }

            // PLACE queen at (row, col)
            board[row] = col;
            blockedCols.add(col);
            blockedDiag1.add(row - col);
            blockedDiag2.add(row + col);

            // EXPLORE: place queen in next row
            backtrack(row + 1, n, board, blockedCols, blockedDiag1, blockedDiag2, result);

            // REMOVE queen — undo placement, try next column
            blockedCols.remove(col);
            blockedDiag1.remove(row - col);
            blockedDiag2.remove(row + col);
            // note: board[row] will be overwritten next iteration, no need to clear
        }
    }

    /**
     * BUILD BOARD — convert int[] of column positions to List<String>
     *
     * board = [1, 3, 0, 2] means:
     *   row 0 → queen at col 1 → ".Q.."
     *   row 1 → queen at col 3 → "...Q"
     *   row 2 → queen at col 0 → "Q..."
     *   row 3 → queen at col 2 → "..Q."
     */
    private List<String> buildBoard(int[] board, int n) {
        List<String> rows = new ArrayList<>();

        for (int r = 0; r < n; r++) {
            char[] row = new char[n];
            java.util.Arrays.fill(row, '.');   // fill with empty squares
            row[board[r]] = 'Q';               // place queen
            rows.add(new String(row));
        }

        return rows;
    }

    // ------------------------------------------------------------------
    // DRIVER
    // ------------------------------------------------------------------
    public static void main(String[] args) {
        NQueens sol = new NQueens();

        int n = 4;
        List<List<String>> solutions = sol.solveNQueens(n);

        System.out.println("N = " + n);
        System.out.println("Total solutions: " + solutions.size());
        System.out.println();

        for (int i = 0; i < solutions.size(); i++) {
            System.out.println("Solution " + (i + 1) + ":");
            for (String row : solutions.get(i)) {
                System.out.println("  " + row);
            }
            System.out.println();
        }
    }
}