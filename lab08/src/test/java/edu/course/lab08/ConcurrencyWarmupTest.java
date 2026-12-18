package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConcurrencyWarmupTest {

    @Test
    void shouldReturnResultsInOrder()
            throws InterruptedException, ExecutionException {

        ConcurrencyWarmup warmup = new ConcurrencyWarmup();

        List<Integer> results = warmup.process();

        assertEquals(List.of(10, 20, 30), results);
    }
}