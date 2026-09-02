package org.example.ArraysAndHashing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class productOfArrayExceptSelfTest {

    @Test
    void test_productExceptSelf_basicCase() {
        productOfArrayExceptSelf solution = new productOfArrayExceptSelf();
        assertArrayEquals(new int[]{24, 12, 8, 6},
                solution.productExceptSelf(new int[]{1, 2, 3, 4}));
    }

    @Test
    void test_productExceptSelf_containsZero() {
        productOfArrayExceptSelf solution = new productOfArrayExceptSelf();
        assertArrayEquals(new int[]{0, 0, 9, 0, 0},
                solution.productExceptSelf(new int[]{-1, 1, 0, -3, 3}));
    }

    @Test
    void test_productExceptSelf_twoElements() {
        productOfArrayExceptSelf solution = new productOfArrayExceptSelf();
        assertArrayEquals(new int[]{3, 2},
                solution.productExceptSelf(new int[]{2, 3}));
    }
}
