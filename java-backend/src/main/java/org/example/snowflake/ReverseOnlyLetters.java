package org.example.snowflake;


public class ReverseOnlyLetters {

    public String reverseOnlyLetters(String s) {
        char[] chars = s.toCharArray();
        int left = 0;
        int right = chars.length - 1;

        while (left < right) {
            // Skip non-letter characters from the left
            if (!Character.isLetter(chars[left])) {
                left++;
                continue;
            }
            // Skip non-letter characters from the right
            if (!Character.isLetter(chars[right])) {
                right--;
                continue;
            }
            // Both are letters: swap them
            char temp = chars[left];
            chars[left] = chars[right];
            chars[right] = temp;

            left++;
            right--;
        }

        return new String(chars);
    }

    public static void main(String[] args) {
        ReverseOnlyLetters sol = new ReverseOnlyLetters();

        // Test 1: basic example
        String s1 = "ab-cd";
        System.out.println("Input: \"" + s1 + "\" -> Output: \"" + sol.reverseOnlyLetters(s1) + "\"");

        // Test 2: mixed case letters
        String s2 = "a-bC-dEf-ghIj";
        System.out.println("Input: \"" + s2 + "\" -> Output: \"" + sol.reverseOnlyLetters(s2) + "\"");

        // Test 3: special characters and digits
        String s3 = "Test1ng-Leet=code-Q!";
        System.out.println("Input: \"" + s3 + "\" -> Output: \"" + sol.reverseOnlyLetters(s3) + "\"");

        // Edge case: no letters at all
        String s4 = "123-456";
        System.out.println("Input: \"" + s4 + "\" -> Output: \"" + sol.reverseOnlyLetters(s4) + "\"");

        // Edge case: single character
        String s5 = "a";
        System.out.println("Input: \"" + s5 + "\" -> Output: \"" + sol.reverseOnlyLetters(s5) + "\"");

        // Edge case: empty string
        String s6 = "";
        System.out.println("Input: \"" + s6 + "\" -> Output: \"" + sol.reverseOnlyLetters(s6) + "\"");
    }
}
