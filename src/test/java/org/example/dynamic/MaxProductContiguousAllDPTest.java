package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class MaxProductContiguousAllDPTest {

    @Test
    void test_findAllLIS_notNull() {
        List<?> result = MaxProductContiguousAllDP.findAllLIS(new int[]{2,3,-2,4});
        assertNotNull(result);
    }

    @Test
    void test_findAllLIS_singleElement() {
        List<?> result = MaxProductContiguousAllDP.findAllLIS(new int[]{5});
        assertFalse(result.isEmpty());
    }

    @Test
    void test_findAllLIS_allPositive() {
        List<?> result = MaxProductContiguousAllDP.findAllLIS(new int[]{1,2,3});
        assertFalse(result.isEmpty());
    }
}
