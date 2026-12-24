package edu.course.lab08;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class CallableBasicsTest {

    @Test
    void threeCallablesOnFixedPoolKeepSubmissionOrder() throws Exception {
        Callable<Integer> first = () -> 10;
        Callable<Integer> second = () -> 20;
        Callable<Integer> third = () -> 30;
        List<Integer> results = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            futures.add(executor.submit(first));
            futures.add(executor.submit(second));
            futures.add(executor.submit(third));
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }

        assertEquals(List.of(10, 20, 30), results);
        assertTrue(executor.isShutdown());
        assertTrue(executor.isTerminated());
    }
}
