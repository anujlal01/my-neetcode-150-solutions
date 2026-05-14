package org.example.ArraysAndHashing;

import java.util.HashSet;
import java.util.Set;

public class ValidSoduku {
/*
You need to enforce three independent constraints:

Row constraint → no duplicate digits in any row
Column constraint → no duplicate digits in any column
3×3 box constraint → no duplicate digits in any subgrid

Ignore "." cells (they represent empty).

Efficient Strategy (Single Pass)

Instead of checking rows, columns, and boxes separately (3 passes), you can do everything in one traversal using sets.

Key Trick
Use three hash sets:

rows[i] → digits seen in row i
cols[j] → digits seen in column j
boxes[boxIndex] → digits seen in a 3×3 box
Box Index Formula = (i/3)*3+(j/3)
Row\Col   0 1 2   3 4 5   6 7 8
        -------------------------
0       | 0 0 0 | 1 1 1 | 2 2 2 |
1       | 0 0 0 | 1 1 1 | 2 2 2 |
2       | 0 0 0 | 1 1 1 | 2 2 2 |
        -------------------------
3       | 3 3 3 | 4 4 4 | 5 5 5 |
4       | 3 3 3 | 4 4 4 | 5 5 5 |
5       | 3 3 3 | 4 4 4 | 5 5 5 |
        -------------------------
6       | 6 6 6 | 7 7 7 | 8 8 8 |
7       | 6 6 6 | 7 7 7 | 8 8 8 |
8       | 6 6 6 | 7 7 7 | 8 8 8 |

Example Mappings
Cell(i, j)	i/3	    j/3	    boxIndex
(0,0)	    0	    0	    0
(1,4)	    0	    1	    1
(2,8)	    0	    2	    2
(3,1)	    1	    0	    3
(4,5)	    1	    1	    4
(5,7)	    1	    2	    5
(6,0)	    2	    0	    6
(7,3)	    2	    1	    7
(8,8)	    2	    2	    8
 */


    public boolean isValidSudoku(char[][] board) {
        Set<Character>[] rows = new HashSet[9];
        Set<Character>[] cols = new HashSet[9];
        Set<Character>[] boxes = new HashSet[9];

        for (int i = 0; i < 9; i++) {
            rows[i] = new HashSet<>();
            cols[i] = new HashSet<>();
            boxes[i] = new HashSet<>();
        }

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                char num = board[i][j];

                if (num == '.') continue;

                int boxIndex = (i / 3) * 3 + (j / 3);

                // Check duplicates
                if (rows[i].contains(num) ||
                        cols[j].contains(num) ||
                        boxes[boxIndex].contains(num)) {
                    return false;
                }

                // Add to sets
                rows[i].add(num);
                cols[j].add(num);
                boxes[boxIndex].add(num);
            }
        }

        return true;
    }
}

