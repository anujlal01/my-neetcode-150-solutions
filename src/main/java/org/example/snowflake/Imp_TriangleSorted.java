package org.example.snowflake;

import java.util.HashSet;
import java.util.Set;

/**
 * TriangleSorted — three problems in one file:
 *
 *  Part 1 — isTriangleSorted(int[] arr)
 *    Returns true if the array is strictly increasing up to a single peak,
 *    then strictly decreasing.  No duplicates allowed anywhere.
 *    Both an increasing AND a decreasing part must exist.
 *    O(n) time, O(n) space  (HashSet for full duplicate detection)
 *
 *
 *
 *  Part 2 — searchTriangle(int[] arr, int target)
 *    Given array KNOWN to be triangle sorted, find target.
 *    O(log n) time, O(1) space via binary search on each slope.
 */
public class Imp_TriangleSorted {

    // ════════════════════════════════════════════════════════════════════════
    // PART 1 — isTriangleSorted   O(n) time  O(n) space
    // ════════════════════════════════════════════════════════════════════════

    /**
     * isTriangleSorted — full correctness with HashSet duplicate detection.
     *
     * ALGORITHM:
     *   Phase A — walk ascending slope, adding each element to a HashSet.
     *             Stop when arr[i] >= arr[i+1] (strict increase breaks).
     *   Validate peak — must not be at index 0 or n-1.
     *   Phase B — walk descending slope, adding each element to the HashSet.
     *             If any element is already in the set → duplicate → false.
     *   Validate end — must have consumed the entire array (i == n).
     */
    public static boolean isTriangleSorted(int[] arr) {

        if (arr == null || arr.length < 3) {
            return false;
        }

        Set<Integer> seen = new HashSet<>();
        int i = 0;
        int n = arr.length;

        // ── Phase A: ascending slope ──────────────────────────────────────────
        while (i < n - 1 && arr[i] < arr[i + 1]) {
            if (!seen.add(arr[i])) {
                return false; // duplicate found
            }
            i++;
        }

        // Validate peak — must have both slopes
        if (i == 0 || i == n - 1) {
            return false;
        }

        // Add peak
        if (!seen.add(arr[i])) {
            return false;
        }
        i++;

        // ── Phase B: descending slope ─────────────────────────────────────────
        while (i < n - 1 && arr[i] > arr[i + 1]) {
            if (!seen.add(arr[i])) {
                return false;
            }
            i++;
        }

        // Add last element
        if (!seen.add(arr[i])) {
            return false;
        }
        i++;

        // Must have consumed entire array — if not, shape is invalid
        return i == n;
    }



    // ════════════════════════════════════════════════════════════════════════
    // PART 2 — searchTriangle   O(log n) time  O(1) space
    // ════════════════════════════════════════════════════════════════════════

    /**
     * searchTriangle — find target in a known triangle sorted array.
     *
     * APPROACH:
     *   Step 1 — findPeak: binary search for the peak index  O(log n)
     *   Step 2 — binary search ascending left slope [0..peak]
     *   Step 3 — binary search descending right slope [peak..n-1]
     *
     * Total: O(log n).
     */
    public static boolean searchTriangle(int[] arr, int target) {
        if (arr == null || arr.length == 0) {
            return false;
        }
        int peakIndex = findPeak(arr);

        if (binarySearchAscending(arr, 0, peakIndex, target)) {
            return true;
        }
        return binarySearchDescending(arr, peakIndex, arr.length - 1, target);
    }

    /**
     * findPeak — binary search for the peak index.  O(log n).
     *
     * At each mid:
     *   arr[mid] < arr[mid+1] → still ascending → peak is to the right → lo = mid+1
     *   arr[mid] > arr[mid+1] → descending or at peak → hi = mid
     *
     * Loop ends when lo == hi == peak index.
     */
    private static int findPeak(int[] arr) {
        int lo = 0;
        int hi = arr.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] < arr[mid + 1]) {
                lo = mid + 1; // peak is to the right
            } else {
                hi = mid;     // peak is here or to the left
            }
        }
        return lo;
    }

    /**
     * binarySearchAscending — standard binary search on sorted ascending
     * subarray arr[lo..hi].  O(log n).
     */
    private static boolean binarySearchAscending(int[] arr, int lo, int hi, int target) {
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] == target)      return true;
            else if (arr[mid] < target)  lo = mid + 1;
            else                         hi = mid - 1;
        }
        return false;
    }

    /**
     * binarySearchDescending — binary search on sorted descending subarray
     * arr[lo..hi].  O(log n).
     *
     * Comparator is flipped vs ascending:
     *   arr[mid] < target → target is LEFT  (toward smaller indices = larger values)
     *   arr[mid] > target → target is RIGHT (toward larger indices = smaller values)
     */
    private static boolean binarySearchDescending(int[] arr, int lo, int hi, int target) {
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (arr[mid] == target)      return true;
            else if (arr[mid] < target)  hi = mid - 1;
            else                         lo = mid + 1;
        }
        return false;
    }

    // ════════════════════════════════════════════════════════════════════════
    // MAIN — tests
    // ════════════════════════════════════════════════════════════════════════

    static int passed = 0, failed = 0;

    static void check(String name, boolean condition) {
        System.out.println((condition ? "  PASS  " : "  FAIL  ") + name);
        if (condition) passed++; else failed++;
    }

    public static void main(String[] args) {

        System.out.println("══════════════════════════════════════════════════");
        System.out.println(" PART 1 — isTriangleSorted  O(n) space");
        System.out.println("══════════════════════════════════════════════════");

        check("[1,4,6,5,3] → true",
                isTriangleSorted(new int[]{1, 4, 6, 5, 3}));
        check("[1,2,3,2,1] → false  (cross-slope duplicates)",
                !isTriangleSorted(new int[]{1, 2, 3, 2, 1}));
        check("[1,3,3,2]   → false  (adjacent duplicate at peak)",
                !isTriangleSorted(new int[]{1, 3, 3, 2}));
        check("[1,2,3,4]   → false  (no descent)",
                !isTriangleSorted(new int[]{1, 2, 3, 4}));
        check("[4,3,2,1]   → false  (no ascent)",
                !isTriangleSorted(new int[]{4, 3, 2, 1}));
        check("[1,3,2,4,1] → false  (second ascent)",
                !isTriangleSorted(new int[]{1, 3, 2, 4, 1}));
        check("[1,2]       → false  (too short)",
                !isTriangleSorted(new int[]{1, 2}));
        check("[1,3,2]     → true   (minimal valid)",
                isTriangleSorted(new int[]{1, 3, 2}));

        System.out.println();

        System.out.println();
        System.out.println("══════════════════════════════════════════════════");
        System.out.println(" PART 2 — searchTriangle  O(log n)");
        System.out.println("══════════════════════════════════════════════════");

        int[] tri = {1, 4, 6, 5, 3};
        check("search 1 → true  (left slope start)",  searchTriangle(tri, 1));
        check("search 4 → true  (left slope middle)", searchTriangle(tri, 4));
        check("search 6 → true  (peak)",              searchTriangle(tri, 6));
        check("search 5 → true  (right slope middle)",searchTriangle(tri, 5));
        check("search 3 → true  (right slope end)",   searchTriangle(tri, 3));
        check("search 2 → false (absent)",            !searchTriangle(tri, 2));
        check("search 7 → false (above peak)",        !searchTriangle(tri, 7));
        check("search 0 → false (below min)",         !searchTriangle(tri, 0));

        System.out.println();
        System.out.printf("══ Results: %d passed, %d failed ══%n", passed, failed);
    }
}