package org.example.dynamic;

import java.util.ArrayList;
import java.util.List;

public class MatrixAllPaths {

    public static List<List<int[]>> allPaths(int m, int n,
                                             int startRow, int startCol,
                                             int endRow, int endCol) {
        List<List<int[]>> result = new ArrayList<>();
        List<int[]> currentPath = new ArrayList<>();

        // Add starting point to current path
        currentPath.add(new int[]{startRow, startCol});

        dfs(startRow, startCol, endRow, endCol, currentPath, result);

        return result;
    }

    private static void dfs(int row, int col,
                            int endRow, int endCol,
                            List<int[]> currentPath,
                            List<List<int[]>> result) {
        // Base case: reached destination
        if (row == endRow && col == endCol) {
            result.add(new ArrayList<>(currentPath));  // snapshot of current path
            return;
        }

        // Move down if within bounds
        if (row + 1 <= endRow) {
            currentPath.add(new int[]{row + 1, col});
            dfs(row + 1, col, endRow, endCol, currentPath, result);
            currentPath.remove(currentPath.size() - 1);  // backtrack
        }

        // Move right if within bounds
        if (col + 1 <= endCol) {
            currentPath.add(new int[]{row, col + 1});
            dfs(row, col + 1, endRow, endCol, currentPath, result);
            currentPath.remove(currentPath.size() - 1);  // backtrack
        }
    }

    // Helper to print paths nicely
    private static void printPaths(List<List<int[]>> paths) {
        System.out.println("Total paths: " + paths.size());
        for (int i = 0; i < paths.size(); i++) {
            System.out.print("Path " + (i + 1) + ": ");
            List<int[]> path = paths.get(i);
            for (int j = 0; j < path.size(); j++) {
                int[] cell = path.get(j);
                System.out.print("[" + cell[0] + "," + cell[1] + "]");
                if (j < path.size() - 1) System.out.print(" -> ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        // 3x3 grid, full grid
        printPaths(allPaths(3, 3, 0, 0, 2, 2));

        System.out.println();

        // 3x2 grid, full grid — expected 3 paths
        printPaths(allPaths(3, 2, 0, 0, 2, 1));
    }
}
