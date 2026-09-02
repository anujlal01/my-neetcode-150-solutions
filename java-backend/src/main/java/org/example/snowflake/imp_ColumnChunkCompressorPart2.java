package org.example.snowflake;

import java.util.*;

public class imp_ColumnChunkCompressorPart2 {


    /**
     * Part 2: scan_column
     *
     * Running example — SAME full dataset and SAME Part 1 output as before
     * (7 rows, chunk_size=4, 2 chunks, 3 columns):
     *
     *   rows = [
     *     {"status": "active",   "region": "us-east", "tier": "gold"},    // row 0
     *     {"status": "active",   "region": "us-east", "tier": "silver"},  // row 1
     *     {"status": "inactive", "region": "us-east", "tier": "gold"},    // row 2
     *     {"status": "inactive", "region": "us-west", "tier": "gold"},    // row 3
     *     // ---------------- chunk boundary ----------------
     *     {"status": "inactive", "region": "us-west", "tier": "silver"},  // row 4
     *     {"status": "active",   "region": "us-west", "tier": "gold"},    // row 5
     *     {"status": "active",   "region": "us-west", "tier": "gold"},    // row 6
     *   ]
     *   chunk_size = 4
     *
     *   Part 1's output (this IS the `chunks` input to scan_column below):
     *   result = {
     *     "status": [ [("active",2),("inactive",2)],        [("inactive",1),("active",2)] ],
     *     "region": [ [("us-east",3),("us-west",1)],         [("us-west",3)] ],
     *     "tier":   [ [("gold",1),("silver",1),("gold",2)],  [("silver",1),("gold",2)] ]
     *   }
     *
     *   scan_column only ever touches ONE column at a time. In this example we
     *   scan column="status", predicate_value="active". The "region" and "tier"
     *   entries are present in `chunks` (exactly as Part 1 produced them) but
     *   scan_column ignores them entirely — it looks up chunks.get("status") and
     *   never touches the other two columns' data at all.
     *
     *   Expected result: [0, 1, 5, 6]
     *   (checking raw "status" values: row0=active, row1=active, row5=active, row6=active)
     */
    /**
     * Same RLERun class as Part 1: a closed (value, count) run.
     */
    static class RLERun {
        final String value;
        final int count;

        RLERun(String value, int count) {
            this.value = value;
            this.count = count;
        }

        @Override
        public String toString() {
            return "(\"" + value + "\", " + count + ")";
        }
    }

    /**
     * @param chunks         FULL structure from Part 1: column -> list of
     *                       chunks -> list of RLE runs.
     * @param column         which column to filter on, e.g. "status"
     * @param predicateValue value we're matching, e.g. "active"
     * @param chunkSize      rows per chunk — needed to turn a chunk's local
     *                       row position into a GLOBAL row index.
     * @return global row indices where chunks[column] == predicateValue.
     */
    public static List<Integer> scanColumn(
            Map<String, List<List<RLERun>>> chunks,
            String column,
            String predicateValue,
            int chunkSize) {

        // The list of global row indices we return.
        // For our example (column="status", predicateValue="active"):
        //   matchingRowIndices ends up as [0, 1, 5, 6]
        List<Integer> matchingRowIndices = new ArrayList<>();

        // Just the chunks for the ONE column we're scanning.
        // For column="status": columnChunks = [
        //     [("active",2), ("inactive",2)],   <- columnChunks.get(0), chunk 0
        //     [("inactive",1), ("active",2)]    <- columnChunks.get(1), chunk 1
        // ]
        List<List<RLERun>> columnChunks = chunks.get(column);

        if (columnChunks == null) {
            // Column doesn't exist -> nothing to scan.
            return matchingRowIndices;
        }

        // ---- Loop 1: over chunks, in order ----
        for (int chunkIndex = 0; chunkIndex < columnChunks.size(); chunkIndex++) {

            // globalOffset = the global row number where THIS chunk begins.
            //   chunkIndex=0 -> globalOffset = 0*4 = 0  (chunk 0 starts at row 0)
            //   chunkIndex=1 -> globalOffset = 1*4 = 4  (chunk 1 starts at row 4)
            int globalOffset = chunkIndex * chunkSize;

            // runs = this chunk's run-list only.
            //   chunkIndex=0 -> runs = [("active",2), ("inactive",2)]
            //   chunkIndex=1 -> runs = [("inactive",1), ("active",2)]
            List<RLERun> runs = columnChunks.get(chunkIndex);

            // localCursor = position WITHIN this chunk, reset to 0 every chunk.
            // It tracks "how many rows of this chunk have we accounted for
            // so far" as we walk the run list left to right.
            int localCursor = 0;

            // ---- Loop 2: over this chunk's runs, in order ----
            for (RLERun run : runs) {

                if (run.value.equals(predicateValue)) {
                    // MATCH -> emit one global row index per row this run covers.
                    //
                    // Trace for chunk 0 (globalOffset=0): run=("active",2),
                    // localCursor=0 -> emit 0+0+0=0, 0+0+1=1 -> matchingRowIndices=[0,1]
                    //
                    // Trace for chunk 1 (globalOffset=4): run=("active",2),
                    // localCursor=1 (after skipping "inactive" below) ->
                    // emit 4+1+0=5, 4+1+1=6 -> matchingRowIndices=[0,1,5,6]
                    for (int i = 0; i < run.count; i++) {
                        matchingRowIndices.add(globalOffset + localCursor + i);
                    }
                }
                // NO MATCH -> we deliberately do nothing here. We do NOT loop
                // run.count times to "check" or "skip" rows one by one — the
                // cursor advance below is the ONLY cost, and it's O(1)
                // regardless of how large run.count is.
                //
                // Trace: chunk 0, run=("inactive",2) does not match "active"
                // -> skip (no emit), just fall through to the cursor advance.
                // Trace: chunk 1, run=("inactive",1) does not match "active"
                // -> skip, just fall through to the cursor advance.

                // Advance past this run's rows so the NEXT run in this chunk
                // starts from the correct local position — this line runs
                // whether the run matched or not.
                localCursor += run.count;
            }
        }

        return matchingRowIndices;
    }

    // ---- Manual test using the SAME full dataset as Part 1 ----
    public static void main(String[] args) {

        // Hand-built to match EXACTLY what Part 1's buildColumnChunks produces
        // for all 3 columns, from the 7-row, chunk_size=4 dataset.
        Map<String, List<List<RLERun>>> chunks = new LinkedHashMap<>();

        // "status": [ [("active",2),("inactive",2)], [("inactive",1),("active",2)] ]
        List<List<RLERun>> statusChunks = new ArrayList<>();
        statusChunks.add(List.of(new RLERun("active", 2), new RLERun("inactive", 2)));   // chunk 0
        statusChunks.add(List.of(new RLERun("inactive", 1), new RLERun("active", 2)));   // chunk 1
        chunks.put("status", statusChunks);

        // "region": [ [("us-east",3),("us-west",1)], [("us-west",3)] ]
        List<List<RLERun>> regionChunks = new ArrayList<>();
        regionChunks.add(List.of(new RLERun("us-east", 3), new RLERun("us-west", 1)));   // chunk 0
        regionChunks.add(List.of(new RLERun("us-west", 3)));                             // chunk 1
        chunks.put("region", regionChunks);

        // "tier": [ [("gold",1),("silver",1),("gold",2)], [("silver",1),("gold",2)] ]
        List<List<RLERun>> tierChunks = new ArrayList<>();
        tierChunks.add(List.of(new RLERun("gold", 1), new RLERun("silver", 1), new RLERun("gold", 2))); // chunk 0
        tierChunks.add(List.of(new RLERun("silver", 1), new RLERun("gold", 2)));                        // chunk 1
        chunks.put("tier", tierChunks);

        int chunkSize = 4;

        // Scan just the "status" column for "active" — "region" and "tier"
        // sit unused in `chunks` for this particular call, exactly as they
        // would in a real system where you scan one column of a wider table.
        List<Integer> result = scanColumn(chunks, "status", "active", chunkSize);

        // Expected: [0, 1, 5, 6]
        System.out.println("Rows where status == \"active\": " + result);
    }
}
