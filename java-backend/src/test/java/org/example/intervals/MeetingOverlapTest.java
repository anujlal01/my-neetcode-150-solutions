package org.example.intervals;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeetingOverlapTest {

    @Test
    void test_canAttendMeetings_overlapping() {
        assertFalse(MeetingOverlap.canAttendMeetings(new int[][]{{0,30},{5,10},{15,20}}));
    }

    @Test
    void test_canAttendMeetings_nonOverlapping() {
        assertTrue(MeetingOverlap.canAttendMeetings(new int[][]{{0,5},{10,15},{20,25}}));
    }

    @Test
    void test_canAttendMeetings_singleMeeting() {
        assertTrue(MeetingOverlap.canAttendMeetings(new int[][]{{5,10}}));
    }
}
