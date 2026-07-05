package org.example.snowflake;

import java.util.*;

public class DataSkewDetector {

    public static double skewScore(List<Integer> partitionCounts) {
        if (partitionCounts.size() <= 1) return 0.0;

        // Calculate mean
        long sum = 0;
        int max = Integer.MIN_VALUE;
        for (int count : partitionCounts) {
            sum += count;
            if (count > max) max = count;
        }

        double mean = (double) sum / partitionCounts.size();
        if (mean == 0.0) return 0.0;

        return (max - mean) / mean;
    }

    public static List<Integer> detectHotPartitions(List<Integer> partitionCounts, double threshold) {
        List<Integer> result = new ArrayList<>();
        if (partitionCounts.isEmpty()) return result;

        // Calculate mean
        long sum = 0;
        for (int count : partitionCounts) {
            sum += count;
        }
        double mean = (double) sum / partitionCounts.size();
        double cutoff = mean * (1 + threshold);

        for (int i = 0; i < partitionCounts.size(); i++) {
            if (partitionCounts.get(i) > cutoff) {
                result.add(i);
            }
        }

        return result;
    }

    public static List<int[]> rebalancePlan(List<Integer> partitionCounts, int targetPartitions) {
        List<int[]> result = new ArrayList<>();

        // Calculate total
        long total = 0;
        for (int count : partitionCounts) {
            total += count;
        }
        if (total == 0) return result;

        double cap = (long) Math.ceil((double) total / targetPartitions) * 1.5;

        for (int idx = 0; idx < partitionCounts.size(); idx++) {
            int count = partitionCounts.get(idx);
            if (count <= cap) continue;

            // Minimum pieces needed to bring under cap
            int pieces = (int) Math.ceil(count / cap);

            // Emit (pieces - 1) chained tuples
            int remaining = count;
            for (int split = 0; split < pieces - 1; split++) {
                int piecesLeft = pieces - split;
                int chunk = remaining / piecesLeft;   // one balanced leaf
                int leftover = remaining - chunk;     // fed into next split
                result.add(new int[]{idx, chunk, leftover});
                remaining = leftover;
            }
        }

        return result;
    }

    public static void main(String[] args) {
        List<Integer> counts = Arrays.asList(100, 5000, 80, 90, 4800, 110);

        // skewScore
        double score = skewScore(counts);
        System.out.printf("skewScore: %.4f  (expected ~1.947)%n", score);

        // detectHotPartitions
        List<Integer> hot = detectHotPartitions(counts, 1.0);
        System.out.println("detectHotPartitions: " + hot + "  (expected [1, 4])");

        // rebalancePlan
        List<int[]> plan = rebalancePlan(counts, 8);
        System.out.println("rebalancePlan:");
        for (int[] t : plan) {
            System.out.printf("  (%d, %d, %d)%n", t[0], t[1], t[2]);
        }

        // Edge cases
        System.out.println("\n-- Edge Cases --");
        System.out.printf("Single partition: %.1f%n", skewScore(Arrays.asList(500)));
        System.out.printf("All zeros: %.1f%n", skewScore(Arrays.asList(0, 0, 0)));
        System.out.println("No hot: " + detectHotPartitions(Arrays.asList(100, 110, 90), 0.5));
        System.out.println("All same: " + detectHotPartitions(Arrays.asList(200, 200, 200), 0.0));
    }
}