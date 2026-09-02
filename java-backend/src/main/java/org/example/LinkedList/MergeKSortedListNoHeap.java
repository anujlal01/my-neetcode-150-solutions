package org.example.LinkedList;

public class MergeKSortedListNoHeap {
/*

The naive approach: merge one-by-one

You could do:

merge L1 + L2
       ↓
     R12

merge R12 + L3
       ↓
    R123

merge R123 + L4
       ↓
   R1234

merge R1234 + L5
       ↓
  ...

Visually:

L1 ─┐
    ├── R12 ─┐
L2 ─┘        │
             ├── R123 ─┐
L3 ──────────┘         │
                       ├── R1234 ─┐
L4 ────────────────────┘          │
                                  ├── ...
L5 ────────────────────────────────┘

The problem is that R12 gets scanned again when merging with L3.

Then all of R123 gets scanned again when merging with L4.

Then all of R1234 gets scanned again when merging with L5.

So the early nodes are repeatedly processed.

For example, a node originally in L1 might participate in:


L1 + L2          → touched
R12 + L3         → touched again
R123 + L4        → touched again
R1234 + L5       → touched again
R12345 + L6      → touched again
...

With k lists, an L1 node could be touched roughly k times.

That's why this approach can approach O(Nk).




** Divide-and-conquer: tournament bracket **

Instead, pair the lists:

L1   L2   L3   L4   L5   L6   L7   L8
│    │    │    │    │    │    │    │
└─┬──┘    └─┬──┘    └─┬──┘    └─┬──┘
  ↓          ↓          ↓          ↓
 R12        R34        R56        R78

Now merge those results:

R12          R34          R56          R78
 │            │            │            │
 └────┬───────┘            └────┬───────┘
      ↓                          ↓
    R1234                      R5678

Then:

R1234              R5678
   │                  │
   └────────┬─────────┘
            ↓
         R12345678

So the entire process is:

                    ALL 8 LISTS
                 /              \
             R1234              R5678
            /     \            /     \
          R12     R34        R56     R78
         /  \     /  \      /  \     /  \
        L1  L2   L3  L4    L5  L6   L7  L8

This is exactly like a tournament bracket.
 */
    /**
     * Entry point: merge k sorted linked lists into one sorted linked list,
     * using divide-and-conquer (no heap needed).
     *
     * Time complexity:  O(N log k)
     *   - N = total number of nodes across all lists
     *   - log k = depth of the recursion tree (like a binary merge tournament)
     *   - At each of the log k levels, every node is visited exactly once
     *     across all the merges happening at that level -> O(N) work per level.
     *
     * Space complexity: O(log k) for the recursion call stack
     *   (we're just rewiring existing nodes, not allocating new ones,
     *    except for the throwaway dummy nodes in mergeTwoLists).
     */
    public ListNode mergeKLists(ListNode[] lists) {
        // Guard against null array or empty array of lists.
        if (lists == null || lists.length == 0) return null;

        // Kick off the recursive divide-and-conquer over the full range
        // of indices [0, lists.length - 1].
        return merge(lists, 0, lists.length - 1);
    }

    /**
     * Recursively merges lists[left..right] (inclusive) into a single
     * sorted list, by splitting the range in half, solving each half,
     * then merging the two sorted results together.
     *
     * This is exactly the same divide-and-conquer shape as merge sort,
     * except the "leaves" are already-sorted linked lists instead of
     * single elements.
     */
    private ListNode merge(ListNode[] lists, int left, int right) {
        // Base case: a single list in this range -- nothing to merge,
        // just return it as-is (already sorted).
        if (left == right) return lists[left];

        // Split the range roughly in half. Using left + (right-left)/2
        // instead of (left+right)/2 avoids integer overflow for very
        // large indices (not a real concern here since array length is
        // bounded, but it's the standard safe idiom).
        int mid = left + (right - left) / 2;

        // Recursively merge the left half [left, mid] into one sorted list.
        ListNode l1 = merge(lists, left, mid);

        // Recursively merge the right half [mid+1, right] into one sorted list.
        ListNode l2 = merge(lists, mid + 1, right);

        // Merge the two sorted halves together into the final sorted list
        // for this range, and return it up to the caller.
        return mergeTwoLists(l1, l2);
    }

    /**
     * Standard merge of two sorted linked lists (same idea as the merge
     * step in merge sort, but on linked lists instead of arrays).
     *
     * Uses a dummy head node so we don't need special-case logic for
     * "what's the first node of the result" -- we just build off dummy.next
     * and discard dummy at the end.
     */
    private ListNode mergeTwoLists(ListNode l1, ListNode l2) {
        // dummy is a throwaway placeholder node; its .next will end up
        // pointing to the real head of the merged list.
        ListNode dummy = new ListNode(0);

        // curr always points to the last node placed into the merged list.
        // We advance it as we append nodes, and hook new nodes onto curr.next.
        ListNode curr = dummy;

        // Walk both lists simultaneously, always picking the smaller
        // front value between l1 and l2 to append next.
        while (l1 != null && l2 != null) {
            // Using <= (not <) makes the merge stable: when values tie,
            // we take from l1 first, so nodes from the earlier list in
            // the original array keep their relative order ahead of
            // equal-valued nodes from later lists.
            if (l1.val <= l2.val) {
                curr.next = l1;   // attach l1's node to the merged list
                l1 = l1.next;     // advance l1 to its next node
            } else {
                curr.next = l2;   // attach l2's node to the merged list
                l2 = l2.next;     // advance l2 to its next node
            }
            // Move curr forward to the node we just attached, so the
            // next attachment happens after it.
            curr = curr.next;
        }

        // At this point exactly one of l1/l2 is null (or both are).
        // Whichever list still has remaining nodes is already sorted,
        // so we can just splice the whole remainder on in O(1) --
        // no need to walk it node by node.
        curr.next = (l1 != null) ? l1 : l2;

        // dummy.next is the real head of the merged list (dummy itself
        // was never part of the actual data).
        return dummy.next;
    }
}