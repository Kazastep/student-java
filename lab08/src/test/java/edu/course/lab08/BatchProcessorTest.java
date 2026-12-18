package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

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
}