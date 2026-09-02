package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class containsDuplicateTest {

    @Test
    void test_containsDuplicate_hasDuplicate() {
        containsDuplicate solution = new containsDuplicate();
        assertTrue(solution.containsDuplicate(new int[]{1, 2, 3, 1}));
    }

    @Test
    void test_containsDuplicate_noDuplicate() {
        containsDuplicate solution = new containsDuplicate();
        assertFalse(solution.containsDuplicate(new int[]{1, 2, 3, 4}));
    }

    @Test
    void test_containsDuplicate_singleElement() {
        containsDuplicate solution = new containsDuplicate();
        assertFalse(solution.containsDuplicate(new int[]{42}));
    }
}
