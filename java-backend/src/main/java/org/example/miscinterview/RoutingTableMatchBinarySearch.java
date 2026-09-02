package org.example.miscinterview;


import java.util.*;

import java.util.*;

/**
 * PROBLEM: IP Routing Table — Longest Prefix Match (Sorted-Range variant)
 * -------------------------------------------------------------------------
 * Same problem as the trie version: given CIDR routes mapped to next-hops,
 * find the MOST SPECIFIC (longest prefix) route that contains an incoming
 * IPv4 address. This version avoids a custom trie and instead represents
 * each route as a numeric [start, end] range, stored in a sorted structure
 * (TreeMap) that supports binary search.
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
 * ALGORITHM:
 * ----------
 *
 * STEP 1 — Convert each route's CIDR block to a [start, end] pair of 32-bit
 *          integers. start = network address itself; end = start with all
 *          "free" host bits set to 1, i.e. start + 2^(32-prefixLen) - 1.
 *
 *   Shown in binary (start / end) and decimal, for each route:
 *
 *     192.168.0.0/16  (16 free bits, range size = 2^16 = 65,536)
 *       start binary: 11000000 10101000 00000000 00000000
 *       end   binary: 11000000 10101000 11111111 11111111
 *       start decimal = 3,232,235,520
 *       end   decimal = 3,232,301,055
 *
 *     192.168.1.0/24  (8 free bits, range size = 2^8 = 256)
 *       start binary: 11000000 10101000 00000001 00000000
 *       end   binary: 11000000 10101000 00000001 11111111
 *       start decimal = 3,232,235,776
 *       end   decimal = 3,232,236,031
 *
 *     192.168.1.128/25  (7 free bits, range size = 2^7 = 128)
 *       start binary: 11000000 10101000 00000001 10000000
 *       end   binary: 11000000 10101000 00000001 11111111
 *       start decimal = 3,232,235,904
 *       end   decimal = 3,232,236,031
 *
 *     10.0.0.0/8  (24 free bits, range size = 2^24 = 16,777,216)
 *       start binary: 00001010 00000000 00000000 00000000
 *       end   binary: 00001010 11111111 11111111 11111111
 *       start decimal = 167,772,160
 *       end   decimal = 184,549,375
 *
 *   Notice 192.168.1.0/24 and 192.168.1.128/25 share the exact same `end`
 *   (3,232,236,031) -- the /25 is the upper half of the /24 block, so it
 *   necessarily ends where the /24 block ends. This nesting is exactly why
 *   a single floorEntry() lookup isn't enough on its own (see Step 4).
 *
 * STEP 2 — Store all routes in a TreeMap<Long, Route> keyed by `start`.
 *          A TreeMap keeps keys in sorted order internally (red-black tree)
 *          and gives O(log n) floorEntry/lowerEntry/higherEntry operations.
 *
 *   After inserting all 4 routes, the TreeMap's keys in sorted order are:
 *
 *     key = 167,772,160     -> Route(10.0.0.0/8,       end=184,549,375,   D)
 *     key = 3,232,235,520   -> Route(192.168.0.0/16,   end=3,232,301,055, A)
 *     key = 3,232,235,776   -> Route(192.168.1.0/24,   end=3,232,236,031, B)
 *     key = 3,232,235,904   -> Route(192.168.1.128/25, end=3,232,236,031, C)
 *
 *   (This is conceptually the same sorted array we'd get from sorting a
 *   plain list by `start` -- TreeMap just maintains that order automatically
 *   as routes are inserted, instead of requiring a re-sort.)
 *
 * STEP 3 — Convert the incoming IP the same way as Step 1.
 *
 *     192.168.1.130
 *       binary:  11000000 10101000 00000001 10000010
 *       decimal: 3,232,235,906
 *
 * STEP 4 — Look up by binary-searching for the floor, then walking backward
 *          to account for nested ranges.
 *
 *   a) routesByStart.floorEntry(3,232,235,906) does an O(log n) search over
 *      the 4 keys {167772160, 3232235520, 3232235776, 3232235904} and
 *      returns the largest key <= target, which is 3,232,235,904
 *      -> lands directly on route C (192.168.1.128/25).
 *
 *   b) Check coverage: is 3,232,235,906 between C's start (3,232,235,904)
 *      and end (3,232,236,031)? Yes -> C is a valid match, prefixLen=25.
 *      This becomes bestMatch so far.
 *
 *   c) Walk backward with lowerEntry() to see if any earlier (less-specific)
 *      route also covers the target -- needed because ranges nest, so a
 *      valid but less-specific match could still be sitting behind the
 *      floor entry:
 *
 *        entry -> B (192.168.1.0/24):   3,232,235,776 <= 3,232,235,906 <= 3,232,236,031 ✓
 *                 covers target, but prefixLen 24 < 25, so bestMatch stays C
 *        entry -> A (192.168.0.0/16):   3,232,235,520 <= 3,232,235,906 <= 3,232,301,055 ✓
 *                 covers target, but prefixLen 16 < 25, so bestMatch stays C
 *        entry -> D (10.0.0.0/8):       167,772,160 <= 3,232,235,906, but
 *                 3,232,235,906 > 184,549,375 (D's end) -> does NOT cover, skip
 *        entry -> null (start of map) -> stop
 *
 *   Final answer: bestMatch = C (matches the trie result and our hand trace).
 *
 * WHY THE BACKWARD WALK DOESN'T BREAK THE COMPLEXITY:
 * -----------------------------------------------------
 *   A single IP address can be contained in at most 32 properly-nested CIDR
 *   ranges, because each more-specific containing range must have a STRICTLY
 *   longer prefix length than the one enclosing it, and prefix length only
 *   ranges from 0 to 32. So the backward walk is bounded by a constant
 *   (<= 32 steps) regardless of how many total routes n are in the table --
 *   it does NOT degrade to O(n).
 *
 * COMPLEXITY:
 * -----------
 * Let n = number of routes, b = 32 (IPv4 bit-length).
 *
 *   insert(route):  O(log n)          -- TreeMap insertion
 *   lookup(ip):     O(log n + b) = O(log n)
 *        - O(log n) for the floorEntry() binary search
 *        - O(b) = O(32) for the bounded backward walk (see above)
 *   space:          O(n)
 */
public class RoutingTableMatchBinarySearch {

    /** Represents one CIDR route as a numeric range plus metadata. */
    private static class Route {
        long start;
        long end;
        int prefixLen;
        String nextHop;

        Route(long start, long end, int prefixLen, String nextHop) {
            this.start = start;
            this.end = end;
            this.prefixLen = prefixLen;
            this.nextHop = nextHop;
        }
    }

    // Keyed by start address. Using long (not int) as the key to avoid
    // Java's signed-int overflow issues with addresses >= 128.x.x.x.
    private final TreeMap<Long, Route> routesByStart = new TreeMap<>();

    /**
     * Inserts a CIDR route.
     *
     * @param ip        network address, e.g. "192.168.1.0"
     * @param prefixLen prefix length /n
     * @param nextHop   next-hop identifier
     *
     *
     * rawIp = ipToLong("192.168.1.0") = 3,232,235,776
     * binary: 11000000 10101000 00000001 00000000
     * range size
     *  computes how many total addresses this block spans.
     * Example A (prefixLen=8): 32 - 8 = 24 free bits → rangeSize = 2^24 = 16,777,216
     * Example B (prefixLen=25): 32 - 25 = 7 free bits → rangeSize = 2^7 = 128
     *
     * prefixLen=8): shift left by 32-8=24:
     * 0xFFFFFFFFL << 24:
     *   11111111 11111111 11111111 11111111   (start)
     *   shift left 24 -> only the top 8 ones survive within 32 bits, rest becomes 0
     *   11111111 00000000 00000000 00000000
     * mask = 11111111 00000000 00000000 00000000
     * (the trailing & 0xFFFFFFFFL just clamps the result back to exactly 32 bits, since
     *  long is 64 bits and the shift could otherwise leave garbage 1s further left — a safety cleanup step)
     *
     * long start = rawIp & mask;
     * 11000000 10101000 00000001 00000000   (rawIp)
     * & 11111111 00000000 00000000 00000000   (mask)
     * -----------------------------------------
     *   11000000 00000000 00000000 00000000
     *
     * long end = start + rangeSize - 1
     * end = 3,221,225,472 + 16,777,216 - 1 = 3,238,002,687 →
     *                  decodes to 192.255.255.255 — the true last address of 192.0.0.0/8. ✅
     */
    public void insert(String ip, int prefixLen, String nextHop) {
        long rawIp = ipToLong(ip);

        //0xFFFFFFFFL << 32-prefixLen << 32-16:
        // 00000000 00000000 11111111 11111111 11111111 11111111 00000000 00000000
        //0xFFFFFFFFL  = 64 bit but only 32 bit are F
        //==00000000 00000000 00000000 00000000 11111111 11111111 11111111 11111111
        //mask =
        // 00000000 00000000 00000000 00000000 11111111 11111111 00000000 00000000
        //mask first 16 bit 1 and lower 16 bit 0
        long rangeSize = 1L << (32 - prefixLen); // 2^(32 - prefixLen)

        // Normalize: force any host bits (bits beyond prefixLen) to 0, so
        // start is always the TRUE network address, even if the caller
        // passed in an unnormalized IP like "192.168.1.0" for a /8.
        //   mask = the top prefixLen bits set to 1, rest 0
        //   e.g. prefixLen=8  -> mask = 11111111 00000000 00000000 00000000
        long mask = prefixLen == 0 ? 0L : (0xFFFFFFFFL << (32 - prefixLen)) & 0xFFFFFFFFL;
        long start = rawIp & mask;

        long end = start + rangeSize - 1;
        routesByStart.put(start, new Route(start, end, prefixLen, nextHop));
    }

    /**
     * Looks up the next-hop for an incoming IP using longest prefix match.
     *
     * @param ip the incoming IPv4 address
     * @return the next-hop of the most specific matching route, or null if
     *         no route matches
     *
     * floorEntry asks: "what's the largest key that is ≤ 3,232,235,906?" Scanning our sorted keys:
     * 167,772,160     <= 3,232,235,906  ✓ (candidate)
     * 3,232,235,520   <= 3,232,235,906  ✓ (candidate, bigger)
     * 3,232,235,776   <= 3,232,235,906  ✓ (candidate, bigger)
     * 3,232,235,904   <= 3,232,235,906  ✓ (candidate, bigger — this is the largest that still qualifies)
     * So floorEntry returns the entry for key 3,232,235,904 → Route C (192.168.1.128/25)
     *
     * floorEntry(x)   largest key ≤ xl
     * lowerEntry(x)    largest key strictly < x
     * ceilingEntry(x)  smallest key ≥ x
     * higherEntry(x)   smallest key strictly > x
     */
    public String lookup(String ip) {
        long target = ipToLong(ip);

        // Step 1: jump to the best starting candidate in O(log n).
        //largest key ≤ xl
        Map.Entry<Long, Route> entry = routesByStart.floorEntry(target);

        String bestMatch = null;
        int bestPrefixLen = -1; // track most specific match found

        // Step 2: walk backward checking coverage. Bounded to at most 32
        // iterations in practice since ranges can nest at most 32 deep,
        // but we let lowerEntry() naturally terminate at null (start of map).
        while (entry != null) {
            Route route = entry.getValue();
            if (target >= route.start && target <= route.end) {
                // This range covers the target -- is it more specific than
                // our current best?
                if (route.prefixLen > bestPrefixLen) {
                    bestPrefixLen = route.prefixLen;
                    bestMatch = route.nextHop;
                }
            }
            entry = routesByStart.lowerEntry(entry.getKey());
        }

        return bestMatch;
    }

    /** Converts a dotted-decimal IPv4 string into its unsigned 32-bit value, held in a long. */
    private static long ipToLong(String ip) {
        String[] octets = ip.split("\\.");
        long result = 0;
        for (String octet : octets) {
            result = (result << 8) | Long.parseLong(octet);
        }
        return result;
    }

    // ---- demo, matching our hand-traced example ----
    public static void main(String[] args) {
        RoutingTableMatchBinarySearch router = new RoutingTableMatchBinarySearch();
        router.insert("192.168.0.0", 16, "A");
        router.insert("192.168.1.0", 24, "B");
        router.insert("192.168.1.128", 25, "C");
        router.insert("10.0.0.0", 8, "D");

        System.out.println(router.lookup("192.168.1.130")); // expect C
        System.out.println(router.lookup("10.5.6.7"));       // expect D
        System.out.println(router.lookup("172.16.0.1"));     // expect null (no match)
    }
}