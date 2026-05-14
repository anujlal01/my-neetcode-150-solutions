package org.example.greedy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class jumpGameTest {

    @Test
    void test_canJump_reachable() {
        assertTrue(jumpGame.canJump(new int[]{2,3,1,1,4}));
    }

    @Test
    void test_canJump_trapped() {
        assertFalse(jumpGame.canJump(new int[]{3,2,1,0,4}));
    }

    @Test
    void test_canJump_singleElement() {
        assertTrue(jumpGame.canJump(new int[]{0}));
    }
}
