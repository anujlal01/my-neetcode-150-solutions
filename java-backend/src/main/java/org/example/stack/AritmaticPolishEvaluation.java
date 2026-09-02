package org.example.stack;

import java.util.HashSet;
import java.util.Set;
import java.util.Stack;

/**
 * Evaluate the value of an arithmetic expression in Reverse Polish Notation.
 *
 * Valid operators are +, -, *, and /. Each operand may be an integer or another expression.
 *
 * Note that division between two integers should truncate toward zero.
 *
 * It is guaranteed that the given RPN expression is always valid. That means the expression would always evaluate to a result, and there will not be any division by zero operation.
 *
 * Example 1:
 *
 * Input: tokens = ["2","1","+","3","*"]
 * Output: 9
 * Explanation: ((2 + 1) * 3) = 9
 * Example 2:
 *
 * Input: tokens = ["4","13","5","/","+"]
 * Output: 6
 * Explanation: (4 + (13 / 5)) = 6
 * Example 3:
 *
 * Input: tokens = ["10","6","9","3","+","-11","*","/","*","17","+","5","+"]
 * Output: 22
 * Explanation: ((10 * (6 / ((9 + 3) * -11))) + 17) + 5
 */

public class AritmaticPolishEvaluation {
    /**
     * Algorithm
     * If token is a number → push to stack
     * If token is an operator:
     * pop b (right operand)
     * pop a (left operand)
     * compute a op b
     * push result
     * Final stack top = answer
     */

    public int evalRPN(String[] tokens) {
        Stack<Integer> stack = new Stack<>();

        for (String t : tokens) {

            if (t.equals("+") || t.equals("-") || t.equals("*") || t.equals("/")) {

                int b = stack.pop();
                int a = stack.pop();

                int result = 0;

                if (t.equals("+")) result = a + b;
                else if (t.equals("-")) result = a - b;
                else if (t.equals("*")) result = a * b;
                else result = a / b;  // truncates toward 0 in Java

                stack.push(result);

            } else {
                stack.push(Integer.parseInt(t));
            }
        }

        return stack.pop();
    }
}
