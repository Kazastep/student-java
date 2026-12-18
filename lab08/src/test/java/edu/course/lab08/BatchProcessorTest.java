package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

public class BatchProcessorTest {

    @Test
    void shouldProcessEmptyListSequentially() {

        BatchProcessor<Integer, Integer> processor =
                new BatchProcessor<>();

        List<Integer> inputs = List.of();

        TaskFunction<Integer, Integer> function = x -> x * 2;

        List<TaskResult<Integer>> results =
                processor.processSequentially(inputs, function);

        assertTrue(results.isEmpty());
    }
    @Test
    void shouldProcessSuccessfullyInOrder() {

        BatchProcessor<Integer, Integer> processor =
                new BatchProcessor<>();

        List<Integer> inputs = List.of(10, 20, 30);

        TaskFunction<Integer, Integer> function = x -> x * 2;

        List<TaskResult<Integer>> results =
                processor.processSequentially(inputs, function);

        assertEquals(3, results.size());

        for (int i = 0; i < inputs.size(); i++) {

            TaskResult<Integer> result = results.get(i);

            assertEquals(i, result.index());
            assertEquals(inputs.get(i) * 2, result.value());
            assertTrue(result.isSuccess());
            assertNull(result.error());
        }
    }
    @Test
    void shouldHandleTaskFailureSequentially() {

        BatchProcessor<Integer, Integer> processor =
                new BatchProcessor<>();

        List<Integer> inputs = List.of(10, 0, 5);

        TaskFunction<Integer, Integer> function = x -> 100 / x;

        List<TaskResult<Integer>> results =
                processor.processSequentially(inputs, function);

        assertEquals(3, results.size());

        assertTrue(results.get(0).isSuccess());
        assertEquals(0, results.get(0).index());
        assertEquals(10, results.get(0).value());

        assertFalse(results.get(1).isSuccess());
        assertEquals(1, results.get(1).index());
        assertNull(results.get(1).value());

        assertInstanceOf(
                ArithmeticException.class,
                results.get(1).error()
        );

        assertTrue(results.get(2).isSuccess());
        assertEquals(2, results.get(2).index());
        assertEquals(20, results.get(2).value());
    }
    @Test
    void shouldProcessEmptyListConcurrently()
            throws InterruptedException {

        BatchProcessor<Integer, Integer> processor =
                new BatchProcessor<>();

        List<Integer> inputs = List.of();

        TaskFunction<Integer, Integer> function = x -> x * 2;

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            inputs, function, executor
                    );

            assertTrue(results.isEmpty());

        } finally {
            executor.shutdown();
        }
    }
    @Test
    void shouldProcessSuccessfullyConcurrently()
            throws InterruptedException {

        BatchProcessor<Integer, Integer> processor =
                new BatchProcessor<>();

        List<Integer> inputs = List.of(10, 20, 30);

        TaskFunction<Integer, Integer> function = x -> x * 2;

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            inputs, function, executor
                    );

            assertEquals(3, results.size());

            for (int i = 0; i < inputs.size(); i++) {

                TaskResult<Integer> result = results.get(i);

                assertEquals(i, result.index());
                assertEquals(inputs.get(i) * 2, result.value());
                assertTrue(result.isSuccess());
                assertNull(result.error());
            }

        } finally {
            executor.shutdown();
        }
    }
    @Test
    void shouldPreserveOrderConcurrently()
            throws InterruptedException {

        BatchProcessor<Integer, Integer> processor =
                new BatchProcessor<>();

        List<Integer> inputs = List.of(10, 20, 30);

        CountDownLatch completed = new CountDownLatch(1);

        ExecutorService executor = new ThreadPoolExecutor(
                2,
                2,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>()
        ) {
            @Override
            protected void afterExecute(Runnable task, Throwable error) {
                super.afterExecute(task, error);
                completed.countDown();
            }
        };

        TaskFunction<Integer, Integer> function = x -> {

            if (x == 10) {
                if (!completed.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "Другая задача не завершилась"
                    );
                }
            }

            return x * 2;
        };

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            inputs, function, executor
                    );

            assertEquals(3, results.size());

            for (int i = 0; i < inputs.size(); i++) {
                assertTrue(results.get(i).isSuccess());
                assertEquals(i, results.get(i).index());
                assertEquals(inputs.get(i) * 2, results.get(i).value());
            }

        } finally {
            executor.shutdown();
        }
    }
    @Test
    void shouldHandleTaskFailureConcurrently()
            throws InterruptedException {

        BatchProcessor<Integer, Integer> processor =
                new BatchProcessor<>();

        List<Integer> inputs = List.of(10, 0, 5);

        TaskFunction<Integer, Integer> function = x -> 100 / x;

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(
                            inputs, function, executor
                    );

            assertEquals(3, results.size());

            assertEquals(0, results.get(0).index());
            assertTrue(results.get(0).isSuccess());
            assertEquals(10, results.get(0).value());

            assertEquals(1, results.get(1).index());
            assertFalse(results.get(1).isSuccess());
            assertNull(results.get(1).value());

            assertInstanceOf(
                    ArithmeticException.class,
                    results.get(1).error()
            );

            assertEquals(2, results.get(2).index());
            assertTrue(results.get(2).isSuccess());
            assertEquals(20, results.get(2).value());

        } finally {
            executor.shutdown();
        }
    }
}