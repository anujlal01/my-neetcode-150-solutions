package org.example.amazon;

public class MergeSortedArrayInPlace {

    /**
     * Merges arr2 into arr1 in-place, in ascending sorted order.
     * <p>
     * Precondition (same as LeetCode 88): arr1 has length m + n, where the
     * first m elements are the real sorted data and the last n slots are
     * empty placeholders (commonly zero-filled) reserved for arr2's elements.
     * arr2 has exactly n real sorted elements.
     * <p>
     * Time complexity:  O(m + n) -- each element from both arrays is visited
     * and placed exactly once.
     * Space complexity: O(1) -- no auxiliary array; we merge directly into
     * the tail of arr1 using its existing unused capacity.
     */
    public void merge(int[] arr1, int m, int[] arr2, int n) {
        // i = index of the last REAL (already-filled) element in arr1.
        // arr1's real data occupies indices [0, m-1], so the last real
        // element is at index m-1.
        int i = m - 1;

        // j = index of the last element in arr2 (all of arr2 is real data).
        int j = n - 1;

        // k = index of the last slot in the combined array (arr1's full
        // length is m + n, so the last valid index is m+n-1). This is
        // where we'll place the next (largest-so-far-unplaced) value.
        int k = m + n - 1;

        // Walk from the back of both arrays toward the front, always
        // placing the larger of the two current candidates into the
        // last still-open slot (index k) of arr1. Because we're writing
        // into the *tail* of arr1 -- which is empty space we haven't
        // read from yet -- we never overwrite data we still need.
        while (i >= 0 && j >= 0) {
            if (arr1[i] > arr2[j]) {
                // arr1's current back element is bigger: it belongs in
                // this slot. Place it, then move arr1's pointer left.
                arr1[k] = arr1[i];
                i--;
            } else {
                // arr2's current back element is bigger (or equal --
                // ties go to arr2 here, which keeps the merge stable
                // with arr2 nodes landing after equal arr1 nodes when
                // read left to right).
                arr1[k] = arr2[j];
                j--;
            }
            // We just filled slot k, so the next open slot is one to the left.
            k--;
        }

        // If we exit the loop because i < 0, that means all of arr1's
        // original elements have already been placed (and correctly so,
        // since they were always compared before being left behind).
        // No cleanup loop is needed for leftover arr1 elements.
        //
        // But if we exit because j < 0 first, arr2 might still have
        // leftover elements at the front (smaller values) that haven't
        // been copied over yet. Copy them straight across -- there's no
        // more comparing to do, since arr1's remaining real elements
        // (indices 0..i) are already sitting in their correct final
        // positions relative to what's been placed so far.
        while (j >= 0) {
            arr1[k] = arr2[j];
            j--;
            k--;
        }
    }
}