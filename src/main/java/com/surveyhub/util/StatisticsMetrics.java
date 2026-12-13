package com.surveyhub.util;

public final class StatisticsMetrics {

    private StatisticsMetrics() {
    }

    public static double average(long total, long count) {
        return count == 0 ? 0.0 : (double) total / count;
    }

    public static double completionRate(long answered, double possible) {
        return possible == 0 ? 0.0 : answered * 100.0 / possible;
    }
}
