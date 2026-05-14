package org.example.stack;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AritmaticPolishEvaluationTest {

    @Test
    void test_evalRPN_addAndMultiply() {
        AritmaticPolishEvaluation solution = new AritmaticPolishEvaluation();
        assertEquals(9, solution.evalRPN(new String[]{"2", "1", "+", "3", "*"}));
    }

    @Test
    void test_evalRPN_divideAndAdd() {
        AritmaticPolishEvaluation solution = new AritmaticPolishEvaluation();
        assertEquals(6, solution.evalRPN(new String[]{"4", "13", "5", "/", "+"}));
    }

    @Test
    void test_evalRPN_singleNumber() {
        AritmaticPolishEvaluation solution = new AritmaticPolishEvaluation();
        assertEquals(7, solution.evalRPN(new String[]{"7"}));
    }
}
