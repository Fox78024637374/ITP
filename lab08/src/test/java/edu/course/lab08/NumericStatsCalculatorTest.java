package edu.course.lab08;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class NumericStatsCalculatorTest {

    @Test
    void computesSumAndMean() {
        assertEquals(new NumericStats(6L, 2.0), NumericStatsCalculator.calculate(new int[]{1, 2, 3}));
        assertEquals(new NumericStats(9L, 4.5), NumericStatsCalculator.calculate(new int[]{4, 5}));
        assertEquals(new NumericStats(-6L, -2.0), NumericStatsCalculator.calculate(new int[]{-1, -2, -3}));
    }

    @Test
    void rejectsNullAndEmptyArray() {
        assertThrows(IllegalArgumentException.class, () -> NumericStatsCalculator.calculate(null));
        assertThrows(IllegalArgumentException.class, () -> NumericStatsCalculator.calculate(new int[]{}));
    }

    @Test
    @Timeout(10)
    void processesDatasetPartsWithOneInvalidPart() throws Exception {
        BatchProcessor<int[], NumericStats> processor = new BatchProcessor<>();
        List<int[]> parts = List.of(new int[]{1, 2, 3}, new int[]{}, new int[]{4, 5});

        List<TaskResult<NumericStats>> sequential =
                processor.processSequentially(parts, NumericStatsCalculator::calculate);
        assertEquals(3, sequential.size());
        assertEquals(new NumericStats(6L, 2.0), sequential.get(0).value());
        assertFalse(sequential.get(1).isSuccess());
        assertInstanceOf(IllegalArgumentException.class, sequential.get(1).error());
        assertEquals(new NumericStats(9L, 4.5), sequential.get(2).value());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<NumericStats>> concurrent =
                    processor.processConcurrently(parts, NumericStatsCalculator::calculate, executor);
            assertEquals(3, concurrent.size());
            assertEquals(new NumericStats(6L, 2.0), concurrent.get(0).value());
            assertFalse(concurrent.get(1).isSuccess());
            assertInstanceOf(IllegalArgumentException.class, concurrent.get(1).error());
            assertEquals(new NumericStats(9L, 4.5), concurrent.get(2).value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}
