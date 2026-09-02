package org.example.snowflake;


import java.util.*;

/**
 * Part 1: Columnar Chunk Compressor
 * <p>
 * Converts row-oriented data into column-oriented, RLE-encoded chunks.
 */
public class imp_ColumnChunkCompressorPart1 {


    /**
     * Part 1: Columnar Chunk Compressor
     *
     * Running example used in every comment below (3 columns, 2 chunks, and the
     * last chunk is partial — only 3 rows instead of a full 4):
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
     *   -> chunk 0 = rows [0,4)  (4 rows, full)
     *   -> chunk 1 = rows [4,7)  (3 rows, PARTIAL — fewer than chunk_size, that's allowed)
     *
     *   Values in order, per column:
     *     status: active, active, inactive, inactive | inactive, active, active
     *     region: us-east, us-east, us-east, us-west  | us-west, us-west, us-west
     *     tier:   gold, silver, gold, gold             | silver, gold, gold
     *   (the "|" marks the chunk boundary)
     *
     *   Expected output:
     *     "status": [ [("active",2),("inactive",2)],       [("inactive",1),("active",2)] ]
     *     "region": [ [("us-east",3),("us-west",1)],        [("us-west",3)] ]
     *     "tier":   [ [("gold",1),("silver",1),("gold",2)], [("silver",1),("gold",2)] ]
     *
     *   KEY POINT — chunk boundaries always break a run, even if the SAME value
     *   sits on both sides of the boundary:
     *     - status: row 3 is "inactive" (end of chunk 0), row 4 is ALSO "inactive"
     *       (start of chunk 1). They are adjacent and equal, yet they become TWO
     *       separate tuples — ("inactive",2) in chunk 0's list and ("inactive",1)
     *       in chunk 1's list — never merged into one ("inactive",3).
     *     - region: same story with "us-west" (row 3 vs row 4).
     *   This is because each chunk's RLE is computed independently; a chunk has
     *   no knowledge of what value the previous or next chunk ended/started with.
     */


    /**
     * A finished (closed) RLE run: (value, count). Immutable once closed.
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
     * A run STILL BEING BUILT. Mutable: as matching rows keep arriving,
     * we bump `count` in place instead of writing to a map every time.
     * Reset fresh (never carried over) at the start of every new chunk.
     */
    static class OpenRun {
        String value;
        int count;

        OpenRun(String value) {
            this.value = value;
            this.count = 1;   // we just saw the first row of this run
        }
    }

    public static Map<String, List<List<RLERun>>> buildColumnChunks(
            List<Map<String, String>> rows,
            // INPUT shape — rows is a List<Map<String,String>>, one Map per row,
            // each Map holding ALL columns for that row.
            // For our running example (7 rows):
            //   rows.get(0) = {"status":"active",  "region":"us-east","tier":"gold"}
            //   rows.get(1) = {"status":"active",  "region":"us-east","tier":"silver"}
            //   rows.get(2) = {"status":"inactive","region":"us-east","tier":"gold"}
            //   rows.get(3) = {"status":"inactive","region":"us-west","tier":"gold"}
            //   rows.get(4) = {"status":"inactive","region":"us-west","tier":"silver"}
            //   rows.get(5) = {"status":"active",  "region":"us-west","tier":"gold"}
            //   rows.get(6) = {"status":"active",  "region":"us-west","tier":"gold"}
            int chunkSize) {

        // OUTPUT shape — result is Map<String, List<List<RLERun>>>:
        //   column_name -> list of chunks -> list of closed RLE runs.
        // For our example (chunkSize=4, 7 rows -> 2 chunks):
        //   result = {
        //     "status": [ [("active",2),("inactive",2)],        [("inactive",1),("active",2)] ],
        //     "region": [ [("us-east",3),("us-west",1)],         [("us-west",3)] ],
        //     "tier":   [ [("gold",1),("silver",1),("gold",2)],  [("silver",1),("gold",2)] ]
        //   }
        // i.e. result.get("status")        -> List of 2 chunks
        //      result.get("status").get(0) -> chunk 0's runs: [("active",2),("inactive",2)]
        //      result.get("status").get(1) -> chunk 1's runs: [("inactive",1),("active",2)]
        Map<String, List<List<RLERun>>> result = new LinkedHashMap<>();

        if (rows.isEmpty()) {
            return result;
        }

        // columnNames example: {"status", "region", "tier"}
        Set<String> columnNames = rows.get(0).keySet();

        for (String column : columnNames) {
            result.put(column, new ArrayList<>());
        }

        int totalRows = rows.size();

        // ---- Loop 1: over chunks ----
        // For our example: chunkSize=4, totalRows=7
        //   chunkStart=0 -> chunkEnd=min(4,7)=4  -> chunk 0 = rows [0,4)
        //   chunkStart=4 -> chunkEnd=min(8,7)=7  -> chunk 1 = rows [4,7)  <- PARTIAL, only 3 rows
        for (int chunkStart = 0; chunkStart < totalRows; chunkStart += chunkSize) {

            int chunkEnd = Math.min(chunkStart + chunkSize, totalRows);

            // openRuns: column_name -> the ONE run currently being built for
            // that column, within THIS chunk. Freshly empty at the start of
            // every chunk — this is WHY runs never merge across chunk
            // boundaries: chunk 1 starts with openRuns completely empty,
            // it has no memory of chunk 0's last value at all.
            //
            // ---- Walking through CHUNK 0 (rows 0-3) ----
            //   after row 0: status=("active",1)   region=("us-east",1)  tier=("gold",1)
            //   after row 1: status=("active",2)   region=("us-east",2)  tier=("silver",1)
            //   after row 2: status=("inactive",1) region=("us-east",3)  tier=("gold",1)
            //   after row 3: status=("inactive",2) region=("us-west",1)  tier=("gold",2)
            // ---- Walking through CHUNK 1 (rows 4-6), openRuns RESET to empty first ----
            //   after row 4: status=("inactive",1) region=("us-west",1)  tier=("silver",1)
            //     (status is "inactive" again, but this is a BRAND NEW OpenRun,
            //      count starts at 1 — NOT continuing chunk 0's count of 2)
            //   after row 5: status=("active",1)   region=("us-west",2)  tier=("gold",1)
            //   after row 6: status=("active",2)   region=("us-west",3)  tier=("gold",2)
            Map<String, OpenRun> openRuns = new LinkedHashMap<>();

            // chunkRuns: column_name -> list of CLOSED runs so far in THIS chunk.
            // Also freshly empty at the start of every chunk.
            //
            // For CHUNK 0, right before the end-of-chunk flush (i.e. after row 3):
            //   status: [("active",2)]              <- "inactive" run not yet flushed
            //   region: [("us-east",3)]              <- "us-west" run not yet flushed
            //   tier:   [("gold",1),("silver",1)]    <- 2nd "gold" run not yet flushed
            // For CHUNK 1, right before its end-of-chunk flush (i.e. after row 6):
            //   status: [("inactive",1)]             <- 2nd "active" run not yet flushed
            //   region: []                            <- the only run ("us-west",3) not yet flushed
            //   tier:   [("silver",1)]                <- 2nd "gold" run not yet flushed
            Map<String, List<RLERun>> chunkRuns = new LinkedHashMap<>();
            for (String column : columnNames) {
                chunkRuns.put(column, new ArrayList<>());
            }

            // ---- Loop 2: over rows within this chunk ----
            for (int rowIndex = chunkStart; rowIndex < chunkEnd; rowIndex++) {

                Map<String, String> row = rows.get(rowIndex);
                // row example (rowIndex=4): {"status":"inactive","region":"us-west","tier":"silver"}

                // ---- Loop 3: over columns, updating each column's open run ----
                // Each column is handled completely independently — e.g. at
                // row 4, "tier" changes value (gold->silver) while "status"
                // ALSO happens to match the previous chunk's last value, but
                // since openRuns was reset for this new chunk, status treats
                // row 4 as a brand-new run, not a continuation.
                for (String column : columnNames) {

                    String value = row.get(column);
                    OpenRun open = openRuns.get(column);

                    if (open == null) {
                        // First row of THIS chunk for this column -> start a run.
                        // (Happens at row 0 for chunk 0, and at row 4 for chunk 1
                        //  — even if row 4's value equals row 3's value, `open`
                        //  is null here because we're in a new chunk.)
                        openRuns.put(column, new OpenRun(value));

                    } else if (open.value.equals(value)) {
                        // Same value as the run in progress -> bump count IN PLACE.
                        open.count++;

                    } else {
                        // Value changed -> close old run, open a fresh one.
                        chunkRuns.get(column).add(new RLERun(open.value, open.count));
                        openRuns.put(column, new OpenRun(value));
                    }
                }
            }

            // ---- Flush: close out whatever run is still open per column ----
            // Runs this once per chunk. For chunk 0, this closes ("inactive",2)
            // for status, ("us-west",1) for region, ("gold",2) for tier.
            // For chunk 1, this closes ("active",2) for status, ("us-west",3)
            // for region, ("gold",2) for tier.
            for (String column : columnNames) {
                OpenRun open = openRuns.get(column);
                chunkRuns.get(column).add(new RLERun(open.value, open.count));

                // Append this chunk's finished run-list onto that column's
                // overall list of chunks in `result`.
                result.get(column).add(chunkRuns.get(column));
            }
        }

        return result;
    }

    // ---- Manual test using the 2-chunk, 3-column example ----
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

        Map<String, List<List<RLERun>>> chunks = buildColumnChunks(rows, chunkSize);

        // Expected:
        //   status: [ [("active",2),("inactive",2)],       [("inactive",1),("active",2)] ]
        //   region: [ [("us-east",3),("us-west",1)],        [("us-west",3)] ]
        //   tier:   [ [("gold",1),("silver",1),("gold",2)], [("silver",1),("gold",2)] ]
        for (String column : chunks.keySet()) {
            System.out.println("Column: " + column);
            List<List<RLERun>> columnChunks = chunks.get(column);
            for (int i = 0; i < columnChunks.size(); i++) {
                System.out.println("  Chunk " + i + ": " + columnChunks.get(i));
            }
        }
    }
}
