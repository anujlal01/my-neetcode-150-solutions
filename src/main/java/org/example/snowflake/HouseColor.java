package org.example.snowflake;

/*
The core idea: fold the row in half
Imagine the row of houses, and physically fold it at the middle, like folding a strip of paper in half. House 1 lands on top of house n, house 2 lands on top of house n-1, and so on. Each folded pair is two houses that must be different colors — either because the problem says so directly (mirror rule), or because, for the very middle pair, they're sitting right next to each other anyway (adjacent rule already covers it).
So now think of the houses not as one long row, but as a shorter stack of pairs. For n=4, you get 2 pairs:

Pair A = (house 1, house 4)
Pair B = (house 2, house 3)

What rules survive the fold?

Inside a pair, the two houses must differ — always true, whether from the mirror rule or the adjacency rule.
Between neighboring pairs, there's a leftover adjacency: house 1 and house 2 are still next to each other in the real row, so the left house of pair A and the left house of pair B must differ. Likewise house 4 and house 3 are next to each other, so the right houses of those two pairs must differ too.
That's it — nothing else touches.

Walking through n=4 with real colors
Say colors are 1, 2, 3.
Step 1 — color Pair A (houses 1, 4) freely: any two different colors. Let's say house 1 = 1, house 4 = 2. (There are 6 such combinations total, but let's follow just this one.)
Step 2 — color Pair B (houses 2, 3), respecting the leftover adjacency:

House 2 must differ from house 1 (1) → house 2 can be 2 or 3.
House 3 must differ from house 4 (2) → house 3 can be 1 or 3.
Also house 2 must differ from house 3 (they're adjacent to each other too).

Putting it together
Pair A had 6 free choices. For every single one of those 6 choices,
it turns out there are always exactly 3 valid follow-ups for Pair B
 (you'd get the same 3-out-of-4 pattern no matter which two colors you picked for Pair A —
try it with house 1=2, house 4=3 and you'll find the same shape). So:

6(Pair A)×3(PairB)=18

If there were a third pair (say n=6), the same logic would apply again:
whatever Pair B ends up being, Pair C again has exactly 3 valid continuations.
So you just keep multiplying by 3 once per remaining pair:
6×3×3×…(n/2−1)




 */
import java.math.BigInteger;

public class HouseColor {

    private static final int MOD = 1_000_000_007;

    /**
     * Counts the number of ways to paint n houses (n even) with at most
     * 3 colors such that adjacent houses differ and mirror-image houses
     * (house i and house n+1-i) differ.
     *
     * Closed form derived from the "folding" argument:
     *     answer = 6 * 3^(m - 1) mod (10^9 + 7),  where m = n / 2
     *
     * We can't use Math.pow here -- 3^(m-1) for n up to 100,000 has tens
     * of thousands of digits, far beyond what a double can represent
     * exactly (or at all, before overflowing to Infinity). Instead we
     * use BigInteger.modPow, which is the JDK's built-in fast modular
     * exponentiation: arbitrary precision, and it reduces mod MOD at
     * every step internally so the intermediate values never blow up --
     * functionally identical to the hand-rolled binary-exponentiation
     * modPow from before, just implemented and tested for us already.
     *
     * @param n number of houses (guaranteed even, 2 <= n <= 100000)
     * @return number of valid colorings, modulo 10^9 + 7
     */
    public static int countWaysToColorHouses(int n) {
        int m = n / 2;

        BigInteger base = BigInteger.valueOf(3);
        BigInteger exponent = BigInteger.valueOf(m - 1L); // safe: m >= 1 since n >= 2, so exponent >= 0
        BigInteger modulus = BigInteger.valueOf(MOD);

        BigInteger threeToThePower = base.modPow(exponent, modulus); // 3^(m-1) mod MOD, computed exactly

        // 6 * (3^(m-1) mod MOD), then mod again in case the product itself exceeds MOD
        BigInteger answer = BigInteger.valueOf(6).multiply(threeToThePower).mod(modulus);

        return answer.intValue(); // safe: answer is always < MOD < 2^31
    }

    public static void main(String[] args) {
        runTest(2, 6);
        runTest(4, 18);
        runTest(6, 54);
        runTest(8, 162);
        runTest(10, 486);
        runTest(100000, 756220705);
    }

    private static void runTest(int n, int expected) {
        int actual = countWaysToColorHouses(n);
        String status = (actual == expected) ? "PASS" : "FAIL";
        System.out.println("n=" + n + " -> " + actual + " [expected=" + expected + ", " + status + "]");
    }
}