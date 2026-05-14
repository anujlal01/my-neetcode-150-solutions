package org.example.dynamic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class MaxProductContiguousAllDFSTest {

    @Test
    void test_findMaxProductContiguousDFS_notNull() {
        List<?> result = MaxProductContiguousAllDFS.findMaxProductContiguousDFS(new int[]{2,3,-2,4});
        assertNotNull(result);
    }

    @Test
    void test_findMaxProductContiguousDFS_singleElement() {
        List<?> result = MaxProductContiguousAllDFS.findMaxProductContiguousDFS(new int[]{5});
        assertFalse(result.isEmpty());
    }

    @Test
    void test_findMaxProductContiguousDFS_allPositive() {
        List<?> result = MaxProductContiguousAllDFS.findMaxProductContiguousDFS(new int[]{1,2,3});
        assertFalse(result.isEmpty());
    }
}
