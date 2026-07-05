package org.example.snowflake.storagecost;

import java.time.LocalDate;
import java.util.*;

public class StorageCostAllocationEngineTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testPart1_SpecExample();
        testPart2_MultipleDatabasesWithTie();
        testPart3_AnomalyAndInsufficientDataSkip();

        System.out.println();
        System.out.println("=== " + passed + " passed, " + failed + " failed ===");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // -----------------------------------------------------------------
    // Part 1: reproduce the worked example straight from the spec.
    // -----------------------------------------------------------------
    private static void testPart1_SpecExample() {
        System.out.println("--- Part 1: monthlyBillByTeam (spec example) ---");

        List<TableOwnership> ownership = List.of(
                new TableOwnership("table_1", "team_A", "db1"),
                new TableOwnership("table_2", "team_B", "db1")
        );
        List<StorageSnapshot> snapshots = List.of(
                new StorageSnapshot(LocalDate.parse("2024-01-01"), "table_1", 100.0),
                new StorageSnapshot(LocalDate.parse("2024-01-01"), "table_2", 50.0),
                new StorageSnapshot(LocalDate.parse("2024-01-02"), "table_1", 110.0)
        );
        List<PricingRule> pricing = List.of(
                new PricingRule(LocalDate.parse("2024-01-01"), 0.02)
        );

        Map<String, Double> result = StorageCostAllocationEngine.monthlyBillByTeam(
                ownership, snapshots, pricing, "2024-01");

        check("team_A == 4.20", result.get("team_A") == 4.20);
        check("team_B == 1.00", result.get("team_B") == 1.00);
        check("no extra teams in result", result.size() == 2);
    }

    // -----------------------------------------------------------------
    // Part 2: two databases - a clear winner in one, an exact tie (broken
    // alphabetically) in the other.
    // -----------------------------------------------------------------
    private static void testPart2_MultipleDatabasesWithTie() {
        System.out.println("--- Part 2: topSpenderPerDatabase (multi-db + tie) ---");

        List<TableOwnership> ownership = List.of(
                new TableOwnership("table_1", "team_A", "db1"),
                new TableOwnership("table_2", "team_B", "db1"),
                new TableOwnership("table_3", "team_C", "db2"),
                new TableOwnership("table_4", "team_D", "db2")
        );
        List<StorageSnapshot> snapshots = List.of(
                new StorageSnapshot(LocalDate.parse("2024-02-01"), "table_1", 100.0), // team_A: 1.00
                new StorageSnapshot(LocalDate.parse("2024-02-01"), "table_2", 50.0),  // team_B: 0.50
                new StorageSnapshot(LocalDate.parse("2024-02-01"), "table_3", 200.0), // team_C: 2.00
                new StorageSnapshot(LocalDate.parse("2024-02-01"), "table_4", 200.0)  // team_D: 2.00 (tie with C)
        );
        List<PricingRule> pricing = List.of(
                new PricingRule(LocalDate.parse("2024-02-01"), 0.01)
        );

        Map<String, TeamCost> result = StorageCostAllocationEngine.topSpenderPerDatabase(
                ownership, snapshots, pricing, "2024-02");

        check("db1 winner is team_A", result.get("db1").team().equals("team_A"));
        check("db1 winner cost == 1.00", result.get("db1").cost() == 1.00);
        check("db2 tie broken alphabetically -> team_C", result.get("db2").team().equals("team_C"));
        check("db2 winner cost == 2.00", result.get("db2").cost() == 2.00);
    }

    // -----------------------------------------------------------------
    // Part 3: team_X gets a real spike after exactly 7 prior days of data
    // (should be flagged); team_Y only ever accumulates exactly 7 days of
    // data total, so it never has 7 *prior* days before any evaluated day
    // (should never be flagged, regardless of values).
    // -----------------------------------------------------------------
    private static void testPart3_AnomalyAndInsufficientDataSkip() {
        System.out.println("--- Part 3: detectAnomalies (spike + insufficient-data boundary) ---");

        List<TableOwnership> ownership = List.of(
                new TableOwnership("table_x", "team_X", "db1"),
                new TableOwnership("table_y", "team_Y", "db1")
        );
        List<PricingRule> pricing = List.of(
                new PricingRule(LocalDate.parse("2024-03-01"), 1.0) // cost == size_gb, for readability
        );

        List<StorageSnapshot> snapshots = new ArrayList<>();
        // team_X: 7 normal days (cost 10 each), then a spike (50), then a normal-ish day (15)
        LocalDate d = LocalDate.parse("2024-03-01");
        for (int i = 0; i < 7; i++) {
            snapshots.add(new StorageSnapshot(d.plusDays(i), "table_x", 10.0));
        }
        snapshots.add(new StorageSnapshot(d.plusDays(7), "table_x", 50.0)); // day 8: spike
        snapshots.add(new StorageSnapshot(d.plusDays(8), "table_x", 15.0)); // day 9: not an anomaly

        // team_Y: exactly 7 days total, last one a huge spike - still must be skipped,
        // since the 7th day only has 6 *prior* days of data.
        LocalDate dy = LocalDate.parse("2024-04-01");
        for (int i = 0; i < 6; i++) {
            snapshots.add(new StorageSnapshot(dy.plusDays(i), "table_y", 10.0));
        }
        snapshots.add(new StorageSnapshot(dy.plusDays(6), "table_y", 1000.0)); // 7th day, still skipped

        List<AnomalyRecord> anomalies = StorageCostAllocationEngine.detectAnomalies(
                ownership, snapshots, pricing);

        check("exactly one anomaly detected", anomalies.size() == 1);
        if (!anomalies.isEmpty()) {
            AnomalyRecord a = anomalies.get(0);
            check("anomaly team == team_X", a.team().equals("team_X"));
            check("anomaly date == 2024-03-08", a.date().equals(LocalDate.parse("2024-03-08")));
            check("anomaly cost == 50.00", a.cost() == 50.00);
            check("anomaly rollingAvg == 10.00", a.rollingAvg() == 10.00);
        }
        check("team_Y never appears (insufficient prior data)",
                anomalies.stream().noneMatch(a -> a.team().equals("team_Y")));
    }

    private static void check(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  PASS - " + description);
        } else {
            failed++;
            System.out.println("  FAIL - " + description);
        }
    }
}
