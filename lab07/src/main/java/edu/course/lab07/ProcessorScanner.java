package edu.course.lab07;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

public class ProcessorScanner {

    public List<String> searchAnn(Class<?> clazz){
        Method[] methods = clazz.getDeclaredMethods();
        return Arrays.stream(methods)
              .filter(method -> method.isAnnotationPresent(DataProcessor.class))
              .map(method -> method.getName())
              .sorted()
              .toList();
    }
}