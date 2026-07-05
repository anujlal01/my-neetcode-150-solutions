package org.example.snowflake;

import java.util.*;

public class KeyValueCacheWithTransactions {

    // ── Main committed store ─────────────────────────────────────────────────
    // This is the source of truth — only committed values live here.
    // Reads fall back to this if no staged value exists in active transaction.
    private final Map<String, String> mainStore = new HashMap<>();

    // ── Transaction stack ────────────────────────────────────────────────────
    // Each element represents one transaction layer.
    // We use a Deque as a stack — top of stack = innermost active transaction.
    //
    // Why a stack?
    // To support NESTED transactions:
    //   begin()   → push new layer
    //   commit()  → pop layer, merge into layer below (or mainStore)
    //   rollback()→ pop layer, discard everything in it
    //
    // Example:
    //   begin()        → stack: [T1]
    //   begin()        → stack: [T1, T2]   T2 is innermost
    //   commit()       → stack: [T1]       T2 merged into T1
    //   rollback()     → stack: []         T1 discarded
    private final Deque<Map<String, String>> transactionStack = new ArrayDeque<>();

    // ── DELETED sentinel ─────────────────────────────────────────────────────
    // Problem: how do we represent a DELETE inside a transaction?
    // We cannot just remove the key from the staged map because then
    // get() would fall through to mainStore and return the old value.
    //
    // Solution: use a special sentinel value to mark "this key was deleted
    // in this transaction". When get() sees this sentinel, it returns null.
    private static final String DELETED = "__DELETED__";

    // ────────────────────────────────────────────────────────────────────────
    // BEGIN
    // ────────────────────────────────────────────────────────────────────────
    // Start a new transaction.
    // Push a fresh empty map onto the stack.
    // All subsequent puts/deletes will be staged in this map
    // until commit() or rollback() is called.
    public void begin() {
        transactionStack.push(new HashMap<>());
        System.out.println("Transaction started. Depth: " + transactionStack.size());
    }

    // ────────────────────────────────────────────────────────────────────────
    // PUT
    // ────────────────────────────────────────────────────────────────────────
    // Store a key-value pair.
    //
    // If a transaction is active:
    //   → stage the write in the top transaction layer only
    //   → mainStore is NOT touched yet
    //   → value is visible to get() within this transaction
    //   → other transactions cannot see it
    //
    // If no transaction is active:
    //   → write directly to mainStore
    public void put(String key, String value) {
        if (!transactionStack.isEmpty()) {
            // Stage write in innermost active transaction
            // peek() gives us top of stack without removing it
            transactionStack.peek().put(key, value);
            System.out.println("Staged put: " + key + "=" + value
                    + " in transaction depth " + transactionStack.size());
        } else {
            // No active transaction — write directly to committed store
            mainStore.put(key, value);
            System.out.println("Direct put: " + key + "=" + value);
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // GET
    // ────────────────────────────────────────────────────────────────────────
    // Retrieve value for a key.
    //
    // Search order:
    //   1. Innermost transaction layer (top of stack)
    //   2. Next outer transaction layer
    //   3. ... all the way down the stack
    //   4. mainStore as final fallback
    //
    // This gives us "read your own writes" within a transaction.
    // If we find a DELETED sentinel at any layer, return null immediately.
    //
    // Why search all layers?
    // Consider nested transactions:
    //   put("x", "1")          → mainStore
    //   begin()                → T1
    //   put("x", "2")          → staged in T1
    //   begin()                → T2 (nested)
    //   get("x")               → T2 has nothing, look in T1 → find "2"
    public String get(String key) {
        // Walk stack from top (innermost) to bottom (outermost)
        for (Map<String, String> layer : transactionStack) {
            if (layer.containsKey(key)) {
                String value = layer.get(key);

                // DELETED sentinel means key was deleted in this transaction
                if (value.equals(DELETED)) {
                    System.out.println("Get: " + key + "=null (deleted in transaction)");
                    return null;
                }

                System.out.println("Get: " + key + "=" + value + " (from transaction layer)");
                return value;
            }
            // Key not in this layer — fall through to next outer layer
        }

        // Not found in any transaction layer — check committed store
        String value = mainStore.get(key);
        System.out.println("Get: " + key + "=" + value + " (from mainStore)");
        return value;
    }

    // ────────────────────────────────────────────────────────────────────────
    // DELETE
    // ────────────────────────────────────────────────────────────────────────
    // Remove a key.
    //
    // If a transaction is active:
    //   → stage a DELETED sentinel in the top transaction layer
    //   → mainStore is NOT touched yet
    //   → get() will see the sentinel and return null within this transaction
    //   → on commit(), the real delete propagates to mainStore
    //
    // If no transaction is active:
    //   → delete directly from mainStore
    public void delete(String key) {
        if (!transactionStack.isEmpty()) {
            // Stage deletion using sentinel value
            transactionStack.peek().put(key, DELETED);
            System.out.println("Staged delete: " + key
                    + " in transaction depth " + transactionStack.size());
        } else {
            mainStore.remove(key);
            System.out.println("Direct delete: " + key);
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // COMMIT
    // ────────────────────────────────────────────────────────────────────────
    // Apply all staged changes from the innermost transaction.
    //
    // Pop the top layer off the stack.
    // Merge it into the layer below (if nested) or into mainStore (if outermost).
    //
    // How merge works:
    //   → for each key in popped layer:
    //       if value is DELETED sentinel → remove key from target
    //       otherwise                   → put key=value into target
    //
    // Why merge into layer below instead of mainStore directly?
    // Because outer transaction has not committed yet.
    // Inner commit only promotes changes one level up, not all the way.
    //
    // Example:
    //   begin()          → stack: [T1]
    //   put("x", "1")   → staged in T1
    //   begin()          → stack: [T1, T2]
    //   put("x", "2")   → staged in T2
    //   commit()         → pop T2, merge into T1 → T1 now has x=2
    //                      mainStore still unchanged
    //   commit()         → pop T1, merge into mainStore → mainStore has x=2
    public void commit() {
        if (transactionStack.isEmpty()) {
            System.out.println("No active transaction to commit.");
            return;
        }

        // Pop innermost transaction layer
        Map<String, String> committed = transactionStack.pop();

        if (!transactionStack.isEmpty()) {
            // Nested transaction — merge into next outer layer
            Map<String, String> outerLayer = transactionStack.peek();
            for (Map.Entry<String, String> entry : committed.entrySet()) {
                // Just overwrite outer layer — outer layer will handle
                // DELETED sentinel correctly when it commits later
                outerLayer.put(entry.getKey(), entry.getValue());
            }
            System.out.println("Inner transaction committed into outer layer. "
                    + "Remaining depth: " + transactionStack.size());
        } else {
            // Outermost transaction — merge into mainStore
            for (Map.Entry<String, String> entry : committed.entrySet()) {
                if (entry.getValue().equals(DELETED)) {
                    // Staged deletion — remove from mainStore
                    mainStore.remove(entry.getKey());
                } else {
                    // Staged write — apply to mainStore
                    mainStore.put(entry.getKey(), entry.getValue());
                }
            }
            System.out.println("Transaction committed to mainStore.");
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // ROLLBACK
    // ────────────────────────────────────────────────────────────────────────
    // Discard all staged changes in the innermost transaction.
    // Simply pop the top layer and throw it away.
    // mainStore is completely untouched.
    // Outer transaction layers are also untouched.
    public void rollback() {
        if (transactionStack.isEmpty()) {
            System.out.println("No active transaction to rollback.");
            return;
        }

        transactionStack.pop();
        System.out.println("Transaction rolled back. "
                + "Remaining depth: " + transactionStack.size());
    }

    // ────────────────────────────────────────────────────────────────────────
    // MAIN — test all scenarios
    // ────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        KeyValueCacheWithTransactions cache = new KeyValueCacheWithTransactions();

        System.out.println("\n── Test 1: Basic commit ─────────────────────────");
        cache.put("x", "1");           // direct to mainStore
        cache.begin();
        cache.put("x", "2");           // staged in T1
        System.out.println(cache.get("x")); // 2 — reads staged value
        cache.commit();
        System.out.println(cache.get("x")); // 2 — committed to mainStore

        System.out.println("\n── Test 2: Basic rollback ───────────────────────");
        cache.begin();
        cache.put("x", "999");         // staged in T1
        System.out.println(cache.get("x")); // 999 — reads staged
        cache.rollback();
        System.out.println(cache.get("x")); // 2 — staged discarded, mainStore unchanged

        System.out.println("\n── Test 3: Delete inside transaction ────────────");
        cache.begin();
        cache.delete("x");             // staged DELETED sentinel
        System.out.println(cache.get("x")); // null — sees sentinel
        cache.commit();
        System.out.println(cache.get("x")); // null — deleted from mainStore

        System.out.println("\n── Test 4: Nested transactions ──────────────────");
        cache.put("y", "100");         // direct to mainStore
        cache.begin();                 // T1
        cache.put("y", "200");         // staged in T1
        cache.begin();                 // T2 nested
        cache.put("y", "300");         // staged in T2
        System.out.println(cache.get("y")); // 300 — innermost T2
        cache.commit();                // T2 merged into T1, y=300 in T1
        System.out.println(cache.get("y")); // 300 — from T1
        cache.rollback();              // T1 discarded
        System.out.println(cache.get("y")); // 100 — back to mainStore

        System.out.println("\n── Test 5: Read your own writes ─────────────────");
        cache.put("a", "original");
        cache.begin();
        cache.put("a", "modified");
        System.out.println(cache.get("a")); // modified — sees own staged write
        cache.put("b", "new");
        System.out.println(cache.get("b")); // new — sees own staged write
        cache.commit();
        System.out.println(cache.get("a")); // modified — committed
        System.out.println(cache.get("b")); // new — committed
    }
}