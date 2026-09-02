package org.example.graphs;

/*
Given an m x n matrix board containing 'X' and 'O', capture all regions
that are 4-directionally surrounded by 'X'.

A region is captured by flipping all 'O's into 'X's in that surrounded region.

Example 1:

Input: board = [
["X","X","X","X"],
["X","O","O","X"],
["X","X","O","X"],
["X","O","X","X"]]

Output: [
["X","X","X","X"],
["X","X","X","X"],
["X","X","X","X"],
["X","O","X","X"]]
Explanation: Surrounded regions should not be on the border,
which means that any 'O' on the border of the board are not flipped to 'X'.
Any 'O' that is not on the border and it is not connected to an 'O' on the border will be flipped to 'X'.
Two cells are connected if they are adjacent cells connected horizontally or vertically.

Note:
 you never look at individual cells in isolation. You always look at the entire connected group as one unit.
 If the whole group has no escape route to the border, the entire group gets captured.
 */
public class SurroundedRegions {

    /*
    he naive approach would be: find every group of Os and check if they are surrounded by Xs. But that's hard —
    how do you know if a group is "surrounded"?
Flip the thinking:

Any O that is connected to a border O can NEVER be captured — water can always "escape" to the edge.
Every other O is trapped and must be flipped.

So instead of finding surrounded regions, we find the safe (unsurrounded) regions first, and flip everything else.

Algorithm Steps
Step 1 — Scan the 4 borders (top row, bottom row, left col, right col)
Step 2 — For every O on the border, launch DFS to mark its entire connected group as safe.
We mark safe cells with a temporary marker 'S'
Step 3 — Scan the entire board:

'O' → flip to 'X' (it was surrounded — never connected to border)
'S' → flip back to 'O' (it was safe — connected to border)
'X' → leave as 'X'

Step 4 — Return the board.

example
Walkthrough with Example 1
Starting board:
X X X X
X O O X
X X O X
X O X X

Step 1 & 2 — Scan borders for Os:
Top row: X X X X — no Os
Bottom row: X O X X — found O at (3,1)!

Launch DFS from (3,1)
Check all 4 neighbors of (3,1):

Up → (2,1) = X — stop
Down → out of bounds — stop
Left → (3,0) = X — stop
Right → (3,2) = X — stop


Only (3,1) gets marked S

Left col: X X X X — no Os
Right col: X X X X — no Os
Board after marking safe cells:

X X X X
X O O X
X X O X
X S X X   ← (3,1) marked safe

Step 3 — Final scan:
Every remaining O → flip to X
Every S → flip back to O
X X X X
X X X X   ← O's at (1,1),(1,2),(2,2) were surrounded → flipped to X
X X X X
X O X X   ← S at (3,1) was safe → restored to O

✅ Final Answer:
X X X X
X X X X
X X X X
X O X X



Complexity
ValueTimeO(m × n) — every cell visited at most once
SpaceO(m × n) — worst case recursion stack depth

     */


    private int numRows;
    private int numCols;

    public void solve(char[][] board) {

        // Edge case: empty board
        if (board == null || board.length == 0) return;

        numRows = board.length;
        numCols = board[0].length;

        // -------------------------------------------------------
        // Step 1 & 2: Scan all 4 borders
        // Any 'O' found on the border is safe — mark it and all
        // connected 'O's with a temporary 'S' via DFS
        // -------------------------------------------------------

        // Top row and bottom row
        for (int col = 0; col < numCols; col++) {
            if (board[0][col] == 'O') {
                markSafe(board, 0, col);
            }
            if (board[numRows - 1][col] == 'O') {
                markSafe(board, numRows - 1, col);
            }
        }

        // Left column and right column
        for (int row = 0; row < numRows; row++) {
            if (board[row][0] == 'O') {
                markSafe(board, row, 0);
            }
            if (board[row][numCols - 1] == 'O') {
                markSafe(board, row, numCols - 1);
            }
        }

        // -------------------------------------------------------
        // Step 3: Final scan — three possible states:
        // 'O' → surrounded, flip to 'X'
        // 'S' → safe (border-connected), restore to 'O'
        // 'X' → unchanged
        // -------------------------------------------------------
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {

                if (board[row][col] == 'O') {
                    // Surrounded — flip to X
                    board[row][col] = 'X';

                } else if (board[row][col] == 'S') {
                    // Safe — restore to O
                    board[row][col] = 'O';
                }
                // 'X' stays as is — nothing to do
            }
        }
    }

    // -------------------------------------------------------
    // DFS HELPER
    // Marks the current 'O' as safe ('S') and recursively
    // marks all connected 'O' neighbors as safe too
    // -------------------------------------------------------
    private void markSafe(char[][] board, int row, int col) {

        // Base case 1: out of bounds
        if (row < 0 || row >= numRows || col < 0 || col >= numCols) {
            return;
        }

        // Base case 2: not an 'O' — either 'X' or already marked 'S'
        // Both cases mean we stop — no further exploration needed
        if (board[row][col] != 'O') {
            return;
        }

        // Mark this cell as safe — temporarily using 'S'
        // This also acts as our visited marker — prevents revisiting
        board[row][col] = 'S';

        // Recursively mark all 4 neighbors
        markSafe(board, row - 1, col); // up
        markSafe(board, row + 1, col); // down
        markSafe(board, row, col - 1); // left
        markSafe(board, row, col + 1); // right
    }

    // -------------------------------------------------------
    // MAIN — test with Example 1
    // -------------------------------------------------------
    public static void main(String[] args) {

        SurroundedRegions solution = new SurroundedRegions();

        char[][] board = {
                {'X', 'X', 'X', 'X'},
                {'X', 'O', 'O', 'X'},
                {'X', 'X', 'O', 'X'},
                {'X', 'O', 'X', 'X'}
        };

        System.out.println("Before:");
        printBoard(board);

        solution.solve(board);

        System.out.println("After:");
        printBoard(board);
    }

    private static void printBoard(char[][] board) {
        for (char[] row : board) {
            for (char cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
}

