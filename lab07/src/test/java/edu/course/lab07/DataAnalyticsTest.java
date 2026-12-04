package edu.course.lab07;

import edu.course.lab05.DataSample;
import edu.course.lab05.SampleStatus;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private final DataSample s1 = new DataSample(
            "S1", " cat ", "camera", 5, SampleStatus.READY);

    private final DataSample s2 = new DataSample(
            "S2", "Dog", "file", 3, SampleStatus.NEW);

    private final DataSample s3 = new DataSample(
            "S3", "bird", "camera", 5, SampleStatus.READY);

    private final DataSample s4 = new DataSample(
            "S4", "fish", "sensor", 12, SampleStatus.NEW);

    private final List<DataSample> samples = new ArrayList<>(
            List.of(s3, s2, s1, s4)
    );

    @Test
    void testFilterByStatus() {
        assertEquals(
                List.of(s3, s1),
                analytics.filterByStatus(samples, SampleStatus.READY)
        );

        assertEquals(
                List.of(s2, s4),
                analytics.filterByStatus(samples, SampleStatus.NEW)
        );
    }

    @Test
    void testFilterWithoutMatches() {
        assertTrue(
                analytics.filterByStatus(
                        List.of(s1), SampleStatus.NEW
                ).isEmpty()
        );
    }

    @Test
    void testNormalizedLabels() {
        assertEquals(
                List.of("BIRD", "CAT", "DOG", "FISH"),
                analytics.normalizedLabels(samples)
        );
    }

    @Test
    void testCountBySource() {
        Map<String, Long> expected = Map.of(
                "camera", 2L,
                "file", 1L,
                "sensor", 1L
        );

        assertEquals(expected, analytics.countBySource(samples));
    }

    @Test
    void testMaxByFeatureCount() {
        Optional<DataSample> result =
                analytics.maxByFeatureCount(samples);

        assertTrue(result.isPresent());
        assertSame(s4, result.orElseThrow());
    }

    @Test
    void testMaxWithoutElements() {
        assertTrue(
                analytics.maxByFeatureCount(List.of()).isEmpty()
        );
    }

    @Test
    void testSortedSamples() {
        assertEquals(
                List.of(s2, s1, s3, s4),
                analytics.sortedSamples(samples)
        );
    }

    @Test
    void testEmptyList() {
        List<DataSample> empty = List.of();

        assertTrue(
                analytics.filterByStatus(empty, SampleStatus.READY)
                         .isEmpty()
        );

        assertTrue(analytics.normalizedLabels(empty).isEmpty());

        assertTrue(analytics.countBySource(empty).isEmpty());

        assertTrue(analytics.maxByFeatureCount(empty).isEmpty());

        assertTrue(analytics.sortedSamples(empty).isEmpty());
    }

    @Test
    void testSingleElement() {
        List<DataSample> single = List.of(s1);

        assertEquals(
                single,
                analytics.filterByStatus(single, SampleStatus.READY)
        );

        assertEquals(
                List.of("CAT"),
                analytics.normalizedLabels(single)
        );

        assertEquals(
                Map.of("camera", 1L),
                analytics.countBySource(single)
        );

        assertEquals(
                Optional.of(s1),
                analytics.maxByFeatureCount(single)
        );

        assertEquals(single, analytics.sortedSamples(single));
    }

    @Test
    void testInputListUnchanged() {
        List<DataSample> copy = new ArrayList<>(samples);

        analytics.filterByStatus(samples, SampleStatus.READY);
        assertEquals(copy, samples);

        analytics.normalizedLabels(samples);
        assertEquals(copy, samples);

        analytics.countBySource(samples);
        assertEquals(copy, samples);

        analytics.maxByFeatureCount(samples);
        assertEquals(copy, samples);

        analytics.sortedSamples(samples);
        assertEquals(copy, samples);
    }
}