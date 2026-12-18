package edu.course.lab08;

public final class ArrayStatistics
        implements TaskFunction<double[], Statistics> {

    @Override
    public Statistics apply(double[] input) {

        if (input == null || input.length == 0) {
            throw new IllegalArgumentException("Array is null or empty");
        }

        double sum = 0.0;
        for (double v: input){
            sum += v;
        }

        double avr = sum / input.length;

        return new Statistics(sum, avr);
    }
}