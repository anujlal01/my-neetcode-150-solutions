package org.example.ArraysAndHashing;


import java.util.*;
//encode and decode string which may have speccail characters

public class EncodeDecodeStrings {
/*Example Input
["2#", "a#b", "123"]
Encoding Step

We use the rule:
[length] + "#" + string

Encode each:
"2#" → length = 2 → 2#2#
"a#b" → length = 3 → 3#a#b
"123" → length = 3 → 3#123

Final Encoded String
"2#2#3#a#b3#123"

 */
    // Encode: length + "#" + string
    public static String encode(List<String> strs) {
        StringBuilder sb = new StringBuilder();

        for (String s : strs) {
            sb.append(s.length()).append("#").append(s);
        }

        return sb.toString();
    }

    // Decode using length parsing
    public static List<String> decode(String s) {
        List<String> result = new ArrayList<>();
        int i = 0;

        while (i < s.length()) {
            int j = i;

            // Find '#'
            while (s.charAt(j) != '#') {
                j++;
            }

            int length = Integer.parseInt(s.substring(i, j));

            // Extract the string of given length
            String str = s.substring(j + 1, j + 1 + length);
            result.add(str);

            // Move pointer forward
            i = j + 1 + length;
        }

        return result;
    }

    public static void main(String[] args) {
        List<String> input = Arrays.asList("2#", "a#b", "123", "#", "45#67");

        System.out.println("Original: " + input);

        String encoded = encode(input);
        System.out.println("Encoded: " + encoded);

        List<String> decoded = decode(encoded);
        System.out.println("Decoded: " + decoded);
    }
}

