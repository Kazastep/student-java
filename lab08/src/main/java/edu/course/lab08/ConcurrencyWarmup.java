package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

public class ConcurrencyWarmup {

    public List<Integer> process()
            throws InterruptedException, ExecutionException {
                Callable<Integer> task1 = () -> {
                    return 10;
                };
                Callable<Integer> task2 = () -> {
                    return 20;
                };
                Callable<Integer> task3 = () -> {
                    return 30;
                };

                List<Callable<Integer>> tasks = List.of(task1,task2,task3);
            
                ExecutorService executor = Executors.newFixedThreadPool(2);

                    try {

                        List<Integer> results = new ArrayList<Integer>();

                        List<Future<Integer>> futures = new ArrayList<Future<Integer>>();

                        for (Callable<Integer> task: tasks){
                            Future<Integer> res = executor.submit(task);
                            futures.add(res);
                        }

                        for (Future<Integer> future: futures){
                            results.add(future.get());
                        }
                        return  results;
                    } finally {
                        executor.shutdown();
                    }
    }
}