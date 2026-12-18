package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Учебный каркас: оба метода реализует студент в ЛР 8. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {

            List<TaskResult<R>> results = new ArrayList<>();

            int index = 0;
            for (T input: inputs){
                TaskResult<R> res;
                try {
                    R fun = function.apply(input);
                    res = TaskResult.success(index, fun);
                } catch (Exception e) {
                    res = TaskResult.failure(index, e);
                }
                index++;
                results.add(res);
            }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        
                List<Future<R>> futures = new ArrayList<Future<R>>();
                List<TaskResult<R>> results = new ArrayList<>();

                for (T input: inputs){
                    Callable<R> value = () -> function.apply(input);
                    futures.add(executor.submit(value));
                }

                int index = 0;
                for (Future<R> future: futures){
                    TaskResult<R> res;
                    try{
                        R value = future.get();
                        res = TaskResult.success(index, value);
                    } catch (ExecutionException e) {

                        if (e.getCause() instanceof Exception cause) {
                            res = TaskResult.failure(index, cause);
                        } else {
                            res = TaskResult.failure(index, e);
                        }
                    }
                    results.add(res);
                    index++;
                }
            return results;

    }
}
