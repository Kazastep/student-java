package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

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
        throw new UnsupportedOperationException("Implement in lab08");
    }
}
