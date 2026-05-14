package org.example.backtracking;

import java.util.ArrayList;
import java.util.List;

import java.util.*;

/** explanation of row-col and row+col for daignols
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

public class Nqueens {

    public static void main(String[] args) {
        Nqueens solver = new Nqueens();

        int n = 4; // change this to test other values
        List<List<String>> solutions = solver.solveNQueens(n);

        System.out.println("Total solutions for n = " + n + ": " + solutions.size());
        System.out.println();

        int count = 1;
        for (List<String> board : solutions) {
            System.out.println("Solution " + count + ":");
            for (String row : board) {
                System.out.println(row);
            }
            System.out.println();
            count++;
        }
    }

    public List<List<String>> solveNQueens(int n) {


        List<List<String>> result = new ArrayList<>();

        char[][] board = new char[n][n];
        for (char[] row : board) {
            Arrays.fill(row, '.');
        }

        Set<Integer> cols = new HashSet<>();
        Set<Integer> diag1 = new HashSet<>(); // r - c
        Set<Integer> diag2 = new HashSet<>(); // r + c

        backtrack(0, n, board, result, cols, diag1, diag2);

        return result;
    }

    private void backtrack(int row, int n, char[][] board,
                           List<List<String>> result,
                           Set<Integer> cols,
                           Set<Integer> diag1,
                           Set<Integer> diag2) {

        // base case: all queens placed
        if (row == n) {
            result.add(construct(board));
            return;
        }

        for (int col = 0; col < n; col++) {

            // check if safe
            if (cols.contains(col) ||
                    diag1.contains(row - col) ||
                    diag2.contains(row + col)) {
                continue;
            }

            // place queen
            board[row][col] = 'Q';
            cols.add(col);
            diag1.add(row - col);
            diag2.add(row + col);

            // recurse
            backtrack(row + 1, n, board, result, cols, diag1, diag2);

            // backtrack (undo)
            board[row][col] = '.';
            cols.remove(col);
            diag1.remove(row - col);
            diag2.remove(row + col);
        }
    }

    private List<String> construct(char[][] board) {
        List<String> res = new ArrayList<>();
        for (char[] row : board) {
            res.add(new String(row));
        }
        return res;
    }
}
