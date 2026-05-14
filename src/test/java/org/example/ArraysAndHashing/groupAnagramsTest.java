package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class groupAnagramsTest {

    @Test
    void test_getGroupAnagrams_multipleGroups() {
        List<List<String>> result = groupAnagrams.getGroupAnagrams(
                new String[]{"eat", "tea", "tan", "ate", "nat", "bat"});
        assertEquals(3, result.size());
    }

    @Test
    void test_getGroupAnagrams_singleEmpty() {
        List<List<String>> result = groupAnagrams.getGroupAnagrams(new String[]{""});
        assertEquals(1, result.size());
        assertEquals(List.of(""), result.get(0));
    }

    @Test
    void test_getGroupAnagrams_allUnique() {
        List<List<String>> result = groupAnagrams.getGroupAnagrams(
                new String[]{"abc", "def", "ghi"});
        assertEquals(3, result.size());
    }
}
