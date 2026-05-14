package org.example.greedy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class validParenthesisTest {

    @Test
    void test_checkValidString_withStar() {
        assertTrue(validParenthesis.checkValidString("(*)"));
    }

    @Test
    void test_checkValidString_tooManyClose() {
        assertFalse(validParenthesis.checkValidString("((*)))("));
    }

    @Test
    void test_checkValidString_simpleValid() {
        assertTrue(validParenthesis.checkValidString("()"));
    }
}
