package org.example.greedy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JumpGame2Test {

    @Test
    void test_jump_twoJumps() {
        assertEquals(2, JumpGame2.jump(new int[]{2,3,1,1,4}));
    }

    @Test
    void test_jump_alreadyAtEnd() {
        assertEquals(0, JumpGame2.jump(new int[]{0}));
    }

    @Test
    void test_jump_multiStep() {
        assertEquals(2, JumpGame2.jump(new int[]{2,3,0,1,4}));
    }
}
