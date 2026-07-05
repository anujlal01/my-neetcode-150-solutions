package org.example.snowflake;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ════════════════════════════════════════════════════════════════════════════
// INTERFACE  (unchanged from previous versions)
// ════════════════════════════════════════════════════════════════════════════

/**
 * ThermostatDatabase — contract for the in-memory thermostat backend.
 *
 * WRITE
 * ─────
 * insert(epochSeconds, temperature)
 *   Records a sensor reading.  If a reading already exists at the exact same
 *   timestamp it is OVERWRITTEN (last-write-wins / sensor-correction semantics).
 *
 * READ — point query  (floor semantics)
 * ──────────────────────────────────────
 * getTemperature(t) → Optional<Double>
 *   1. Exact match at t          → return that temperature.
 *   2. No exact match            → return temperature at the largest stored
 *                                  timestamp that is strictly less than t.
 *   3. t is before ALL data      → return Optional.empty().
 *
 * READ — range query
 * ──────────────────
 * getRange(t1, t2) → List<Reading>
 *   All readings where t1 <= timestamp <= t2, in ascending order.
 *   Empty list if none qualify or t1 > t2.
 */
interface ThermostatDatabase {

    DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static long toEpoch(String ts) {
        return LocalDateTime.parse(ts, FMT).toEpochSecond(ZoneOffset.UTC);
    }

    static String fromEpoch(long e) {
        return LocalDateTime.ofEpochSecond(e, 0, ZoneOffset.UTC).format(FMT);
    }

    void insert(long epochSeconds, double temperature);

    default void insert(String ts, double temperature) {
        insert(toEpoch(ts), temperature);
    }

    Optional<Double> getTemperature(long epochSeconds);

    default Optional<Double> getTemperature(String ts) {
        return getTemperature(toEpoch(ts));
    }

    List<Reading> getRange(long t1, long t2);

    default List<Reading> getRange(String t1, String t2) {
        return getRange(toEpoch(t1), toEpoch(t2));
    }
}

// ════════════════════════════════════════════════════════════════════════════
// VALUE OBJECT
// ════════════════════════════════════════════════════════════════════════════

class Reading {
    final long   epochSeconds;
    final String timestamp;
    final double temperature;

    Reading(long epochSeconds, double temperature) {
        this.epochSeconds = epochSeconds;
        this.temperature  = temperature;
        this.timestamp    = ThermostatDatabase.fromEpoch(epochSeconds);
    }

    @Override public String toString() {
        return timestamp + "  " + temperature;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// NODE  —  one node in the BST
// ════════════════════════════════════════════════════════════════════════════

/**
 * Node — a single node in the plain BST.
 *
 * Each node holds:
 *   key         — epoch-seconds; the BST ordering property is based on this.
 *   temperature — the payload stored at this key.
 *   left        — pointer to the subtree with ALL keys < this.key.
 *   right       — pointer to the subtree with ALL keys > this.key.
 *
 * There is no parent pointer — we use recursive calls to track the path
 * back up the tree, which is simpler and sufficient for this use case.
 */
class Node {
    long   key;
    double temperature;
    Node   left;   // keys < this.key
    Node   right;  // keys > this.key

    Node(long key, double temperature) {
        this.key         = key;
        this.temperature = temperature;
        this.left        = null;  // new node is always a leaf
        this.right       = null;
    }
}

// ════════════════════════════════════════════════════════════════════════════
// IMPLEMENTATION  —  Plain BST  (no balancing)
// ════════════════════════════════════════════════════════════════════════════

/**
 * PlainBSTThermostatDB — implementation backed by a hand-built Binary Search
 * Tree with NO self-balancing logic.
 *
 * BST PROPERTY (invariant maintained at every node):
 *   ALL keys in node.left  subtree  <  node.key
 *   ALL keys in node.right subtree  >  node.key
 *
 * This property is what makes binary search possible on the tree — at each
 * node we can eliminate half the remaining tree by comparing the query key
 * to node.key and going left or right.
 *
 * COMPLEXITY
 * ──────────
 *   insert         O(log n) average   O(n) worst case (sorted input → skewed)
 *   getTemperature O(log n) average   O(n) worst case
 *   getRange       O(log n + k) avg   O(n) worst case  (k = result count)
 *
 * DEGENERATION WARNING
 * ────────────────────
 * A plain BST built from sorted input degenerates into a right-skewed linked
 * list because every new key is larger than all existing ones and always goes
 * to the right child.  For thermostat data (timestamps arrive in chronological
 * order) this worst case is the COMMON case.
 *
 * The AVL implementation fixes this with rotation logic.  This implementation
 * is provided first to clearly show the base structure before balancing is
 * added.
 */
class PlainBSTThermostatDB implements ThermostatDatabase {

    /**
     * root — the entry point of the BST.
     * null means the tree is empty (no readings stored yet).
     */
    private Node root = null;

    // ── write ────────────────────────────────────────────────────────────────

    /**
     * insert — O(log n) average, O(n) worst case.
     *
     * Delegates to the recursive helper insertNode() which walks the tree
     * from the root down to the correct leaf position and places the new node
     * there.  The helper returns the (possibly new) root of each subtree so
     * that the tree structure is wired up correctly on the way back up the
     * recursion.
     */
    @Override
    public void insert(long epochSeconds, double temperature) {
        // insertNode returns the updated subtree root.
        // For the first insert this sets root from null to the new node.
        root = insertNode(root, epochSeconds, temperature);
    }

    /**
     * insertNode — recursive BST insert.
     *
     * BASE CASE:
     *   node == null  →  we have reached an empty slot; create and return a
     *                    new leaf node.  This new node will be wired in by the
     *                    caller assigning the return value to its left or right.
     *
     * RECURSIVE CASE:
     *   Compare epochSeconds to node.key:
     *     <  →  the new key belongs in the LEFT subtree; recurse left.
     *     >  →  the new key belongs in the RIGHT subtree; recurse right.
     *     == →  exact match (duplicate timestamp); overwrite temperature only,
     *           no structural change needed.
     *
     * After the recursive call we return node (unchanged structurally) so the
     * parent can re-assign its child pointer.  This "return the subtree root"
     * pattern is the standard way to build BSTs recursively in Java without
     * parent pointers.
     *
     * @param node        current subtree root (may be null)
     * @param epochSeconds key to insert
     * @param temperature  payload
     * @return the subtree root after insertion
     */
    private Node insertNode(Node node, long epochSeconds, double temperature) {

        // BASE CASE — empty slot found; this is where the new node lives
        if (node == null) {
            return new Node(epochSeconds, temperature);
        }

        if (epochSeconds < node.key) {
            // New key is smaller → insert into left subtree.
            // The return value is the (possibly new) left child.
            node.left = insertNode(node.left, epochSeconds, temperature);

        } else if (epochSeconds > node.key) {
            // New key is larger → insert into right subtree.
            node.right = insertNode(node.right, epochSeconds, temperature);

        } else {
            // epochSeconds == node.key → duplicate timestamp.
            // Overwrite the temperature; tree structure stays the same.
            node.temperature = temperature;
        }

        // Return this node so the parent can re-link its child pointer.
        return node;
    }

    // ── read: point query ────────────────────────────────────────────────────

    /**
     * getTemperature — floor-semantics point query.
     * O(log n) average, O(n) worst case.
     *
     * Delegates to floorNode() which walks the tree tracking the best
     * candidate seen so far (the largest key <= query).
     */
    @Override
    public Optional<Double> getTemperature(long epochSeconds) {
        Node result = floorNode(root, epochSeconds);
        return result == null ? Optional.empty()
                : Optional.of(result.temperature);
    }

    /**
     * floorNode — finds the node with the largest key <= epochSeconds.
     *
     * At each node we face one of three cases:
     *
     *   node.key == epochSeconds
     *     → exact match; this IS the floor, return immediately.
     *
     *   node.key > epochSeconds
     *     → this node is too large to be the floor.
     *        The floor (if it exists) must be in the LEFT subtree.
     *        Recurse left; do NOT update the best candidate.
     *
     *   node.key < epochSeconds
     *     → this node is a valid floor CANDIDATE (largest seen so far <= query).
     *        But there might be a closer (larger) key in the RIGHT subtree that
     *        is still <= epochSeconds.
     *        Recurse right with this node as the current best candidate.
     *        If the right subtree returns null (nothing better found), this
     *        node remains the best floor.
     *
     * Visual example:
     *   Tree keys: 10:01, 10:02, 11:02   query: 10:30
     *
     *   visit 10:01  → 10:01 < 10:30  candidate=10:01  go right
     *   visit 10:02  → 10:02 < 10:30  candidate=10:02  go right
     *   visit 11:02  → 11:02 > 10:30  go left
     *   null         → return null  (no better candidate in right of 10:02)
     *   back at 10:02 → right returned null → return 10:02  ✓
     *
     * @param node         current subtree root
     * @param epochSeconds query timestamp
     * @return node with the floor key, or null if no floor exists
     */
    private Node floorNode(Node node, long epochSeconds) {

        // BASE CASE — fell off the tree; no floor in this subtree
        if (node == null) {
            return null;
        }

        if (epochSeconds == node.key) {
            // Exact match — best possible floor
            return node;
        }

        if (epochSeconds < node.key) {
            // Current node is too large; floor must be to the left
            return floorNode(node.left, epochSeconds);
        }

        // node.key < epochSeconds — current node is a valid candidate.
        // Try to find something better (larger but still <= query) in the right.
        Node betterCandidate = floorNode(node.right, epochSeconds);

        // If right subtree found a better candidate use it; otherwise this node
        // is the closest floor.
        return betterCandidate != null ? betterCandidate : node;
    }

    // ── read: range query ────────────────────────────────────────────────────

    /**
     * getRange — inclusive range query [t1, t2].
     * O(log n + k) average, O(n) worst case.
     *
     * Uses an IN-ORDER traversal (left → node → right) which visits BST nodes
     * in ascending key order — so results are naturally sorted without any
     * extra sorting step.
     *
     * We prune the traversal at each node:
     *   - If node.key < t1  → left subtree has no qualifying keys; skip left.
     *   - If node.key > t2  → right subtree has no qualifying keys; skip right.
     * This pruning is what gives O(log n + k) instead of O(n).
     */
    @Override
    public List<Reading> getRange(long t1, long t2) {
        if (t1 > t2) {
            return Collections.emptyList();
        }
        List<Reading> result = new ArrayList<>();
        rangeTraversal(root, t1, t2, result);
        return result;
    }

    /**
     * rangeTraversal — recursive in-order traversal with pruning.
     *
     * In-order = left subtree first, then current node, then right subtree.
     * Because of the BST property this visits keys in ascending order.
     *
     * PRUNING:
     *   Only recurse left  if node.key > t1  (left subtree may have keys >= t1)
     *   Only recurse right if node.key < t2  (right subtree may have keys <= t2)
     *
     * @param node   current subtree root
     * @param t1     range lower bound (inclusive)
     * @param t2     range upper bound (inclusive)
     * @param result accumulator list (appended in ascending key order)
     */
    private void rangeTraversal(Node node, long t1, long t2, List<Reading> result) {

        // BASE CASE — fell off the tree
        if (node == null) {
            return;
        }

        // Recurse LEFT only if there may be qualifying keys there.
        // Left subtree keys are all < node.key.
        // If node.key <= t1 then ALL left keys are < t1 → prune left.
        if (node.key > t1) {
            rangeTraversal(node.left, t1, t2, result);
        }

        // Visit current node if it falls within [t1, t2]
        if (node.key >= t1 && node.key <= t2) {
            result.add(new Reading(node.key, node.temperature));
        }

        // Recurse RIGHT only if there may be qualifying keys there.
        // Right subtree keys are all > node.key.
        // If node.key >= t2 then ALL right keys are > t2 → prune right.
        if (node.key < t2) {
            rangeTraversal(node.right, t1, t2, result);
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// MAIN — smoke test
// ════════════════════════════════════════════════════════════════════════════

public class Imp_BSTTemperatureRangeSearch {

    public static void main(String[] args) {

        ThermostatDatabase db = new PlainBSTThermostatDB();

        // seed data from the problem image
        db.insert("2023-01-01 10:01:01", 24.6);
        db.insert("2023-01-01 10:02:02", 24.7);
        db.insert("2023-01-01 11:02:00", 27.6);

        // ── point queries ────────────────────────────────────────────────────
        System.out.println("── Point queries (floor semantics) ──");
        System.out.println(db.getTemperature("2023-01-01 10:00:00")); // empty   (before all data)
        System.out.println(db.getTemperature("2023-01-01 10:01:01")); // 24.6    (exact)
        System.out.println(db.getTemperature("2023-01-01 10:30:00")); // 24.7    (floor=10:02:02)
        System.out.println(db.getTemperature("2023-01-01 11:05:00")); // 27.6    (floor=11:02:00)

        // ── range queries ────────────────────────────────────────────────────
        System.out.println("\n── Range queries ──");
        db.getRange("2023-01-01 10:00:00", "2023-01-01 11:00:00")
                .forEach(System.out::println);   // 10:01:01 and 10:02:02 only

        System.out.println();
        db.getRange("2023-01-01 10:00:00", "2023-01-01 12:00:00")
                .forEach(System.out::println);   // all three readings

        // ── overwrite ────────────────────────────────────────────────────────
        System.out.println("\n── Overwrite ──");
        db.insert("2023-01-01 10:01:01", 99.9);
        System.out.println(db.getTemperature("2023-01-01 10:01:01")); // 99.9
    }
}
