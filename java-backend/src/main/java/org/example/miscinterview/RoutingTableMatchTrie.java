package org.example.miscinterview;
import java.util.*;
import java.util.*;

/**
 * PROBLEM: IP Routing Table — Longest Prefix Match
 * ---------------------------------------------------
 * Given a set of routes, each expressed as a CIDR block (e.g. "192.168.1.0/24")
 * mapped to a next-hop identifier, build a routing table that can answer:
 *
 *      "Given an incoming IPv4 address, which route should it be sent through?"
 *
 * The rule: if an incoming IP matches multiple CIDR blocks, the MOST SPECIFIC
 * one wins — i.e. the one with the longest prefix length (largest /n).
 *
 * EXAMPLE DATA USED THROUGHOUT THIS CLASS:
 * -----------------------------------------
 *   Routes:
 *     192.168.0.0/16   -> A
 *     192.168.1.0/24   -> B
 *     192.168.1.128/25 -> C
 *     10.0.0.0/8       -> D
 *   Incoming IP to match: 192.168.1.130
 *
 * ALGORITHM (Binary / Bitwise Trie):
 * -----------------------------------
 *
 * STEP 1 — Convert every IPv4 address to a 32-bit binary string (MSB first).
 *
 *   Each octet becomes 8 bits, concatenated left to right, most-significant
 *   octet first. For our example routes (using each route's network address):
 *
 *     192.168.0.0    -> 11000000 10101000 00000000 00000000
 *     192.168.1.0    -> 11000000 10101000 00000001 00000000
 *     192.168.1.128  -> 11000000 10101000 00000001 10000000
 *     10.0.0.0       -> 00001010 00000000 00000000 00000000
 *
 *   Only the first `prefixLen` bits of each of these actually get inserted
 *   into the trie (the rest are "don't care" host bits and are ignored):
 *
 *     192.168.0.0/16   -> first 16 bits: 1100000010101000
 *     192.168.1.0/24   -> first 24 bits: 110000001010100000000001
 *     192.168.1.128/25 -> first 25 bits: 1100000010101000000000011
 *     10.0.0.0/8       -> first 8 bits:  00001010
 *
 * STEP 2 — Convert the incoming IP to match against the trie the same way.
 *
 *     192.168.1.130 -> 11000000 10101000 00000001 10000010   (all 32 bits used
 *                                                              for lookup, since
 *                                                              we don't know in
 *                                                              advance how deep
 *                                                              we'll need to walk)
 *
 * STEP 3 — Build the trie by inserting each route's prefix bits, creating
 *          '0'/'1' child nodes as needed, and marking the FINAL node of each
 *          route's path with that route's next-hop.
 *
 *   Because A, B, and C all start with the same first 16-24 bits, their
 *   insertion paths overlap and reuse nodes — B is inserted as an extension
 *   of A's path, and C as an extension of B's path. D shares nothing with
 *   A/B/C (first bit differs: 0 vs 1), so it branches independently right
 *   at the root. The resulting trie looks like this:
 *
 *   root
 *    ├─0─▶(node)─0─▶(node)─0─▶(node)─0─▶(node)─1─▶(node)─0─▶(node)─1─▶(node)─0─▶[D]
 *    │     (this left spine is the 8-bit path 00001010 for route D)
 *    │
 *    └─1─▶1─▶0─▶0─▶0─▶0─▶0─▶0─▶1─▶0─▶1─▶0─▶1─▶0─▶0─▶0─▶[A]
 *                                                        └─0─▶0─▶0─▶0─▶0─▶0─▶0─▶1─▶[B]
 *                                                                                  └─1─▶[C]
 *
 *   Reading the right spine: after 16 bits down the '1' branch we reach the
 *   node marked [A] (192.168.0.0/16). Continuing 8 more bits (still bits
 *   the incoming IP would need to match) reaches [B] at depth 24
 *   (192.168.1.0/24). One more bit reaches [C] at depth 25
 *   (192.168.1.128/25). So [A] is an ancestor of [B], which is an ancestor
 *   of [C] — that nesting is what makes "deepest marked node reached = most
 *   specific match" work.
 *
 * STEP 4 — Look up the incoming IP by walking the trie bit by bit, tracking
 *          the deepest marked node passed through ("best match so far").
 *
 *   Walking 192.168.1.130's bits (11000000 10101000 00000001 10000010)
 *   down the right spine above:
 *
 *     after 16 bits -> pass through [A] -> bestMatch = A
 *     after 24 bits -> pass through [B] -> bestMatch = B
 *     after 25 bits -> pass through [C] -> bestMatch = C
 *     remaining bits (26-32) -> no further marked node on this path
 *
 *   Final answer: bestMatch = C (matches our hand-traced expectation).
 *
 * COMPLEXITY:
 * -----------
 * Let n = number of routes in the table, b = address bit-length (32 for IPv4).
 *
 *   insert(route):  O(b) = O(32) = O(1)   -- always walks exactly prefixLength <= 32 nodes
 *   lookup(ip):     O(b) = O(32) = O(1)   -- always walks at most 32 nodes
 *                   (independent of n -- this is the whole benefit of the trie)
 *
 *   space:          O(n * b) worst case (no shared prefixes),
 *                   less in practice since shared prefixes reuse nodes
 *                   (as seen above with A/B/C sharing most of their path).
 */
public class  RoutingTableMatchTrie {

    /** A single node in the bitwise trie. */
    private static class TrieNode {
        TrieNode zeroChild; // taken when the next bit is 0
        TrieNode oneChild;  // taken when the next bit is 1
        String nextHop;     // non-null only if a route's prefix ends exactly here
    }

    private final TrieNode root = new TrieNode();

    /**
     * Inserts a CIDR route into the trie.
     *
     * @param ip         the network address of the route, e.g. "192.168.1.0"
     * @param prefixLen  the prefix length /n, e.g. 24
     * @param nextHop    the next-hop identifier to associate with this route
     * example
     *      insert("192.168.0.0", 16, "A");
     */
    public void insert(String ip, int prefixLen, String nextHop) {
        int ipAsInt = ipToInt(ip);
        TrieNode current = root;

        // Walk exactly prefixLen bits, from most-significant bit downward,
        // creating nodes as needed.
        //build Left to right so we left shift 31 first time and then 30 time so on
        //note >>> operator doesn't mutate the variable it's applied to
        for (int i = 31; i >= 32 - prefixLen; i--) {
            int bit = (ipAsInt >>> i) & 1; // extract bit i (0 or 1)
            if (bit == 0) {
                if (current.zeroChild == null) {
                    current.zeroChild = new TrieNode();
                }
                current = current.zeroChild;
            } else {
                if (current.oneChild == null) {
                    current.oneChild = new TrieNode();
                }
                current = current.oneChild;
            }
        }

        // We've consumed exactly prefixLen bits -- mark this node as a route end.
        current.nextHop = nextHop;
    }



    /**
     * Looks up the next-hop for an incoming IP using longest prefix match.
     *
     * @param ip the incoming IPv4 address, e.g. "192.168.1.130"
     * @return the next-hop of the most specific matching route, or null if
     *         no route matches at all
     */
    public String lookup(String ip) {
        int ipAsInt = ipToInt(ip);
        TrieNode current = root;
        String bestMatchSoFar = null;

        for (int i = 31; i >= 0 && current != null; i--) {
            // Every time we pass through a marked node, it's a deeper (more
            // specific) match than anything found so far, so it overwrites.
            if (current.nextHop != null) {
                bestMatchSoFar = current.nextHop;
            }

            int bit = (ipAsInt >>> i) & 1;
            current = (bit == 0) ? current.zeroChild : current.oneChild;
        }

        // Check the final node too, in case the walk ended exactly on a
        // marked node (e.g. IP == some route's own network address at /32).
        if (current != null && current.nextHop != null) {
            bestMatchSoFar = current.nextHop;
        }

        return bestMatchSoFar;
    }

    /** Converts a dotted-decimal IPv4 string into its 32-bit integer form.
     * example
     * octets = ["192", "168", "1", "130"]
     * result = 00000000 00000000 00000000 00000000
     * Each iteration does two things to result:
     *
     * Shift result left by 8 bits — pushes whatever's already in result up by one octet's width,
     * making room at the bottom.
     * OR in the next octet — since the bottom 8 bits are now 00000000 (freshly shifted in),
     * OR-ing the new octet's value just drops it into that empty slot.
     *
     * Iteration 1: octet = "192"
     *result << 8:   00000000 00000000 00000000 00000000  (still all zero, shifting zero does nothing)
     * 192 in binary: 11000000
     * OR them:       00000000 00000000 00000000 11000000
     * result = 00000000 00000000 00000000 11000000   (= 192)
     *
     * Iteration 2: octet = "168"
     * result << 8:   00000000 00000000 11000000 00000000   (the 192 bits moved up one octet, zero fills the bottom)
     * 168 in binary:                            10101000
     * OR them:       00000000 00000000 11000000 10101000
     * result = 00000000 00000000 11000000 10101000
     *
     * ...
     *
     * Final result (as 32-bit binary):
     * 11000000 10101000 00000001 10000010
     */

    private static int ipToInt(String ip) {
        String[] octets = ip.split("\\.");
        int result = 0;
        for (String octet : octets) {
            result = (result << 8) | Integer.parseInt(octet);
        }
        return result;
    }

    // ---- demo, matching our hand-traced example ----
    public static void main(String[] args) {
        RoutingTableMatchTrie router = new RoutingTableMatchTrie();
        router.insert("192.168.0.0", 16, "A");
        router.insert("192.168.1.0", 24, "B");
        router.insert("192.168.1.128", 25, "C");
        router.insert("10.0.0.0", 8, "D");

        System.out.println(router.lookup("192.168.1.130")); // expect C
        System.out.println(router.lookup("10.5.6.7"));       // expect D
        System.out.println(router.lookup("172.16.0.1"));     // expect null (no match)
    }

    //if input is "192.168.1.0/16"  then thsi split into  ip, prefixLen
    public void insertCidr(String cidr, String nextHop) {
        String[] parts = cidr.split("/");     // ["192.168.0.0", "16"]
        String ip = parts[0];                 // "192.168.0.0"
        int prefixLen = Integer.parseInt(parts[1]); // 16
        insert(ip, prefixLen, nextHop);
    }
}