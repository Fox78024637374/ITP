package edu.course.lab08;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    private static List<Integer> values(List<TaskResult<Integer>> results) {
        return results.stream().map(TaskResult::value).toList();
    }

    private static List<Integer> indices(List<TaskResult<Integer>> results) {
        return results.stream().map(TaskResult::index).toList();
    }

    @Test
    void emptyInputGivesEmptyResults() throws Exception {
        List<Integer> inputs = List.of();

        assertTrue(processor.processSequentially(inputs, value -> value * 2).isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(inputs, value -> value * 2, executor).isEmpty());
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void sequentialKeepsOrderAndValues() {
        List<TaskResult<Integer>> results = processor.processSequentially(List.of(1, 2, 3), value -> value * 10);

        assertEquals(List.of(10, 20, 30), values(results));
        assertEquals(List.of(0, 1, 2), indices(results));
        for (TaskResult<Integer> result : results) {
            assertTrue(result.isSuccess());
            assertNull(result.error());
        }
    }

    @Test
    @Timeout(10)
    void concurrentKeepsInputOrder() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3), value -> value * 10, executor);

            assertEquals(List.of(10, 20, 30), values(results));
            assertEquals(List.of(0, 1, 2), indices(results));
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    @Timeout(10)
    void orderDoesNotDependOnCompletionTime() throws Exception {
        CountDownLatch gate = new CountDownLatch(1);
        TaskFunction<Integer, Integer> function = input -> {
            if (input == 1) {
                gate.await();
            }
            if (input == 3) {
                gate.countDown();
            }
            return input * 10;
        };

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(List.of(1, 2, 3), function, executor);

            assertEquals(List.of(10, 20, 30), values(results));
            assertEquals(List.of(0, 1, 2), indices(results));
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    @Timeout(10)
    void oneFailedTaskDoesNotHideOthers() throws Exception {
        TaskFunction<Integer, Integer> function = input -> {
            if (input == 2) {
                throw new IllegalStateException("bad input");
            }
            return input * 10;
        };

        List<TaskResult<Integer>> sequential = processor.processSequentially(List.of(1, 2, 3), function);
        assertEquals(3, sequential.size());
        assertTrue(sequential.get(0).isSuccess());
        assertEquals(10, sequential.get(0).value());
        assertFalse(sequential.get(1).isSuccess());
        assertEquals(1, sequential.get(1).index());
        assertInstanceOf(IllegalStateException.class, sequential.get(1).error());
        assertTrue(sequential.get(2).isSuccess());
        assertEquals(30, sequential.get(2).value());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> concurrent = processor.processConcurrently(List.of(1, 2, 3), function, executor);

            assertEquals(3, concurrent.size());
            assertEquals(10, concurrent.get(0).value());
            assertFalse(concurrent.get(1).isSuccess());
            assertEquals(1, concurrent.get(1).index());
            assertInstanceOf(IllegalStateException.class, concurrent.get(1).error());
            assertEquals(30, concurrent.get(2).value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void checkedExceptionBecomesFailure() throws Exception {
        TaskFunction<Integer, Integer> function = input -> {
            if (input == 2) {
                throw new Exception("checked");
            }
            return input;
        };

        List<TaskResult<Integer>> results = processor.processSequentially(List.of(1, 2, 3), function);

        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertInstanceOf(Exception.class, results.get(1).error());
        assertTrue(results.get(2).isSuccess());
    }

    @Test
    @Timeout(10)
    void inputListIsNotModified() throws Exception {
        List<Integer> inputs = new ArrayList<>(List.of(3, 1, 2));
        List<Integer> copy = new ArrayList<>(inputs);

        List<TaskResult<Integer>> sequential = processor.processSequentially(inputs, value -> value * 2);
        assertEquals(copy, inputs);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> concurrent = processor.processConcurrently(inputs, value -> value * 2, executor);
            assertEquals(copy, inputs);
            assertEquals(values(sequential), values(concurrent));
            assertEquals(indices(sequential), indices(concurrent));
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    @Timeout(10)
    void executorIsNotShutDownByProcessor() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3), value -> value * 10, executor);

            assertEquals(3, results.size());
            assertFalse(executor.isShutdown());
            assertFalse(executor.isTerminated());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        assertTrue(executor.isShutdown());
    }

    @Test
    @Timeout(10)
    void interruptionIsPropagated() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Thread.currentThread().interrupt();
            try {
                assertThrows(InterruptedException.class, () -> processor.processConcurrently(
                        List.of(1),
                        value -> {
                            new CountDownLatch(1).await();
                            return value;
                        },
                        executor));
                assertTrue(Thread.currentThread().isInterrupted());
            } finally {
                Thread.interrupted();
            }
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    void nullArgumentsAreRejected() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            assertThrows(IllegalArgumentException.class, () -> processor.processSequentially(null, value -> value));
            assertThrows(IllegalArgumentException.class, () -> processor.processSequentially(List.of(1), null));
            assertThrows(IllegalArgumentException.class, () -> processor.processConcurrently(null, value -> value, executor));
            assertThrows(IllegalArgumentException.class, () -> processor.processConcurrently(List.of(1), null, executor));
            assertThrows(IllegalArgumentException.class, () -> processor.processConcurrently(List.of(1), value -> value, null));
        } finally {
            executor.shutdown();
        }
    }
}
