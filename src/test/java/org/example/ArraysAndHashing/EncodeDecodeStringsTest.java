package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EncodeDecodeStringsTest {

    @Test
    void test_encodeDecode_stringsWithSpecialChars() {
        List<String> input = Arrays.asList("2#", "a#b", "123");
        assertEquals(input, EncodeDecodeStrings.decode(EncodeDecodeStrings.encode(input)));
    }

    @Test
    void test_encodeDecode_emptyString() {
        List<String> input = Arrays.asList("");
        assertEquals(input, EncodeDecodeStrings.decode(EncodeDecodeStrings.encode(input)));
    }

    @Test
    void test_encodeDecode_singleWordList() {
        List<String> input = Arrays.asList("hello");
        assertEquals(input, EncodeDecodeStrings.decode(EncodeDecodeStrings.encode(input)));
    }
}
