package org.example.snowflake;

import java.util.*;

public class imp_ColumnChunkCompressorPart3 {


    /**
     * Part 3: Dictionary-encoded columnar chunks.
     *
     * Same running example as Parts 1 & 2 (7 rows, chunk_size=4, 2 chunks,
     * columns: status/region/tier). The only difference from Part 1: before RLE,
     * each column's string values are replaced with small integer ids via a
     * per-column dictionary. RLE then runs on top of ids: (id, count) instead
     * of (value, count).
     *
     *   status ids: 0,0,1,1 | 1,0,0   (dictionary: active=0, inactive=1)
     *   region ids: 0,0,0,1 | 1,1,1   (dictionary: us-east=0, us-west=1)
     *   tier   ids: 0,1,0,0 | 1,0,0   (dictionary: gold=0, silver=1)
     *
     *   Expected chunks output:
     *     "status": [ [(0,2),(1,2)],       [(1,1),(0,2)] ]
     *     "region": [ [(0,3),(1,1)],        [(1,3)] ]
     *     "tier":   [ [(0,1),(1,1),(0,2)], [(1,1),(0,2)] ]
     */


    /**
     * A closed RLE run over an ID instead of a raw string value.
     */
    static class RLERunId {
        final int id;
        final int count;

        RLERunId(int id, int count) {
            this.id = id;
            this.count = count;
        }

        @Override
        public String toString() {
            return "(" + id + ", " + count + ")";
        }
    }

    /**
     * An in-progress run over an ID. Mutable, same role as Part 1's OpenRun.
     */
    static class OpenRunId {
        int id;
        int count;

        OpenRunId(int id) {
            this.id = id;
            this.count = 1;
        }
    }

    /**
     * Bundles everything scan_column needs: the dictionary-encoded chunks,
     * PLUS the dictionaries themselves (needed to translate a predicate
     * string into an id before scanning, and to translate ids back to
     * strings if a caller ever needs the actual value).
     */
    static class DictionaryEncodedResult {
        // column_name -> (value -> id).  Used to look up a predicate's id.
        // Example: valueToId.get("status") = {"active":0, "inactive":1}
        Map<String, Map<String, Integer>> valueToId = new LinkedHashMap<>();

        // column_name -> list of values, INDEXED BY id.  Used to translate
        // an id back to its original string (reverse lookup).
        // Example: idToValue.get("status") = ["active", "inactive"]
        //          (id 0 -> "active", id 1 -> "inactive")
        Map<String, List<String>> idToValue = new LinkedHashMap<>();

        // column_name -> list of chunks -> list of (id, count) runs.
        // Same shape as Part 1's `result`, but RLERunId instead of RLERun.
        Map<String, List<List<RLERunId>>> chunks = new LinkedHashMap<>();
    }

    /**
     * Looks up the id for `value` in `column`'s dictionary, creating a new
     * id (the next available integer, i.e. current dictionary size) the
     * FIRST time this value is seen for this column. Subsequent calls with
     * the same (column, value) return the same id.
     * <p>
     * Example: first time "active" is seen for "status" -> assigns id 0.
     * first time "inactive" is seen for "status" -> assigns id 1.
     * seeing "active" again later -> just returns 0, no new id made.
     */
    private static int getOrCreateId(DictionaryEncodedResult encoded, String column, String value) {
        Map<String, Integer> columnDictionary = encoded.valueToId.get(column);
        Integer existingId = columnDictionary.get(value);

        if (existingId != null) {
            return existingId;
        }

        // New value for this column -> assign the next id (dictionary's
        // current size, since ids are assigned 0,1,2,... in first-seen order).
        int newId = encoded.idToValue.get(column).size();
        columnDictionary.put(value, newId);
        encoded.idToValue.get(column).add(value);
        return newId;
    }

    /**
     * Dictionary-encoded version of Part 1's buildColumnChunks.
     * Same chunk-boundary and open-run logic as Part 1 — the ONLY change is
     * that we translate each row's string value into an id (via
     * getOrCreateId) before doing anything else with it.
     */
    public static DictionaryEncodedResult buildColumnChunksDictionary(
            List<Map<String, String>> rows,
            int chunkSize) {

        DictionaryEncodedResult encoded = new DictionaryEncodedResult();

        if (rows.isEmpty()) {
            return encoded;
        }

        Set<String> columnNames = rows.get(0).keySet();
        // columnNames example: {"status", "region", "tier"}

        for (String column : columnNames) {
            encoded.valueToId.put(column, new LinkedHashMap<>());
            encoded.idToValue.put(column, new ArrayList<>());
            encoded.chunks.put(column, new ArrayList<>());
        }

        int totalRows = rows.size();

        // ---- Loop 1: over chunks (identical to Part 1) ----
        for (int chunkStart = 0; chunkStart < totalRows; chunkStart += chunkSize) {

            int chunkEnd = Math.min(chunkStart + chunkSize, totalRows);

            // openRuns now holds OpenRunId (int id + count) instead of
            // OpenRun (String value + count). Reset fresh every chunk,
            // exactly like Part 1 — ids never carry across chunk boundaries.
            Map<String, OpenRunId> openRuns = new LinkedHashMap<>();

            Map<String, List<RLERunId>> chunkRuns = new LinkedHashMap<>();
            for (String column : columnNames) {
                chunkRuns.put(column, new ArrayList<>());
            }

            // ---- Loop 2: over rows in this chunk (identical to Part 1) ----
            for (int rowIndex = chunkStart; rowIndex < chunkEnd; rowIndex++) {

                Map<String, String> row = rows.get(rowIndex);

                // ---- Loop 3: over columns (identical structure to Part 1,
                //      but comparing/storing ids instead of raw strings) ----
                for (String column : columnNames) {

                    String value = row.get(column);
                    // THE ONLY NEW STEP vs. Part 1: translate value -> id.
                    // Example: row 1's tier="silver" -> id 1 (already
                    // assigned when "silver" was first seen).
                    int id = getOrCreateId(encoded, column, value);

                    OpenRunId open = openRuns.get(column);

                    if (open == null) {
                        openRuns.put(column, new OpenRunId(id));

                    } else if (open.id == id) {
                        // Same id -> bump count in place (int compare now,
                        // instead of String.equals).
                        open.count++;

                    } else {
                        chunkRuns.get(column).add(new RLERunId(open.id, open.count));
                        openRuns.put(column, new OpenRunId(id));
                    }
                }
            }

            // ---- Flush open runs (identical to Part 1) ----
            for (String column : columnNames) {
                OpenRunId open = openRuns.get(column);
                chunkRuns.get(column).add(new RLERunId(open.id, open.count));
                encoded.chunks.get(column).add(chunkRuns.get(column));
            }
        }

        return encoded;
    }

    /**
     * Dictionary-encoded version of Part 2's scanColumn.
     * Same skip/emit walk as Part 2 — the ONLY changes are:
     * 1. Resolve predicateValue -> predicateId ONCE, up front.
     * 2. Compare run.id == predicateId (int compare) instead of
     * run.value.equals(predicateValue) (String compare) for every run.
     */
    public static List<Integer> scanColumnDictionary(
            DictionaryEncodedResult encoded,
            String column,
            String predicateValue,
            int chunkSize) {

        List<Integer> matchingRowIndices = new ArrayList<>();

        Map<String, Integer> columnDictionary = encoded.valueToId.get(column);
        if (columnDictionary == null) {
            return matchingRowIndices;   // column doesn't exist
        }

        // Resolve the predicate's id ONCE, before touching any chunk.
        // Example: column="status", predicateValue="active"
        //   -> predicateId = columnDictionary.get("active") = 0
        Integer predicateId = columnDictionary.get(predicateValue);
        if (predicateId == null) {
            // The value has NEVER appeared in this column at all ->
            // guaranteed zero matches, no need to scan a single chunk.
            return matchingRowIndices;
        }

        List<List<RLERunId>> columnChunks = encoded.chunks.get(column);

        for (int chunkIndex = 0; chunkIndex < columnChunks.size(); chunkIndex++) {

            int globalOffset = chunkIndex * chunkSize;
            List<RLERunId> runs = columnChunks.get(chunkIndex);
            int localCursor = 0;

            for (RLERunId run : runs) {

                if (run.id == predicateId) {
                    // MATCH -> emit global row indices, same as Part 2.
                    for (int i = 0; i < run.count; i++) {
                        matchingRowIndices.add(globalOffset + localCursor + i);
                    }
                }
                // NO MATCH -> skip entirely, same O(1) cost as Part 2,
                // just an int comparison instead of a String comparison.

                localCursor += run.count;
            }
        }

        return matchingRowIndices;
    }

    // ---- Manual test using the SAME dataset as Parts 1 & 2 ----
    public static void main(String[] args) {

        List<Map<String, String>> rows = new ArrayList<>();
        rows.add(Map.of("status", "active", "region", "us-east", "tier", "gold"));    // row 0
        rows.add(Map.of("status", "active", "region", "us-east", "tier", "silver"));  // row 1
        rows.add(Map.of("status", "inactive", "region", "us-east", "tier", "gold"));    // row 2
        rows.add(Map.of("status", "inactive", "region", "us-west", "tier", "gold"));    // row 3
        rows.add(Map.of("status", "inactive", "region", "us-west", "tier", "silver"));  // row 4
        rows.add(Map.of("status", "active", "region", "us-west", "tier", "gold"));    // row 5
        rows.add(Map.of("status", "active", "region", "us-west", "tier", "gold"));    // row 6

        int chunkSize = 4;

        DictionaryEncodedResult encoded = buildColumnChunksDictionary(rows, chunkSize);

        System.out.println("Dictionaries:");
        for (String column : encoded.valueToId.keySet()) {
            System.out.println("  " + column + ": " + encoded.valueToId.get(column));
        }

        System.out.println("Chunks (id-based RLE):");
        for (String column : encoded.chunks.keySet()) {
            System.out.println("  " + column + ": " + encoded.chunks.get(column));
        }

        // Expected: [0, 1, 5, 6]  (same as Part 2's plain-string scan)
        List<Integer> result = scanColumnDictionary(encoded, "status", "active", chunkSize);
        System.out.println("Rows where status == \"active\": " + result);
    }
}

