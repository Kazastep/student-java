package edu.course.lab07;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

public class StreamPreparation {

    public List<String> process(List<String> words) {
        return words.stream()
                .filter(word -> word.length() > 0)
                .map(word -> word.toUpperCase())
                .sorted(Comparator.comparingInt(String::length)
                    .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}