package org.example.snowflake.storagecost;

import java.time.LocalDate;

/**
 * Input: one row per table indicating which team owns it and which database it lives in.
 * Mirrors the `ownership` input from the spec: {table_id, team, database}.
 * Treated as a static, current-state mapping (no ownership history) per the spec.
 */
record TableOwnership(String tableId, String team, String database) {}

/**
 * Input: daily storage size snapshot for a single table.
 * Mirrors the `snapshots` input: {date, table_id, size_gb}.
 */
record StorageSnapshot(LocalDate date, String tableId, double sizeGb) {}

/**
 * Input: per-GB-per-day price effective from a given date until superseded by the
 * next pricing row. Resolved via "latest effective_date <= target date".
 */
record PricingRule(LocalDate effectiveDate, double costPerGbPerDay) {}

/**
 * Output of Part 2 (top spender per database): the winning team and their cost.
 * Mirrors the Python return type tuple[str, float].
 */
record TeamCost(String team, double cost) {}

/**
 * Output of Part 3 (anomaly detection): one flagged (team, date) pair.
 */
record AnomalyRecord(String team, LocalDate date, double cost, double rollingAvg) {}
