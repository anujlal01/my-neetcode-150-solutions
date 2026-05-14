package org.example.backtracking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class LetterCombinationsTest {

    @Test
    void test_letterCombinations_twoDigits() {
        LetterCombinations solution = new LetterCombinations();
        List<List<Character>> result = solution.letterCombinations("23");
        assertEquals(9, result.size());
    }

    @Test
    void test_letterCombinations_singleDigit() {
        LetterCombinations solution = new LetterCombinations();
        List<List<Character>> result = solution.letterCombinations("2");
        assertEquals(3, result.size());
    }

    @Test
    void test_letterCombinations_emptyInput() {
        LetterCombinations solution = new LetterCombinations();
        List<List<Character>> result = solution.letterCombinations("");
        assertTrue(result.isEmpty());
    }
}
