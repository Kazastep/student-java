package edu.course.lab08;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    public List<List<TaskResult<Statistics>>> main_work()
            throws InterruptedException {

        List<double[]> inputs = List.of(
                new double[]{1, 2, 3},
                new double[]{10, 20, 30},
                new double[]{},
                new double[]{4, 8}
        );

        BatchProcessor<double[], Statistics> processor =
                new BatchProcessor<>();

        TaskFunction<double[], Statistics> function =
                new ArrayStatistics();

        // Последовательная обработка
        List<TaskResult<Statistics>> sequentialResults =
                processor.processSequentially(inputs, function);


        // Конкурентная обработка
        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {
            List<TaskResult<Statistics>> concurrentResults =
                    processor.processConcurrently(
                            inputs, function, executor
                    );
        
        return List.of(sequentialResults, concurrentResults);

        } finally {
            executor.shutdown();
        }
    }

}