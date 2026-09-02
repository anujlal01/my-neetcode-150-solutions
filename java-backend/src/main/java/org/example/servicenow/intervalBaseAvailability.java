package org.example.servicenow;
/*
You have N technicians (up to 500), each with a list of busy intervals
(up to 50 each). You need to find every time window inside [day_start, day_end]
where:

At least K technicians are free at the same time, and
That window lasts at least min_duration_mins.

N technicians
Each technician → busy intervals

We want intervals where:

number of FREE technicians >= K

Instead of tracking each technician minute by minute, convert every busy interval into two events:

busy [9:00, 10:00]

9:00  → +1 busy technician
10:00 → -1 busy technician

Algorithm — concise steps
1. Merge busy intervals for each technician
2. Sort by start time.
3. Merge overlapping intervals.
This ensures one technician is counted only once.

Create events
4. For every merged [start, end):
start → +1 busy
end → -1 busy

5. Sort all events by timestamp
Aggregate events occurring at the same timestamp.

6. Sweep the timeline
Maintain busyCount.
Between two consecutive event times, the number of busy/free technicians is constant.

Calculate:

7. freeCount = totalTechnicians - busyCount
Identify valid segments
If freeCount >= K, mark [previousTime, currentTime) as available.

8 Merge adjacent valid segments

Example:

[10,11], [11,14] → [10,14]
Filter by minimum duration
Keep only windows where:
end - start >= minDuration


Time       Busy       Free
--------------------------------
8          0          3    ✓
9          2          1
10         1          2    ✓
10:30      2          1
11         1          2    ✓
12         0          3    ✓
14         1          2    ✓
15         0          3    ✓
16         1          2    ✓
17         0          3    ✓
18         0          3    ✓

 */


import java.util.*;


import java.util.*;

/**
 * SIMPLE VERSION - optimized for readability, not raw performance.
 *
 * The core idea, in plain English:
 *   1. Figure out when each technician is FREE (instead of busy).
 *   2. Find every point in time where someone's status changes
 *      (someone becomes free, or someone becomes busy).
 *   3. Between any two consecutive "change points", nothing changes -
 *      so just count directly, for that slice, how many technicians
 *      are free the whole time.
 *   4. Glue together consecutive slices that meet the K-technician
 *      requirement, and keep the ones that are long enough.
 *
 * This avoids the "+1 / -1 event counter" trick from the earlier
 * version, and instead just directly checks each technician for
 * each slice. It's slower on paper, but much easier to reason about
 * and to explain out loud.
 */
public class intervalBaseAvailability {

    /**
     * A basic time interval, [start, end).
     * Using a plain class (not a record) with public fields so it's as
     * simple as possible to read and use.
     */
    public static class Interval {
        long start;
        long end;

        Interval(long start, long end) {
            this.start = start;
            this.end = end;
        }
    }

    public static List<Interval> findAvailableWindows(
            List<List<Interval>> schedules,
            long dayStart,
            long dayEnd,
            int minTechnicians,
            long minDurationMins) {

        // --------------------------------------------------------------
        // STEP 1: For every technician, convert their BUSY intervals
        // into FREE intervals. We do this once up front and keep the
        // result around, so we don't recompute it over and over later.
        // --------------------------------------------------------------
        List<List<Interval>> freeIntervalsPerTechnician = new ArrayList<>();
        for (List<Interval> busyIntervals : schedules) {
            List<Interval> freeIntervals = computeFreeIntervals(busyIntervals, dayStart, dayEnd);
            freeIntervalsPerTechnician.add(freeIntervals);
        }

        // --------------------------------------------------------------
        // STEP 2: Collect every "change point" in the timeline.
        // A change point is any time where a free interval starts or
        // ends, for any technician. These are the only moments where
        // the number of free technicians can possibly change.
        //
        // We use a TreeSet because it automatically keeps values sorted
        // and removes duplicates for us - no manual sorting needed.

/*
        freeIntervalsPerTechnician = [
        // Technician A: busy 9:00-10:00, 14:00-15:00
        [ Interval(480,540), Interval(600,840), Interval(900,1080) ],

        // Technician B: busy 10:30-12:00
        [ Interval(480,630), Interval(720,1080) ],

        // Technician C: busy 9:00-11:00, 16:00-17:00
        [ Interval(480,540), Interval(660,960), Interval(1020,1080) ]
]

        dayStart = 480   // 8:00
        dayEnd   = 1080  // 18:00

        What the code does:

        Start the set with the boundaries: {480, 1080}
        Loop through every technician's free intervals and throw both endpoints into the set:
        From A: adds 540, 600, 840, 900 (480 and 1080 already in the set)
        From B: adds 630, 720
        From C: adds 660, 960, 1020
        Since it's a TreeSet, duplicates collapse automatically (notice 480 and 1080 each got added three times total across A/B/C but only survive once) and everything comes out sorted for free.

        Output — changePoints:

        java
                [480, 540, 600, 630, 660, 720, 840, 900, 960, 1020, 1080]

        In clock time, that's:

        8:00, 9:00, 10:00, 10:30, 11:00, 12:00, 14:00, 15:00, 16:00, 17:00, 18:00

        That's exactly the list of "everything that changed for somebody" — e
        very point where at least one technician flipped from free→busy or busy→free.
        Step 3 then walks through this list in consecutive pairs ([480,540), [540,600), [600,630), …
        [1020,1080)) and, for each slice, checks how many technicians are free the whole time —
        which is the table I walked through earlier in this conversation.

        */
        // --------------------------------------------------------------
        TreeSet<Long> changePointsSet = new TreeSet<>();
        changePointsSet.add(dayStart);
        changePointsSet.add(dayEnd);
        for (List<Interval> freeIntervals : freeIntervalsPerTechnician) {
            for (Interval interval : freeIntervals) {
                changePointsSet.add(interval.start);
                changePointsSet.add(interval.end);
            }
        }

        List<Long> changePoints = new ArrayList<>(changePointsSet); // already sorted ascending
        //  [480, 540, 600, 630, 660, 720, 840, 900, 960, 1020, 1080]

        // --------------------------------------------------------------
        // STEP 3: Walk through the timeline one slice at a time.
        // Each slice is [changePoints[i], changePoints[i+1]).
        // For each slice, directly count how many technicians are free
        // for the WHOLE slice, and check that against minTechnicians.
        // --------------------------------------------------------------
        /*
 i	slice	freeCount	qualifies?	currentWindowStart before	what happens
0	[480,540) 8-9	3	yes	-1	starts run → currentWindowStart = 480
1	[540,600) 9-10	1	no	480	run just ended → save window [480,540), reset → currentWindowStart = -1
2	[600,630) 10-10:30	2	yes	-1	starts run → currentWindowStart = 600
3	[630,660) 10:30-11	1	no	600	run ended → save window [600,630), reset → currentWindowStart = -1
4	[660,720) 11-12	2	yes	-1	starts run → currentWindowStart = 660
5	[720,840) 12-14	3	yes	660	already in a run — do nothing, let it keep growing
6	[840,900) 14-15	2	yes	660	still in the same run — do nothing
7	[900,960) 15-16	3	yes	660	still in the same run — do nothing
8	[960,1020) 16-17	2	yes	660	still in the same run — do nothing
9	[1020,1080) 17-18	3	yes	660	still in the same run — do nothing

Loop ends (i.e., we ran out of pairs) while currentWindowStart is still 660 — the run never closed because it stayed qualifying all the way to dayEnd. That's exactly why Step 4 exists right after this loop: it has to check "did we finish the loop still inside an open window?" and close it out manually using dayEnd as the endpoint, since there's no "next non-qualifying slice" left to trigger the close.

What actually gets saved into qualifyingWindows during the loop:

[480, 540)  -> 60 min, kept (>= 30)
[600, 630)  -> 30 min, kept (>= 30, exactly the minimum)

Notice how row i=1 and row i=3 do the exact same job — they're the moment a run breaks, and addWindowIfLongEnough is where the duration filter actually applies. If a run had been, say, only 10 minutes long, it would still get "closed" here, just silently dropped because it fails the length check inside that helper.

The [660, ...) run is still open when the loop finishes, so it hasn't been added to qualifyingWindows yet — that's handled right after the loop.
         */
        List<Interval> qualifyingWindows = new ArrayList<>();

        // Tracks where the CURRENT run of qualifying slices started.
        // -1 means "we are not currently in a qualifying run".
        long currentWindowStart = -1;

        for (int i = 0; i < changePoints.size() - 1; i++) {
            long sliceStart = changePoints.get(i);
            long sliceEnd = changePoints.get(i + 1);

            int freeCount = countFreeTechnicians(freeIntervalsPerTechnician, sliceStart, sliceEnd);
            boolean sliceQualifies = freeCount >= minTechnicians;

            if (sliceQualifies) {
                // This slice has enough free technicians.
                if (currentWindowStart == -1) {
                    // We weren't in a qualifying run before - start one now.
                    currentWindowStart = sliceStart;
                }
                // Otherwise: we're already in a run, just let it keep going.
                // We don't need to do anything - the next non-qualifying
                // slice (or the end of the loop) will close it out.

            } else {
                // This slice does NOT have enough free technicians.
                if (currentWindowStart != -1) {
                    // We were in a qualifying run and it just ended here.
                    // Try to save it (only kept if it's long enough).
                    addWindowIfLongEnough(qualifyingWindows, currentWindowStart, sliceStart, minDurationMins);
                    currentWindowStart = -1; // no longer in a run
                }
            }
        }

        // --------------------------------------------------------------
        // STEP 4: If the timeline ended while we were still in the
        // middle of a qualifying run, close that run out here.
        // --------------------------------------------------------------
        if (currentWindowStart != -1) {
            addWindowIfLongEnough(qualifyingWindows, currentWindowStart, dayEnd, minDurationMins);
        }

        return qualifyingWindows;
    }

    /**
     * Counts how many technicians are free for the ENTIRE slice
     * [sliceStart, sliceEnd). Just loops over every technician and
     * asks "are you free the whole time?"
     */
    private static int countFreeTechnicians(
            List<List<Interval>> freeIntervalsPerTechnician, long sliceStart, long sliceEnd) {

        int count = 0;
        for (List<Interval> freeIntervals : freeIntervalsPerTechnician) {
            if (isFreeForEntireSlice(freeIntervals, sliceStart, sliceEnd)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Checks whether ONE technician (represented by their list of free
     * intervals) is free for the entire [sliceStart, sliceEnd) slice.
     * This is true if ANY single free interval of theirs fully covers
     * the slice (since the slice sits between two change points, it
     * can never be only partially covered).
     */
    private static boolean isFreeForEntireSlice(
            List<Interval> freeIntervals, long sliceStart, long sliceEnd) {

        for (Interval freeInterval : freeIntervals) {
            boolean coversWholeSlice = freeInterval.start <= sliceStart && freeInterval.end >= sliceEnd;
            if (coversWholeSlice) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds [start, end) to the results list, but only if it meets the
     * minimum duration requirement. Having this as its own method means
     * we only write the "is it long enough?" check once.
     */
    private static void addWindowIfLongEnough(
            List<Interval> result, long start, long end, long minDurationMins) {

        long duration = end - start;
        if (duration >= minDurationMins) {
            result.add(new Interval(start, end));
        }
    }

    /**
     * Converts ONE technician's busy intervals into their free intervals,
     * clipped to [dayStart, dayEnd].
     *
     * BusyIntervals = [ Interval(540, 660), Interval(600, 750), Interval(900, 960) ]
     * // busy 9:00-11:00, busy 10:00-12:30 (overlaps the first one!), busy 15:00-16:00
     * dayStart = 480   // 8:00
     * dayEnd   = 1080  // 18:00
     *
     *
     * Output:
     *      *
     *      * java
     *      * [ Interval(480, 540),   // 8:00 - 9:00
     *      *   Interval(750, 900),   // 12:30 - 15:00
     *      *   Interval(960, 1080) ] // 16:00 - 18:00
     *      *
     *
     *
     * Step by step:
     *
     * 1. Sort by start time — already sorted: [540,660], [600,750], [900,960]
     * Merge overlaps — this is where it gets interesting:
     * 2. Take [540,660] first → mergedBusy = [ [540,660] ]
     * Next, [600,750]: is 600 <= mergedBusy.last.end (660)? Yes → they overlap.
     * Extend the last block instead of adding a new one: last.end = max(660, 750) = 750.
     * Now mergedBusy = [ [540,750] ].
     * Next, [900,960]: is 900 <= mergedBusy.last.end (750)? No → no overlap, add as a new block.
     * mergedBusy = [ [540,750], [900,960] ].
     * So three busy intervals collapsed into two — [540,660] and [600,750] got fused into one
     * continuous [540,750] block, because the technician can't be "double busy" for
     * the overlapping 600-660 stretch.
     *
     * 3.  Walk the day, filling in the gaps:
     * cursor = 480
     * Block [540,750]: 540 > cursor(480) → free interval [480,540]. cursor → 750.
     * Block [900,960]: 900 > cursor(750) → free interval [750,900]. cursor → 960.
     * cursor(960) < dayEnd(1080) → free interval [960,1080].
     *
     *
     * Notice there's no free interval between 660 and 750 (11:00-12:30) even though that gap
     * exists between two of the original busy intervals — because the merge step correctly
     * recognized the technician was continuously busy from 9:00 straight through to 12:30, thanks
     * to the overlap. Without the merge step, the code would have incorrectly reported [660,600]-ish
     * nonsense or a phantom free gap that doesn't actually exist.
     */
    private static List<Interval> computeFreeIntervals(
            List<Interval> busyIntervals, long dayStart, long dayEnd) {

        // Step A: Sort busy intervals by start time, so we can scan
        // through them left to right.
        List<Interval> sortedBusy = new ArrayList<>(busyIntervals);
        sortedBusy.sort((a, b) -> Long.compare(a.start, b.start));

        // Step 2: Merge any busy intervals that overlap each other.
        // (A technician can't really be "double busy", so if two busy
        // intervals overlap, we treat them as one combined block.)
        List<Interval> mergedBusy = new ArrayList<>();
        for (Interval busy : sortedBusy) {

            // Clip this busy interval to the search window. If it falls
            // completely outside [dayStart, dayEnd], skip it entirely.
            long clippedStart = Math.max(busy.start, dayStart);
            long clippedEnd = Math.min(busy.end, dayEnd);
            if (clippedStart >= clippedEnd) {
                continue;
            }

            boolean overlapsLastMergedBlock =
                    !mergedBusy.isEmpty() && clippedStart <= mergedBusy.get(mergedBusy.size() - 1).end;

            if (overlapsLastMergedBlock) {
                // Extend the last merged block instead of adding a new one.
                Interval lastMerged = mergedBusy.get(mergedBusy.size() - 1);
                lastMerged.end = Math.max(lastMerged.end, clippedEnd);
            } else {
                // Starts a brand new merged block.
                mergedBusy.add(new Interval(clippedStart, clippedEnd));
            }
        }

        // Step 3: Walk across the day. Every gap between the end of one
        // busy block and the start of the next is free time.
        List<Interval> free = new ArrayList<>();
        long cursor = dayStart; // "we've accounted for everything up to here"

        for (Interval busy : mergedBusy) {
            if (busy.start > cursor) {
                // There's a gap before this busy block starts - that's free time.
                free.add(new Interval(cursor, busy.start));
            }
            cursor = Math.max(cursor, busy.end);
        }

        // Anything left over after the last busy block, up to dayEnd, is free.
        if (cursor < dayEnd) {
            free.add(new Interval(cursor, dayEnd));
        }

        return free;
    }

    // ========================================================================
    // DEMO - reproduces the example from the prompt.
    // Times are written as minutes since midnight (e.g. 9:00 -> 540).
    // ========================================================================
    public static void main(String[] args) {

        // Technician A: busy 9:00-10:00 and 14:00-15:00
        List<Interval> techA = List.of(
                new Interval(540, 600),
                new Interval(840, 900));

        // Technician B: busy 10:30-12:00
        List<Interval> techB = List.of(
                new Interval(630, 720));

        // Technician C: busy 9:00-11:00 and 16:00-17:00
        List<Interval> techC = List.of(
                new Interval(540, 660),
                new Interval(960, 1020));

        List<List<Interval>> allSchedules = List.of(techA, techB, techC);

        long dayStart = 480;  // 8:00
        long dayEnd = 1080;   // 18:00
        int minTechnicians = 2;
        long minDurationMins = 30;

        List<Interval> result = findAvailableWindows(
                allSchedules, dayStart, dayEnd, minTechnicians, minDurationMins);

        System.out.println("Qualifying windows:");
        for (Interval window : result) {
            long durationMins = window.end - window.start;
            System.out.printf(
                    "  [%02d:%02d, %02d:%02d)  (%d min)%n",
                    window.start / 60, window.start % 60,
                    window.end / 60, window.end % 60,
                    durationMins);
        }
    }
}