package org.example.backtracking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class wordSearchInMatrixTest {

    @Test
    void test_exist_wordFound() {
        char[][] board = {{'A','B','C','E'},{'S','F','C','S'},{'A','D','E','E'}};
        assertTrue(wordSearchInMatrix.exist(board, "ABCCED"));
    }

    @Test
    void test_exist_wordNotFound() {
        char[][] board = {{'A','B','C','E'},{'S','F','C','S'},{'A','D','E','E'}};
        assertFalse(wordSearchInMatrix.exist(board, "ABCB"));
    }

    @Test
    void test_exist_singleChar() {
        char[][] board = {{'A'}};
        assertTrue(wordSearchInMatrix.exist(board, "A"));
    }
}
