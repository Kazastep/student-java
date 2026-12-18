package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

public class ArrayStatisticsTest {

    @Test
    void shouldCalculateSumAndAverage() {

        ArrayStatistics function = new ArrayStatistics();

        double[] input = {1, 2, 3};

        Statistics result = function.apply(input);

        assertEquals(6.0, result.sum(), 0.000001);
        assertEquals(2.0, result.average(), 0.000001);
    }

    @Test
    void shouldProcessNegativeNumbers() {

        ArrayStatistics function = new ArrayStatistics();

        double[] input = {-10, 5, -1};

        Statistics result = function.apply(input);

        assertEquals(-6.0, result.sum(), 0.000001);
        assertEquals(-2.0, result.average(), 0.000001);
    }

    @Test
    void shouldRejectEmptyArray() {

        ArrayStatistics function = new ArrayStatistics();

        double[] input = {};

        assertThrows(
                IllegalArgumentException.class,
                () -> function.apply(input)
        );
    }

    @Test
    void shouldRejectNullArray() {

        ArrayStatistics function = new ArrayStatistics();

        assertThrows(
                IllegalArgumentException.class,
                () -> function.apply(null)
        );
    }


    @Test
    void shouldProcessArraysSequentially() {

        BatchProcessor<double[], Statistics> processor =
                new BatchProcessor<>();

        ArrayStatistics function = new ArrayStatistics();

        List<double[]> inputs = List.of(
                new double[]{1, 2, 3},
                new double[]{},
                new double[]{10, 20, 30}
        );

        List<TaskResult<Statistics>> results =
                processor.processSequentially(inputs, function);

        assertEquals(3, results.size());

        // Первый массив
        assertEquals(0, results.get(0).index());
        assertTrue(results.get(0).isSuccess());
        assertEquals(
                new Statistics(6.0, 2.0),
                results.get(0).value()
        );
        assertNull(results.get(0).error());

        // Второй массив — ошибка
        assertEquals(1, results.get(1).index());
        assertFalse(results.get(1).isSuccess());
        assertNull(results.get(1).value());

        assertInstanceOf(
                IllegalArgumentException.class,
                results.get(1).error()
        );

        // Третий массив
        assertEquals(2, results.get(2).index());
        assertTrue(results.get(2).isSuccess());
        assertEquals(
                new Statistics(60.0, 20.0),
                results.get(2).value()
        );
        assertNull(results.get(2).error());
    }

    @Test
    void shouldProcessArraysConcurrently()
            throws InterruptedException {

        BatchProcessor<double[], Statistics> processor =
                new BatchProcessor<>();

        ArrayStatistics function = new ArrayStatistics();

        List<double[]> inputs = List.of(
                new double[]{1, 2, 3},
                new double[]{},
                new double[]{10, 20, 30}
        );

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Statistics>> results =
                    processor.processConcurrently(
                            inputs, function, executor
                    );

            assertEquals(3, results.size());

            // Первый массив
            assertEquals(0, results.get(0).index());
            assertTrue(results.get(0).isSuccess());
            assertEquals(
                    new Statistics(6.0, 2.0),
                    results.get(0).value()
            );
            assertNull(results.get(0).error());

            // Второй массив — ошибка
            assertEquals(1, results.get(1).index());
            assertFalse(results.get(1).isSuccess());
            assertNull(results.get(1).value());

            assertInstanceOf(
                    IllegalArgumentException.class,
                    results.get(1).error()
            );

            // Третий массив
            assertEquals(2, results.get(2).index());
            assertTrue(results.get(2).isSuccess());
            assertEquals(
                    new Statistics(60.0, 20.0),
                    results.get(2).value()
            );
            assertNull(results.get(2).error());

        } finally {
            executor.shutdown();
        }
    }
}