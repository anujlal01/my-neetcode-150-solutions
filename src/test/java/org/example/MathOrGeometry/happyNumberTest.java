package org.example.MathOrGeometry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class happyNumberTest {

    @Test
    void test_isHappyHashSet_happyNumber() {
        assertTrue(happyNumber.isHappyHashSet(19));
    }

    @Test
    void test_isHappyHashSet_notHappy() {
        assertFalse(happyNumber.isHappyHashSet(2));
    }

    @Test
    void test_isHappyFloyd_happyNumber() {
        assertTrue(happyNumber.isHappyFloyd(1));
    }
}
