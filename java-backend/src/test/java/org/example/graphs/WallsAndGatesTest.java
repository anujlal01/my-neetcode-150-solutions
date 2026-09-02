package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WallsAndGatesTest {

    private static final int INF = Integer.MAX_VALUE;

    @Test
    void test_wallsAndGates_basicCase() {
        int[][] rooms = {{INF,-1,0,INF},{INF,INF,INF,-1},{INF,-1,INF,-1},{0,-1,INF,INF}};
        new WallsAndGates().wallsAndGates(rooms);
        assertEquals(3, rooms[0][0]);
        assertEquals(1, rooms[1][2]);
    }

    @Test
    void test_wallsAndGates_noGates() {
        int[][] rooms = {{INF,INF},{INF,INF}};
        new WallsAndGates().wallsAndGates(rooms);
        assertEquals(INF, rooms[0][0]);
    }

    @Test
    void test_wallsAndGates_gateOnly() {
        int[][] rooms = {{0}};
        new WallsAndGates().wallsAndGates(rooms);
        assertEquals(0, rooms[0][0]);
    }
}
