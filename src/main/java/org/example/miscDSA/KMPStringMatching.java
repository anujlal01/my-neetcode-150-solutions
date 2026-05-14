package org.example.miscDSA;

/*
Given two strings needle and haystack, return the index of the first occurrence of needle in haystack,
or -1 if needle is not part of haystack.
Example 1:

Input: haystack = "hello", needle = "ll" Output: 2 Example 2:

Input: haystack = "aaaaa", needle = "bba" Output: -1



 */
public class KMPStringMatching {

    /*
    Suppose:
    haystack length = n
    needle length = m
    The last possible starting index is: n - m

    If needle is empty, return 0.
    Let:   n = haystack.length()
            m = needle.length()
    Only check starting positions from:
    0 to n - m  because needle must fully fit inside haystack.

For each starting position i:
Compare characters of needle with characters in haystack one-by-one.
Compare:haystack[i + j] and needle[j]
Continue while characters match.

If all characters of needle match:
return i.
If a mismatch occurs:
stop checking current position
move to next starting position.
If no match is found after checking all valid positions:
return -1.

     */


    /*
     * Returns the index of the first occurrence
     * of needle in haystack.
     *
     * Returns -1 if needle does not exist.
     */
    public static int strStr(String haystack, String needle) {

        /*
         * Edge case:
         * Empty needle is considered
         * to exist at index 0.
         */
        if (needle.length() == 0) {
            return 0;
        }

        /*
         * Length of haystack.
         */
        int n = haystack.length();

        /*
         * Length of needle.
         */
        int m = needle.length();

        /*
         * Check every possible starting position
         * where needle can fully fit.
         *
         * Last valid start index = n - m
         */
        for (int i = 0; i <= n - m; i++) {

            /*
             * j compares characters
             * inside needle.
             */
            int j = 0;

            /*
             * Compare characters one-by-one.
             */
            while (
                    j < m &&
                            haystack.charAt(i + j)
                                    == needle.charAt(j)
            ) {
                j++;
            }

            /*
             * If j reached m,
             * all characters matched.
             */
            if (j == m) {
                return i;
            }
        }

        /*
         * Needle not found.
         */
        return -1;
    }

    public static void main(String[] args) {

        String haystack1 = "hello";
        String needle1 = "ll";

        System.out.println(
                strStr(haystack1, needle1)
        );

        String haystack2 = "aaaaa";
        String needle2 = "bba";

        System.out.println(
                strStr(haystack2, needle2)
        );

        String haystack3 = "mississippi";
        String needle3 = "issip";

        System.out.println(
                strStr(haystack3, needle3)
        );
    }
}
