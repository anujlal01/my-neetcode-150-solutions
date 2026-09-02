package org.example.twopointers;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SumThreeTest {

    @Test
    void test_threeSum_basicCase() {
        SumThree solution = new SumThree();
        List<List<Integer>> result = solution.threeSum(new int[]{-1, 0, 1, 2, -1, -4});
        assertEquals(2, result.size());
    }

    @Test
    void test_threeSum_noTriplets() {
        SumThree solution = new SumThree();
        List<List<Integer>> result = solution.threeSum(new int[]{0, 1, 1});
        assertTrue(result.isEmpty());
    }

    @Test
    void test_threeSum_allZeros() {
        SumThree solution = new SumThree();
        List<List<Integer>> result = solution.threeSum(new int[]{0, 0, 0});
        assertEquals(1, result.size());
        assertEquals(List.of(0, 0, 0), result.get(0));
    }
}
