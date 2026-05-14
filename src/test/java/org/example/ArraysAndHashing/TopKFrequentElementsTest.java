package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class TopKFrequentElementsTest {

    @Test
    void test_topKFrequent_typicalCase() {
        TopKFrequentElements solution = new TopKFrequentElements();
        int[] result = solution.topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2);
        Arrays.sort(result);
        assertArrayEquals(new int[]{1, 2}, result);
    }

    @Test
    void test_topKFrequent_singleElement() {
        TopKFrequentElements solution = new TopKFrequentElements();
        assertArrayEquals(new int[]{1}, solution.topKFrequent(new int[]{1}, 1));
    }

    @Test
    void test_topKFrequent_kEqualsAll() {
        TopKFrequentElements solution = new TopKFrequentElements();
        int[] result = solution.topKFrequent(new int[]{4, 1, 2}, 3);
        Arrays.sort(result);
        assertArrayEquals(new int[]{1, 2, 4}, result);
    }
}
