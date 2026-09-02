package org.example.amazon;
/*
LeetCode 394: Decode String
Amazon encodes order tracking tokens using the following scheme: a string is encoded as k[substring], meaning substring is repeated exactly k times. Encoded strings may be nested.

Given an encoded string, return the decoded string.

Example 1:

Input:  s = "3[a]2[bc]"
Output: "aaabcbc"

Example 2:

Input:  s = "3[a2[c]]"
Output: "accaccacc"

Example 3:

Input:  s = "2[abc]3[cd]ef"
Output: "abcabccdcdcdef"
 */

/*
Walk through the string character by character:

If you see a digit — keep building the number (numbers can be multi-digit, like 12), don't act yet.
If you see [ — this means "I'm about to start a new nested group." So:
Push the number you just built onto a "counts" stack (this is how many times this upcoming group will repeat).
Push the string you've built so far onto a "strings" stack (so you don't lose it — you'll come back to it).
Reset your current string to empty and your current number to 0, because you're starting fresh inside the brackets.
If you see ] — this means "I just finished a nested group." So:
Pop the last count off the counts stack — repeat your current string that many times.
Pop the last string off the strings stack — that's what came before this bracket group. Stick it in front of your repeated string.
This becomes your new "current string."
If you see a regular letter — just append it to your current string.
When you reach the end of the input, your current string is the fully decoded answer.

Why it works with nesting (e.g. 3[a2[c]]):

You hit 3[ → push count 3, push string "", reset.
You hit a → current = "a"
You hit 2[ → push count 2, push string "a", reset.
You hit c → current = "c"
You hit ] → pop count 2 → "cc"; pop string "a" → combine = "acc"
You hit ] → pop count 3 → "accaccacc"; pop string "" → combine = "accaccacc" ✅

The stacks let you "pause" the outer context while you fully resolve the inner one, then resume exactly where you left off.
 */

/**
 * Trace for "3[a2[c]]":
 * <p>
 * char	action	        currentNumber	currentString	countStack	stringStack
 * 3	build number	    3	             ""	            []	        []
 * [	push 3, push ""	    0	             ""	            [3]	        [""]
 * a	append	            0	             "a"	       [3]	        [""]
 * 2	build number	    2	            "a"	           [3]      	[""]
 * [	push 2, push "a"	0	            ""	           [3,2]	    ["","a"]
 * c	append	            0	            "c"         	[3,2]	    ["","a"]
 * ]	pop 2, pop "a" → "a"+"c"×2="acc"	0	"acc"	[3]	[""]
 * ]	pop 3, pop "" → ""+"acc"×3="accaccacc"	0	"accaccacc"	[]	[]
 */

import java.util.Stack;

public class decodeEncodeString {
    /**
     * Decodes a string encoded with the pattern k[substring], where substring
     * is repeated exactly k times. Patterns can be nested.
     *
     * Approach: Use two stacks to handle nesting.
     *  - countStack  : stores the repeat counts (the numbers before '[')
     *  - stringStack : stores the "current string built so far" each time
     *                  we enter a new nested bracket, so we can resume it later
     *
     * We process the input one character at a time, building the current
     * decoded string as we go.
     */
    public static String decodeString(String s) {

        // Stack to hold pending multipliers (the numbers before each '[')
        Stack<Integer> countStack = new Stack<>();

        // Stack to hold the string built so far, right before entering a new '['
        Stack<StringBuilder> stringStack = new Stack<>();

        // currentString accumulates characters as we scan; it represents
        // the decoded string for the "current nesting level"
        StringBuilder currentString = new StringBuilder();

        // currentNumber accumulates digits when we encounter a multi-digit
        // number like "12" before a '['
        int currentNumber = 0;

        // Walk through every character in the input string -> O(n)
        for (char c : s.toCharArray()) {

            // -----------------------------------------------------------
            // Case 1: character is a digit
            // Numbers can have more than one digit (e.g. "12[a]"),
            // so we build the number up digit by digit.
            // Example: '1' then '2' -> currentNumber becomes 1, then 12
            // -----------------------------------------------------------
            if (Character.isDigit(c)) {
                currentNumber = currentNumber * 10 + (c - '0');
            }

            // -----------------------------------------------------------
            // Case 2: character is '['
            // This means we are about to start a new nested group.
            // We "pause" the current context by pushing it onto the stacks,
            // then reset our working variables to start fresh.
            // -----------------------------------------------------------
            else if (c == '[') {
                // Save the multiplier we just finished reading
                countStack.push(currentNumber);

                // Save the string built so far (before this bracket started)
                stringStack.push(currentString);

                // Reset for the new nested level
                currentString = new StringBuilder();
                currentNumber = 0;
            }

            // -----------------------------------------------------------
            // Case 3: character is ']'
            // This means we just finished reading a nested group.
            // We now "resolve" it: repeat currentString by the popped count,
            // then prepend whatever string existed before this bracket.
            // -----------------------------------------------------------
            else if (c == ']') {
                // How many times to repeat the string we just built
                int repeatTimes = countStack.pop();

                // The string that existed before we entered this bracket
                StringBuilder decodedPart = stringStack.pop();

                // Repeat currentString repeatTimes times and append it
                // to the string that came before the bracket
                for (int i = 0; i < repeatTimes; i++) {
                    decodedPart.append(currentString);
                }

                // The combined result becomes our new "current string",
                // continuing at the outer nesting level
                currentString = decodedPart;
            }

            // -----------------------------------------------------------
            // Case 4: character is a regular letter
            // Just append it to whatever string we're currently building
            // -----------------------------------------------------------
            else {
                currentString.append(c);
            }
        }

        // After processing every character, currentString holds the
        // fully decoded result (all brackets resolved)
        return currentString.toString();
    }

    // Test with the examples from the problem
    public static void main(String[] args) {

        System.out.println(decodeString("3[a]2[bc]"));     // Expected: aaabcbc
        System.out.println(decodeString("3[a2[c]]"));      // Expected: accaccacc
        System.out.println(decodeString("2[abc]3[cd]ef"));  // Expected: abcabccdcdcdef
    }
}
