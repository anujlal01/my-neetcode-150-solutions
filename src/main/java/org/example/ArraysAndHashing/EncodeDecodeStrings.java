package org.example.ArraysAndHashing;


import java.util.*;
//encode and decode string which may have speccail characters
/*
You need to scheduler.txt an algorithm to encode a list of strings into a single string, and then decode that single string back into the original list of strings.
You need to implement two functions:

encode(List<String> strs) — takes a list of strings and converts it into one single string to be sent over a network or stored.
decode(String s) — takes that single encoded string and reconstructs the original list of strings exactly.

A few important details:

The strings can contain any possible character including letters, digits, spaces, and special characters like #, /, : etc. — so you cannot simply use a delimiter like comma or space because those characters might appear inside the strings themselves.
The encoded string must be losslessly decodable — you must get back the exact original list, including empty strings.
You cannot use any serialization library — you have to scheduler.txt the encoding scheme yourself.

Example:
Input: ["hello", "world"]

After encode: some single string (depends on your scheme)

After decode: ["hello", "world"] — exactly the original list back.
Input: ["we", "say", ":", "yes"]

The tricky part here is the : — if you used : as a delimiter, decoding would break. Your scheme must handle this.
Input: ["", "abc", ""]

Must correctly handle empty strings — decoding should return exactly two empty strings and one "abc".
 */

public class EncodeDecodeStrings {
/*Example Input
["2#", "a#b", "123"]
Encoding Step

We use the rule:
before each string, encode its length followed by a fixed separator (like #).
So "hello" becomes "5#hello". Since
you know exactly how many characters to read, special characters inside the string
don't matter at all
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

