package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        if (inputs == null) {
            throw new IllegalArgumentException("Список входов не может быть null");
        }
        if (function == null) {
            throw new IllegalArgumentException("Функция не может быть null");
        }
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            T input = inputs.get(i);
            try {
                results.add(TaskResult.success(i, function.apply(input)));
            } catch (Exception error) {
                results.add(TaskResult.failure(i, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        if (inputs == null) {
            throw new IllegalArgumentException("Список входов не может быть null");
        }
        if (function == null) {
            throw new IllegalArgumentException("Функция не может быть null");
        }
        if (executor == null) {
            throw new IllegalArgumentException("Executor не может быть null");
        }
        List<Future<TaskResult<R>>> futures = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            T input = inputs.get(i);
            int index = i;
            Callable<TaskResult<R>> task = () -> {
                try {
                    return TaskResult.success(index, function.apply(input));
                } catch (Exception error) {
                    return TaskResult.failure(index, error);
                }
            };
            futures.add(executor.submit(task));
        }
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        try {
            for (int i = 0; i < futures.size(); i++) {
                try {
                    results.add(futures.get(i).get());
                } catch (ExecutionException error) {
                    Throwable cause = error.getCause();
                    if (cause instanceof Exception exception) {
                        results.add(TaskResult.failure(i, exception));
                    } else if (cause instanceof Error fatal) {
                        throw fatal;
                    } else {
                        throw new RuntimeException(cause);
                    }
                }
            }
        } catch (InterruptedException interrupted) {
            for (Future<TaskResult<R>> future : futures) {
                future.cancel(true);
            }
            Thread.currentThread().interrupt();
            throw interrupted;
        }
        return results;
    }
}
