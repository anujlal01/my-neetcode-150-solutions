package org.example.amazon;

/**
 *
 * You get two event streams:
 *
 * orders: a list of {userId, timestamp} — sorted by timestamp
 * ads: a list of {userId, timestamp} — sorted by timestamp
 *
 * For each user who appears in both lists,
 * find the smallest possible |order_timestamp - ad_timestamp| — i.e.,
 * pick one order-event and one ad-event belonging to that user such that their
 * timestamps are as close together as possible. Return that minimum gap per user.
 *
 * Why this is a "merge two sorted lists" problem in disguise: once you isolate
 * one user's order-timestamps and ad-timestamps, both sublists are still sorted
 * (since the original lists were sorted and you didn't reorder anything).
 * Finding the min absolute difference between two sorted lists is the classic two-pointer
 * merge-style scan — same "walk both pointers, advance whichever is smaller" idea as
 * mergeTwoLists, just tracking min-diff instead of merging.
 */
import java.util.*;

/**
 * MIN TIME DIFFERENCE BETWEEN ORDERS AND ADS
 * =============================================
 *
 * THE PROBLEM (in plain English):
 * We have two lists of events -- "orders" and "ads" -- both sorted by
 * timestamp. Each event belongs to a user (userId). For every user who
 * shows up in BOTH lists, we want to find: what is the smallest possible
 * time gap between one of their orders and one of their ads?
 *
 * THE ALGORITHM (in plain English):
 * Step 1: Split each big list into per-user buckets. So instead of one
 *         giant orders list, we get a separate mini-list of timestamps
 *         for each user -- and because we walk the original sorted list
 *         in order, each user's mini-list comes out already sorted too.
 *
 * Step 2: For each user, we now have two sorted lists of numbers
 *         (their order-times and their ad-times). We want the pair
 *         (one number from each list) that are closest together.
 *
 * Step 3: To find that closest pair WITHOUT comparing every order against
 *         every ad (which would be slow), we use two pointers -- one
 *         walking through the order-times, one walking through the
 *         ad-times, both starting at the beginning (since both lists
 *         are sorted).
 *
 *         At each step:
 *           - Measure the gap between the two pointers' current values.
 *           - Remember it if it's the smallest gap seen so far.
 *           - Move forward whichever pointer is pointing at the SMALLER
 *             value. Why? Because that pointer is "lagging behind" --
 *             moving it forward is the only way to possibly shrink the
 *             gap. Moving the pointer that's already ahead would only
 *             make the gap bigger or repeat a comparison we already made.
 *
 *         Keep doing this until one of the two pointers runs off the
 *         end of its list -- at that point we've already checked every
 *         pair that could possibly be the closest, so we stop.
 *
 * WHY THIS WORKS / WHY IT'S FAST:
 * This is the same two-pointer idea used to merge two sorted lists --
 * we're never "going backwards," so each pointer only ever moves forward,
 * visiting each element at most once. That makes this O(n) per user
 * instead of O(n^2) (comparing every order to every ad one by one).
 *
 * orders = [
 *   {userId: "A", timestamp: 100},
 *   {userId: "A", timestamp: 130},
 *   {userId: "B", timestamp: 50},
 * ]
 *
 * ads = [
 *   {userId: "A", timestamp: 90},
 *   {userId: "A", timestamp: 125},
 *   {userId: "B", timestamp: 200},
 * ]
 *
 * Step 1 — group by user:
 *
 * user_orders["A"] = [100, 130], user_ads["A"] = [90, 125]
 * user_orders["B"] = [50], user_ads["B"] = [200]
 *
 * Step 2 — two-pointer scan per user, user "A":
 * o_times = [100, 130]   a_times = [90, 125]
 * i=0, j=0: |100-90|=10   best=10   → o_times[0]=100 < a_times[0]=90? No (100>90) → j+=1
 * i=0, j=1: |100-125|=25  best=min(10,25)=10 → 100<125 → i+=1
 * i=1, j=1: |130-125|=5   best=min(10,5)=5   → 130<125? No → j+=1
 * j=2 → j out of bounds (len(a_times)=2) → loop ends
 *
 * same for User B
 *
 * TIME COMPLEXITY:  O(N log N) overall
 *   - N = total number of events across both lists
 *   - Grouping into buckets is O(N)
 *   - The two-pointer scan across all users combined only touches each
 *     event once, so that part is O(N)
 *   - The N log N comes from sorting each list by timestamp beforehand,
 *     IF the input isn't already guaranteed sorted (the problem states
 *     it is, so in that case this is actually just O(N) overall).
 *
 * SPACE COMPLEXITY: O(N) for the per-user bucket maps.
 */
public class MinTimeDiffOrdersAds {

    /**
     * Simple struct representing one event: which user it belongs to,
     * and when it happened.
     */
    public static class Event {
        String userId;
        long timestamp;

        public Event(String userId, long timestamp) {
            this.userId = userId;
            this.timestamp = timestamp;
        }
    }

    /**
     * Main method: given the sorted list of order-events and the sorted
     * list of ad-events, return a map from userId -> smallest time gap
     * between any one of their orders and any one of their ads.
     *
     * Users who appear in only one of the two lists (order-only or
     * ad-only) are skipped -- there's no pair to compare for them.
     */
    public Map<String, Long> minTimeDiff(List<Event> orders, List<Event> ads) {

        // ---- STEP 1: Group each list into per-user buckets of timestamps ----
        // Using LinkedHashMap here just to keep insertion order predictable
        // for debugging; a plain HashMap would work identically for correctness.
        Map<String, List<Long>> userOrders = new HashMap<>();
        Map<String, List<Long>> userAds = new HashMap<>();

        // Walk the orders list once, bucketing each timestamp under its userId.
        // Because "orders" is already sorted by timestamp, each per-user
        // bucket list naturally comes out sorted too -- no extra sort needed.
        for (Event e : orders) {
            userOrders
                    .computeIfAbsent(e.userId, k -> new ArrayList<>())
                    .add(e.timestamp);
        }

        // Same bucketing step for the ads list.
        for (Event e : ads) {
            userAds
                    .computeIfAbsent(e.userId, k -> new ArrayList<>())
                    .add(e.timestamp);
        }

        // This will hold our final answer: userId -> minimum gap found.
        Map<String, Long> result = new HashMap<>();

        // ---- STEP 2: For each user who has BOTH orders and ads, ----
        // ---- run the two-pointer scan to find their closest pair. ----
        for (String uid : userOrders.keySet()) {

            // Skip users who never placed an ad-click (no pair possible).
            if (!userAds.containsKey(uid)) continue;

            List<Long> oTimes = userOrders.get(uid); // this user's order timestamps, sorted
            List<Long> aTimes = userAds.get(uid);     // this user's ad timestamps, sorted

            // i = pointer into oTimes, j = pointer into aTimes.
            // Both start at the very first (earliest) timestamp.
            int i = 0, j = 0;

            // Track the smallest gap seen so far for this user.
            // Start it at "infinity" (Long.MAX_VALUE) so any real gap
            // we compute will immediately be smaller.
            long best = Long.MAX_VALUE;

            // Walk both pointers forward together until one list runs out.
            while (i < oTimes.size() && j < aTimes.size()) {

                // Compute the gap between the current order-time and ad-time.
                long diff = Math.abs(oTimes.get(i) - aTimes.get(j));

                // Update our running minimum if this gap is smaller.
                best = Math.min(best, diff);

                // Advance whichever pointer is currently "behind" (smaller
                // value) -- that's the only pointer move that could possibly
                // shrink the gap further. If they're equal, it doesn't matter
                // which one we move; moving oTimes's pointer is an arbitrary
                // but valid choice here.
                if (oTimes.get(i) <= aTimes.get(j)) {
                    i++; // order-time was behind (or tied) -- move it forward
                } else {
                    j++; // ad-time was behind -- move it forward
                }
            }

            // Record this user's best (smallest) gap found.
            result.put(uid, best);
        }

        return result;
    }
}