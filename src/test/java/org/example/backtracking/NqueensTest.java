package org.example.backtracking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class NqueensTest {

    @Test
    void test_solveNQueens_n4() {
        Nqueens solution = new Nqueens();
        List<List<String>> result = solution.solveNQueens(4);
        assertEquals(2, result.size());
    }

    @Test
    void test_solveNQueens_n1() {
        Nqueens solution = new Nqueens();
        List<List<String>> result = solution.solveNQueens(1);
        assertEquals(1, result.size());
    }

    @Test
    void test_solveNQueens_boardSize() {
        Nqueens solution = new Nqueens();
        List<List<String>> result = solution.solveNQueens(4);
        assertEquals(4, result.get(0).size());
    }
}
