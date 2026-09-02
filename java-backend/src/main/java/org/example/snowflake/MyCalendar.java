package org.example.snowflake;

/*
Leetcode LeetCode 729: My Calendar
You need to implement a calendar that allows booking events, but rejects any booking that causes a
double booking (an overlap with an already booked event).
You need to implement the MyCalendar class with one method:
 book(int start, int end) — Represents booking an event from time start to time end
 (the interval is half-open: [start, end), meaning start is inclusive but end is exclusive).
 Return true if the event can be booked without overlap with existing events, false otherwise.



book(int start, int end) — Represents booking an event from time start to time end (the interval is half-open: [start, end), meaning start is inclusive but end is exclusive). Return true if the event can be booked without overlap with existing events, false otherwise.

A few important details:

Two events overlap if one starts before the other ends — specifically start1 < end2 && start2 < end1.
An event ending at time 10 and another starting at time 10 do not overlap — [10, 20) and [5, 10) are fine since end is exclusive.
Events that are successfully booked must be stored — future bookings must check against all previously accepted bookings.

Example:
MyCalendar cal = new MyCalendar();

cal.book(10, 20)  → true   (no existing events, book it)
cal.book(15, 25)  → false  (overlaps with [10,20) since 15 < 20)
cal.book(20, 30)  → true   (starts exactly at 20, no overlap with [10,20))
 */
import java.util.TreeMap;

public class MyCalendar {

    /*
    Data Structure: TreeMap
We use a TreeMap<Integer, Integer> where:

Key = start of a booked event
Value = end of a booked event

TreeMap keeps all entries sorted by key (start time) automatically, and gives us two critical operations in O(log n):

floorKey(start) — finds the closest existing event whose start is ≤ new start
ceilingKey(start) — finds the closest existing event whose start is ≥ new start

These two neighbors are the only events that could possibly overlap with the new booking — no need to check all events.

Why Only Two Neighbors?
Since TreeMap is sorted by start time, for a new event [start, end):
... [prev.start, prev.end) ... [start, end) ... [next.start, next.end) ...

Any event before prev ends even earlier → cannot reach start → no overlap possible
Any event after next starts even later → cannot be reached by end → no overlap possible

So only prev (floor) and next (ceiling) need to be checked.

     */
    // Key = start time, Value = end time
    // TreeMap keeps events sorted by start time automatically
    private TreeMap<Integer, Integer> calendar;

    public MyCalendar() {
        calendar = new TreeMap<>();
    }

    public boolean book(int start, int end) {

        // Find the event with the largest start <= new start
        Integer prevStart = calendar.floorKey(start);

        // Find the event with the smallest start >= new start
        Integer nextStart = calendar.ceilingKey(start);

        // Check overlap with previous event
        // prev overlaps if its end time goes past our start
        if (prevStart != null && calendar.get(prevStart) > start) {
            return false;
        }

        // Check overlap with next event
        // next overlaps if it starts before our end
        if (nextStart != null && end > nextStart) {
            return false;
        }

        // No overlap found → book it
        calendar.put(start, end);
        return true;
    }

    public static void main(String[] args) {
        MyCalendar cal = new MyCalendar();

        // Test 1: first booking always succeeds
        System.out.println("book(10, 20): " + cal.book(10, 20)); // true

        // Test 2: overlaps with [10,20) since 15 < 20
        System.out.println("book(15, 25): " + cal.book(15, 25)); // false

        // Test 3: starts exactly at 20, no overlap with [10,20)
        System.out.println("book(20, 30): " + cal.book(20, 30)); // true

        // Test 4: completely inside existing [10,20)
        System.out.println("book(12, 18): " + cal.book(12, 18)); // false

        // Test 5: completely before all existing events
        System.out.println("book(0, 5):   " + cal.book(0, 5));   // true

        // Test 6: spans across two existing events
        System.out.println("book(5, 25):  " + cal.book(5, 25));  // false

        // Test 7: fits cleanly between [0,5) and [10,20)
        System.out.println("book(6, 9):   " + cal.book(6, 9));   // true

        // Test 8: ends exactly when next starts → no overlap
        System.out.println("book(30, 40): " + cal.book(30, 40)); // true
    }
}
