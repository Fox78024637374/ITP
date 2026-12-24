package edu.course.lab08;

public final class NumericStatsCalculator {

    public static NumericStats calculate(int[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Часть данных не может быть null или пустой");
        }
        long sum = 0;
        for (int value : values) {
            sum += value;
        }
        return new NumericStats(sum, (double) sum / values.length);
    }
}
