package org.example.graphs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class PacificAtlanticWaterFlowTest {

    @Test
    void test_pacificAtlantic_basicCase() {
        int[][] heights = {{1,2,2,3,5},{3,2,3,4,4},{2,4,5,3,1},{6,7,1,4,5},{5,1,1,2,4}};
        List<List<Integer>> result = new PacificAtlanticWaterFlow().pacificAtlantic(heights);
        assertFalse(result.isEmpty());
    }

    @Test
    void test_pacificAtlantic_singleCell() {
        List<List<Integer>> result = new PacificAtlanticWaterFlow().pacificAtlantic(new int[][]{{1}});
        assertEquals(1, result.size());
    }

    @Test
    void test_pacificAtlantic_allSameHeight() {
        int[][] heights = {{1,1},{1,1}};
        List<List<Integer>> result = new PacificAtlanticWaterFlow().pacificAtlantic(heights);
        assertEquals(4, result.size());
    }
}
