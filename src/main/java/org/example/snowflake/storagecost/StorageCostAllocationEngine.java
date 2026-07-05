package org.example.snowflake.storagecost;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * Storage Cost Allocation Engine.
 *
 * Design notes (matches the schema discussion):
 *   - All money math is done in BigDecimal, built from doubles via BigDecimal.valueOf(double)
 *     (NOT `new BigDecimal(double)`, which would drag in binary floating-point noise from the
 *     double's exact binary representation). Rounding to 2 decimal places happens exactly once,
 *     on the final accumulated total - never on intermediate per-day values, since rounding
 *     per-day first would compound differently than rounding once at the end.
 *   - Pricing lookups use a TreeMap<LocalDate, Double> so "latest effective_date <= date" is a
 *     single O(log P) floorEntry() call instead of a linear scan per snapshot.
 *   - Orphaned snapshots (table_id not present in ownership) and snapshots with no applicable
 *     price (date before the earliest pricing effective_date) are skipped defensively rather
 *     than throwing - in a real pipeline these are realistic data-quality cases and the spec
 *     doesn't define a contract for them, so this is a judgment call worth flagging.
 */
public class StorageCostAllocationEngine {

    // ---------------------------------------------------------------------
    // Shared helpers - built once per call, reused across the loop. Mirrors the
    // CORE-layer idea from the schema scheduler.txt: derive table->team and date->price
    // lookups a single time rather than re-deriving them per report.
    // ---------------------------------------------------------------------

    private static Map<String, TableOwnership> buildOwnershipIndex(List<TableOwnership> ownership) {
        Map<String, TableOwnership> index = new HashMap<>();
        for (TableOwnership o : ownership) {
            index.put(o.tableId(), o);
        }
        return index;
    }

    private static TreeMap<LocalDate, Double> buildPriceIndex(List<PricingRule> pricing) {
        TreeMap<LocalDate, Double> index = new TreeMap<>();
        for (PricingRule p : pricing) {
            index.put(p.effectiveDate(), p.costPerGbPerDay());
        }
        return index;
    }

    /** size_gb * price-as-of(date), or null if no pricing row is effective on or before that date. */
    private static BigDecimal costForSnapshot(StorageSnapshot s, TreeMap<LocalDate, Double> priceIndex) {
        Map.Entry<LocalDate, Double> priceEntry = priceIndex.floorEntry(s.date());
        if (priceEntry == null) {
            return null;
        }
        return BigDecimal.valueOf(s.sizeGb()).multiply(BigDecimal.valueOf(priceEntry.getValue()));
    }

    private static boolean isInMonth(LocalDate date, String month) {
        // month is "YYYY-MM"; date.toString() is "YYYY-MM-DD" -> prefix compare is exact and cheap
        return date.toString().startsWith(month);
    }

    // ---------------------------------------------------------------------
    // Part 1: Monthly Bill by Team
    // ---------------------------------------------------------------------

    /**
     * For each team, total storage cost for the given month.
     * Only snapshot rows that exist are billed - per the spec's clarification, a missing
     * day contributes $0, so there's no need to enumerate every calendar day in the month.
     */
    public static Map<String, Double> monthlyBillByTeam(
            List<TableOwnership> ownership,
            List<StorageSnapshot> snapshots,
            List<PricingRule> pricing,
            String month
    ) {
        Map<String, TableOwnership> ownershipIndex = buildOwnershipIndex(ownership);
        TreeMap<LocalDate, Double> priceIndex = buildPriceIndex(pricing);

        Map<String, BigDecimal> runningTotal = new HashMap<>();

        for (StorageSnapshot s : snapshots) {
            if (!isInMonth(s.date(), month)) {
                continue;
            }
            TableOwnership owner = ownershipIndex.get(s.tableId());
            if (owner == null) {
                continue; // orphaned snapshot - no owning team, skip defensively
            }
            BigDecimal cost = costForSnapshot(s, priceIndex);
            if (cost == null) {
                continue; // no applicable price for this date
            }
            runningTotal.merge(owner.team(), cost, BigDecimal::add);
        }

        Map<String, Double> result = new HashMap<>();
        for (Map.Entry<String, BigDecimal> e : runningTotal.entrySet()) {
            result.put(e.getKey(), e.getValue().setScale(2, RoundingMode.HALF_UP).doubleValue());
        }
        return result;
    }

    // ---------------------------------------------------------------------
    // Part 2: Top Spender per Database
    // ---------------------------------------------------------------------

    /**
     * For each database, the team with the highest storage cost that month, and their cost.
     * Ties broken alphabetically by team name.
     */
    public static Map<String, TeamCost> topSpenderPerDatabase(
            List<TableOwnership> ownership,
            List<StorageSnapshot> snapshots,
            List<PricingRule> pricing,
            String month
    ) {
        Map<String, TableOwnership> ownershipIndex = buildOwnershipIndex(ownership);
        TreeMap<LocalDate, Double> priceIndex = buildPriceIndex(pricing);

        // database -> (team -> running cost): the full MONTHLY_DATABASE_TEAM_COST grain
        // from the schema scheduler.txt, not just the eventual winner.
        Map<String, Map<String, BigDecimal>> costByDatabaseThenTeam = new HashMap<>();

        for (StorageSnapshot s : snapshots) {
            if (!isInMonth(s.date(), month)) {
                continue;
            }
            TableOwnership owner = ownershipIndex.get(s.tableId());
            if (owner == null) {
                continue;
            }
            BigDecimal cost = costForSnapshot(s, priceIndex);
            if (cost == null) {
                continue;
            }
            costByDatabaseThenTeam
                    .computeIfAbsent(owner.database(), k -> new HashMap<>())
                    .merge(owner.team(), cost, BigDecimal::add);
        }

        Map<String, TeamCost> result = new HashMap<>();
        for (Map.Entry<String, Map<String, BigDecimal>> dbEntry : costByDatabaseThenTeam.entrySet()) {
            String bestTeam = null;
            BigDecimal bestCost = null;

            for (Map.Entry<String, BigDecimal> teamEntry : dbEntry.getValue().entrySet()) {
                String team = teamEntry.getKey();
                BigDecimal cost = teamEntry.getValue();

                // Strictly-greater cost wins; equal cost falls through to the alphabetical
                // tie-break. Written this way the result doesn't depend on HashMap iteration
                // order, which Java does not guarantee.
                boolean isNewBest = bestTeam == null
                        || cost.compareTo(bestCost) > 0
                        || (cost.compareTo(bestCost) == 0 && team.compareTo(bestTeam) < 0);

                if (isNewBest) {
                    bestTeam = team;
                    bestCost = cost;
                }
            }

            result.put(dbEntry.getKey(),
                    new TeamCost(bestTeam, bestCost.setScale(2, RoundingMode.HALF_UP).doubleValue()));
        }
        return result;
    }

    // ---------------------------------------------------------------------
    // Part 3: Cost Anomaly Detection
    // ---------------------------------------------------------------------

    /**
     * Flags every (team, date) where that day's cost exceeds 3x the team's rolling average
     * over the 7 prior days.
     *
     * Interpretation note (the spec is genuinely ambiguous here, worth stating explicitly):
     * "7 days prior" is read as the 7 most recent days *with data* for that team, not 7 fixed
     * calendar days. "Skip teams with fewer than 7 prior days of data" only makes sense under a
     * data-driven window - a fixed calendar window would always have exactly 7 prior calendar
     * days regardless of how much real data exists, so that phrase would be meaningless under
     * that reading. So gaps in a team's data are not zero-filled; the window just reaches back
     * further in whatever data they have.
     */
    public static List<AnomalyRecord> detectAnomalies(
            List<TableOwnership> ownership,
            List<StorageSnapshot> snapshots,
            List<PricingRule> pricing
    ) {
        Map<String, TableOwnership> ownershipIndex = buildOwnershipIndex(ownership);
        TreeMap<LocalDate, Double> priceIndex = buildPriceIndex(pricing);

        // team -> sorted(date -> daily cost): the CORE.DAILY_TEAM_COST grain from the schema
        // scheduler.txt, clustered by team first since this method scans per-team history.
        Map<String, TreeMap<LocalDate, BigDecimal>> dailyCostByTeam = new HashMap<>();

        for (StorageSnapshot s : snapshots) {
            TableOwnership owner = ownershipIndex.get(s.tableId());
            if (owner == null) {
                continue;
            }
            BigDecimal cost = costForSnapshot(s, priceIndex);
            if (cost == null) {
                continue;
            }
            dailyCostByTeam
                    .computeIfAbsent(owner.team(), k -> new TreeMap<>())
                    .merge(s.date(), cost, BigDecimal::add);
        }

        List<AnomalyRecord> anomalies = new ArrayList<>();
        BigDecimal seven = BigDecimal.valueOf(7);
        BigDecimal three = BigDecimal.valueOf(3);

        for (Map.Entry<String, TreeMap<LocalDate, BigDecimal>> teamEntry : dailyCostByTeam.entrySet()) {
            String team = teamEntry.getKey();
            // TreeMap iteration is already date-ascending; materialize as a list so we can
            // index a sliding window of the 7 prior entries by position.
            List<Map.Entry<LocalDate, BigDecimal>> series = new ArrayList<>(teamEntry.getValue().entrySet());

            for (int i = 7; i < series.size(); i++) {
                BigDecimal sum = BigDecimal.ZERO;
                for (int j = i - 7; j < i; j++) {
                    sum = sum.add(series.get(j).getValue());
                }
                // scale 10 keeps the comparison precise; rounding only happens for display, below
                BigDecimal rollingAvg = sum.divide(seven, 10, RoundingMode.HALF_UP);
                BigDecimal threshold = rollingAvg.multiply(three);
                BigDecimal currentCost = series.get(i).getValue();

                if (currentCost.compareTo(threshold) > 0) {
                    anomalies.add(new AnomalyRecord(
                            team,
                            series.get(i).getKey(),
                            currentCost.setScale(2, RoundingMode.HALF_UP).doubleValue(),
                            rollingAvg.setScale(2, RoundingMode.HALF_UP).doubleValue()
                    ));
                }
            }
        }

        anomalies.sort(Comparator.comparing(AnomalyRecord::date).thenComparing(AnomalyRecord::team));
        return anomalies;
    }
}
