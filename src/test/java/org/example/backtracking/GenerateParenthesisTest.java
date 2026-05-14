package org.example.backtracking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class GenerateParenthesisTest {

    @Test
    void test_generateParenthesis_n1() {
        List<String> result = GenerateParenthesis.generateParenthesis(1);
        assertEquals(1, result.size());
        assertTrue(result.contains("()"));
    }

    @Test
    void test_generateParenthesis_n3() {
        List<String> result = GenerateParenthesis.generateParenthesis(3);
        assertEquals(5, result.size());
        assertTrue(result.contains("((()))"));
        assertTrue(result.contains("()()()"));
    }

    @Test
    void test_generateParenthesis_n2() {
        List<String> result = GenerateParenthesis.generateParenthesis(2);
        assertEquals(2, result.size());
        assertTrue(result.contains("(())"));
        assertTrue(result.contains("()()"));
    }
}
