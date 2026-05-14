package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HouseRobber2Test {

    @Test
    void test_rob_basicCase() {
        assertEquals(3, HouseRobber2.rob(new int[]{2,3,2}));
    }

    @Test
    void test_rob_singleHouse() {
        assertEquals(1, HouseRobber2.rob(new int[]{1}));
    }

    @Test
    void test_rob_twoHouses() {
        assertEquals(2, HouseRobber2.rob(new int[]{1,2}));
    }
}
