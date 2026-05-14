package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SurroundedRegionsTest {

    @Test
    void test_solve_capturesRegion() {
        char[][] board = {{'X','X','X','X'},{'X','O','O','X'},{'X','X','O','X'},{'X','O','X','X'}};
        new SurroundedRegions().solve(board);
        assertEquals('X', board[1][1]);
        assertEquals('X', board[1][2]);
    }

    @Test
    void test_solve_borderONotCaptured() {
        char[][] board = {{'O','X'},{'X','O'}};
        new SurroundedRegions().solve(board);
        assertEquals('O', board[0][0]);
        assertEquals('O', board[1][1]);
    }

    @Test
    void test_solve_allX() {
        char[][] board = {{'X','X'},{'X','X'}};
        new SurroundedRegions().solve(board);
        assertEquals('X', board[0][0]);
    }
}
