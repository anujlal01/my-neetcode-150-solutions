package org.example.miscDSA;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UnionFindTest {

    @Test
    void test_areConnected_afterUnion() {
        UnionFind uf = new UnionFind(5);
        uf.union_sets(0, 1);
        uf.union_sets(1, 2);
        assertTrue(uf.areConnected(0, 2));
    }

    @Test
    void test_areConnected_notConnected() {
        UnionFind uf = new UnionFind(5);
        assertFalse(uf.areConnected(0, 4));
    }

    @Test
    void test_find_set_sameComponent() {
        UnionFind uf = new UnionFind(3);
        uf.union_sets(0, 1);
        assertEquals(uf.find_set(0), uf.find_set(1));
    }
}
