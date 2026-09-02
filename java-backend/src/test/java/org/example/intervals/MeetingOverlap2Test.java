package org.example.intervals;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeetingOverlap2Test {

    @Test
    void test_minMeetingRooms_twoRoomsNeeded() {
        assertEquals(2, MeetingOverlap2.minMeetingRooms(new int[][]{{0,30},{5,10},{15,20}}));
    }

    @Test
    void test_minMeetingRooms_singleMeeting() {
        assertEquals(1, MeetingOverlap2.minMeetingRooms(new int[][]{{5,10}}));
    }

    @Test
    void test_minMeetingRooms_backToBack() {
        assertEquals(1, MeetingOverlap2.minMeetingRooms(new int[][]{{0,5},{5,10},{10,15}}));
    }
}
