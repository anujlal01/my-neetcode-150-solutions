package org.example.LinkedList;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FindDuplicateNumberTest {

    @Test
    void test_findDuplicate_basicCase() {
        FindDuplicateNumber solution = new FindDuplicateNumber();
        assertEquals(2, solution.findDuplicate(new int[]{1, 3, 4, 2, 2}));
    }

    @Test
    void test_findDuplicate_duplicateAtStart() {
        FindDuplicateNumber solution = new FindDuplicateNumber();
        assertEquals(3, solution.findDuplicate(new int[]{3, 1, 3, 4, 2}));
    }

    @Test
    void test_findDuplicate_onlyTwoElements() {
        FindDuplicateNumber solution = new FindDuplicateNumber();
        assertEquals(1, solution.findDuplicate(new int[]{1, 1}));
    }
}
