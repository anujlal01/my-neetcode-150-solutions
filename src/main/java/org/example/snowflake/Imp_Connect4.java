package org.example.snowflake;

public class Imp_Connect4 {

    /*

What's the game?
Think of it like Connect Four — two players ("a" and "b") take turns placing pieces on a board.
The first player to get 4 of their pieces in a row wins.

The board

It's an m × n grid (any size, not just the classic 6×7)
Each cell is either empty or already has a piece from player "a" or "b"
The board is not empty at the start — some moves have already been made


What you're given
Two inputs:

Coordinates (row, col) — where the current player is placing their piece right now
Player name — either "a" or "b"


What you need to return
After placing the piece, check if this move caused a win. Return one of:

"a wins" — player a just completed 4 in a row
"b wins" — player b just completed 4 in a row
"ongoing" — nobody has won yet


Win condition — 4 in a row in any of these directions
     */
    /**
     * Places the player's piece at (row, col) on the board,
     * then checks all 4 directions for a run of 4.
     *
     * @param board  m x n grid; '.' = empty, 'a' or 'b' = player piece
     * @param row    0-indexed row of the current move
     * @param col    0-indexed col of the current move
     * @param player "a" or "b"
     * @return "a wins", "b wins", or "ongoing"
     */
    public String makeMove(char[][] board, int row, int col, char player) {
        // Place the piece
        board[row][col] = player;

        // Check all 4 axis directions from this cell
        // Each pair represents (rowDelta, colDelta)

        /*
        Start at center cell [1,1]:
              col1       col2        col3
     row0     [0,0]       [0,1]        [0,2]
     row1     (-1,0)      [1,1]        (0,+1)
     row2     [2,0]       [2,1]        [2,2]
     row3     (+1,-1)    (+1, 0)       (+1,+1)
         */
        int[][] directions = {
                {0, 1},   // horizontal
                {1, 0},   // vertical
                {1, 1},   // diagonal ↘
                {1, -1}   // diagonal ↙
        };

        for (int[] dir : directions) {
            if (countConsecutive(board, row, col, dir[0], dir[1], player) >= 4) {
                return player + " wins";
            }
        }

        return "ongoing";
    }

    /**
     * Counts consecutive pieces for `player` along a given direction,
     * including both the positive and negative axis from (row, col).
     *
     * e.g. for horizontal: counts left + the cell itself + right
     */
    private int countConsecutive(char[][] board, int row, int col,
                                 int dr, int dc, char player) {
        // Count in the positive direction (includes the placed cell)
        int count = countInDirection(board, row, col, dr, dc, player);
        // Count in the negative direction (exclude the placed cell to avoid double-count)
        count += countInDirection(board, row, col, -dr, -dc, player) - 1;
        return count;
    }

    /**
     * Walks in direction (dr, dc) from (row, col) and counts
     * how many consecutive cells belong to `player`.
     */
    private int countInDirection(char[][] board, int row, int col,
                                 int dr, int dc, char player) {
        int count = 0;
        int m = board.length;
        int n = board[0].length;

        while (row >= 0 && row < m && col >= 0 && col < n
                && board[row][col] == player) {
            count++;
            row += dr;
            col += dc;
        }
        return count;
    }

    // ── Quick smoke test ─────────────────────────────────────────────────────
    public static void main(String[] args) {
        Imp_Connect4 cf = new Imp_Connect4();

        // 6x7 board, player 'a' about to complete a horizontal 4-in-a-row
        char[][] board = {
                {'.', '.', '.', '.', '.', '.', '.'},
                {'.', '.', '.', '.', '.', '.', '.'},
                {'.', '.', '.', '.', '.', '.', '.'},
                {'.', '.', '.', '.', '.', '.', '.'},
                {'.', '.', '.', '.', '.', '.', '.'},
                {'a', 'a', 'a', '.', '.', '.', '.'}   // placing at (5,3) wins
        };

        System.out.println(cf.makeMove(board, 5, 3, 'a')); // "a wins"

        // Vertical win test
        char[][] board2 = {
                {'.', 'b', '.', '.'},
                {'.', 'b', '.', '.'},
                {'.', 'b', '.', '.'},
                {'.', '.', '.', '.'}   // placing at (3,1) wins
        };
        System.out.println(cf.makeMove(board2, 3, 1, 'b')); // "b wins"

        // No win yet
        char[][] board3 = {
                {'.', '.', '.', '.'},
                {'.', '.', '.', '.'},
                {'.', 'a', '.', '.'},
                {'.', '.', '.', '.'}
        };
        System.out.println(cf.makeMove(board3, 2, 2, 'a')); // "ongoing"
    }
}