package org.example.snowflake;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;

public class QuotaManager {

    // tenant_id -> resource_name -> limit
    private final Map<String, Map<String, Integer>> quotas;

    // tenant_id -> resource_name -> current usage
    private final Map<String, Map<String, Integer>> usage;

    // tenant_id -> ReentrantLock (one lock per tenant)
    private final Map<String, ReentrantLock> locks;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------
    public QuotaManager(Map<String, Map<String, Integer>> quotas) {
        this.quotas = new ConcurrentHashMap<>();
        this.usage  = new ConcurrentHashMap<>();
        this.locks  = new ConcurrentHashMap<>();

        for (Map.Entry<String, Map<String, Integer>> tenantEntry : quotas.entrySet()) {
            String tenantId = tenantEntry.getKey();

            // Deep-copy the quota map for this tenant
            this.quotas.put(tenantId, new ConcurrentHashMap<>(tenantEntry.getValue()));

            // Initialize usage to 0 for every resource this tenant has
            Map<String, Integer> usageMap = new ConcurrentHashMap<>();
            for (String resource : tenantEntry.getValue().keySet()) {
                usageMap.put(resource, 0);
            }
            this.usage.put(tenantId, usageMap);

            // One ReentrantLock per tenant
            this.locks.put(tenantId, new ReentrantLock());
        }
    }

    // -------------------------------------------------------------------------
    // consume — atomic check-then-update under tenant lock
    // -------------------------------------------------------------------------
    public boolean consume(String tenantId, String resource, int amount) {
        ReentrantLock lock = getOrCreateLock(tenantId);
        lock.lock();
        try {
            int currentUsage = getUsageInternal(tenantId, resource);  // current usage, 0 if unknown
            int limit        = getLimit(tenantId, resource);           // quota limit

            // Check: would this consumption exceed the limit?
            if (currentUsage + amount > limit) {
                return false;  // reject — do NOT record anything
            }

            // Allow — record the consumption
            usage.get(tenantId).put(resource, currentUsage + amount);
            return true;

        } finally {
            lock.unlock();  // always release, even if exception thrown
        }
    }

    // -------------------------------------------------------------------------
    // release — give back units; clamp to 0 (usage cannot go negative)
    // -------------------------------------------------------------------------
    public void release(String tenantId, String resource, int amount) {
        ReentrantLock lock = getOrCreateLock(tenantId);
        lock.lock();
        try {
            int currentUsage = getUsageInternal(tenantId, resource);

            // Clamp: never let usage go below 0
            int newUsage = Math.max(0, currentUsage - amount);
            usage.get(tenantId).put(resource, newUsage);

        } finally {
            lock.unlock();
        }
    }

    // -------------------------------------------------------------------------
    // getUsage — simple read; lock for consistency
    // -------------------------------------------------------------------------
    public int getUsage(String tenantId, String resource) {
        ReentrantLock lock = getOrCreateLock(tenantId);
        lock.lock();
        try {
            return getUsageInternal(tenantId, resource);
        } finally {
            lock.unlock();
        }
    }

    // -------------------------------------------------------------------------
    // updateQuota — just update the limit; do NOT touch usage
    //               future consume() calls will naturally block if over new limit
    // -------------------------------------------------------------------------
    public void updateQuota(String tenantId, String resource, int newLimit) {
        ReentrantLock lock = getOrCreateLock(tenantId);
        lock.lock();
        try {
            // Ensure the tenant quota map exists
            quotas.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>());
            quotas.get(tenantId).put(resource, newLimit);

            // Intentionally do NOT modify usage —
            // if usage > newLimit, future consumes are just blocked until
            // usage drops below newLimit via release() calls

        } finally {
            lock.unlock();
        }
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    // Get or lazily create a lock for a tenant (handles new tenants added later)
    private ReentrantLock getOrCreateLock(String tenantId) {
        return locks.computeIfAbsent(tenantId, k -> new ReentrantLock());
    }

    // Internal usage read — caller must already hold the lock
    private int getUsageInternal(String tenantId, String resource) {
        Map<String, Integer> tenantUsage = usage.get(tenantId);
        if (tenantUsage == null) return 0;
        return tenantUsage.getOrDefault(resource, 0);
    }

    // Internal limit read — caller must already hold the lock
    private int getLimit(String tenantId, String resource) {
        Map<String, Integer> tenantQuotas = quotas.get(tenantId);
        if (tenantQuotas == null) return 0;
        return tenantQuotas.getOrDefault(resource, 0);
    }

    // =========================================================================
    // Main — mirrors the example from the problem
    // =========================================================================
    public static void main(String[] args) {
        Map<String, Map<String, Integer>> config = new ConcurrentHashMap<>();
        Map<String, Integer> tenantAQuotas = new ConcurrentHashMap<>();
        tenantAQuotas.put("storage_bytes", 1000);
        tenantAQuotas.put("queries", 5);
        config.put("tenant_a", tenantAQuotas);

        QuotaManager qm = new QuotaManager(config);

        System.out.println(qm.consume("tenant_a", "storage_bytes", 400));  // true,  usage=400
        System.out.println(qm.consume("tenant_a", "storage_bytes", 700));  // false, would exceed 1000
        System.out.println(qm.consume("tenant_a", "storage_bytes", 600));  // true,  usage=1000
        qm.release("tenant_a", "storage_bytes", 200);                       // usage=800
        System.out.println(qm.consume("tenant_a", "storage_bytes", 150));  // true,  usage=950
        System.out.println(qm.getUsage("tenant_a", "storage_bytes"));      // 950

        qm.updateQuota("tenant_a", "storage_bytes", 900);                   // new limit=900
        System.out.println(qm.consume("tenant_a", "storage_bytes", 1));    // false, 950 > 900
        qm.release("tenant_a", "storage_bytes", 60);                        // usage=890
        System.out.println(qm.consume("tenant_a", "storage_bytes", 1));    // true,  891 <= 900
    }
}