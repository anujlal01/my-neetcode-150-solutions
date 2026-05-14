package org.example.stack;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidParenthesisTest {

    @Test
    void test_isValid_matchingBrackets() {
        ValidParenthesis solution = new ValidParenthesis();
        assertTrue(solution.isValid("()[]{}"));
    }

    @Test
    void test_isValid_wrongOrder() {
        ValidParenthesis solution = new ValidParenthesis();
        assertFalse(solution.isValid("(]"));
    }

    @Test
    void test_isValid_emptyString() {
        ValidParenthesis solution = new ValidParenthesis();
        assertTrue(solution.isValid(""));
    }
}
