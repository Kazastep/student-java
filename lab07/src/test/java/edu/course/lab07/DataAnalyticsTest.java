package edu.course.lab07;

import org.junit.jupiter.api.Test;

import edu.course.lab05.DataSample;
import edu.course.lab05.SampleStatus;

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
            "S2", "dog", "file", 3, SampleStatus.NEW);

    private final DataSample s3 = new DataSample(
            "S3", "bird", "camera", 5, SampleStatus.READY);

    private final DataSample s4 = new DataSample(
            "S4", "fish", "sensor", 12, SampleStatus.NEW);

    private final List<DataSample> samples =
            List.of(s3, s2, s1, s4);


    // filterByStatus

    @Test
    void filterReadySamples() {
        assertEquals(
                List.of(s3, s1),
                analytics.filterByStatus(samples, SampleStatus.READY)
        );
    }

    @Test
    void filterNewSamples() {
        assertEquals(
                List.of(s2, s4),
                analytics.filterByStatus(samples, SampleStatus.NEW)
        );
    }

    @Test
    void filterWithoutMatches() {
        assertTrue(
                analytics.filterByStatus(
                        List.of(s1, s3), SampleStatus.NEW
                ).isEmpty()
        );
    }


    // normalizedLabels

    @Test
    void normalizeAndSortLabels() {
        assertEquals(
                List.of("BIRD", "CAT", "DOG", "FISH"),
                analytics.normalizedLabels(samples)
        );
    }

    @Test
    void normalizedLabelsPreserveDuplicates() {
        assertEquals(
                List.of("CAT", "CAT"),
                analytics.normalizedLabels(List.of(s1, s1))
        );
    }


    // countBySource

    @Test
    void countSamplesBySource() {
        assertEquals(
                Map.of(
                        "camera", 2L,
                        "file", 1L,
                        "sensor", 1L
                ),
                analytics.countBySource(samples)
        );
    }


    // maxByFeatureCount

    @Test
    void findMaxByFeatureCount() {
        assertEquals(
                Optional.of(s4),
                analytics.maxByFeatureCount(samples)
        );
    }

    @Test
    void maxFromEmptyList() {
        assertEquals(
                Optional.empty(),
                analytics.maxByFeatureCount(List.of())
        );
    }

    @Test
    void maxFromSingleElement() {
        assertEquals(
                Optional.of(s1),
                analytics.maxByFeatureCount(List.of(s1))
        );
    }


    // sortedSamples

    @Test
    void sortByFeatureCountAndId() {
        assertEquals(
                List.of(s2, s1, s3, s4),
                analytics.sortedSamples(samples)
        );
    }


    // topN

    @Test
    void findMostPopularSource() {
        assertEquals(
                List.of("camera"),
                analytics.topN(samples, 1)
        );
    }

    @Test
    void topNWithEqualCounts() {
        assertEquals(
                List.of("camera", "file", "sensor"),
                analytics.topN(samples, 3)
        );
    }

    @Test
    void topNWithZeroLimit() {
        assertTrue(
                analytics.topN(samples, 0).isEmpty()
        );
    }

    @Test
    void topNWithNegativeLimit() {
        assertThrows(
                IllegalArgumentException.class,
                () -> analytics.topN(samples, -1)
        );
    }

    @Test
    void topNWithLargeLimit() {
        assertEquals(
                List.of("camera", "file", "sensor"),
                analytics.topN(samples, 100)
        );
    }


    // flatMapFromLists

    @Test
    void flattenNestedLists() {
        List<List<DataSample>> nested = List.of(
                List.of(s1, s2),
                List.of(s3, s4)
        );

        assertEquals(
                List.of(s1, s2, s3, s4),
                analytics.flatMapFromLists(nested)
        );
    }

    @Test
    void flattenWithEmptyInnerList() {
        List<List<DataSample>> nested = List.of(
                List.of(s1),
                List.of(),
                List.of(s2)
        );

        assertEquals(
                List.of(s1, s2),
                analytics.flatMapFromLists(nested)
        );
    }

    @Test
    void flattenPreservesDuplicates() {
        List<List<DataSample>> nested = List.of(
                List.of(s1, s2),
                List.of(s1)
        );

        assertEquals(
                List.of(s1, s2, s1),
                analytics.flatMapFromLists(nested)
        );
    }

    @Test
    void flattenDoesNotModifyOriginalLists() {
        List<DataSample> first =
                new ArrayList<>(List.of(s1, s2));

        List<DataSample> second =
                new ArrayList<>(List.of(s3, s4));

        List<List<DataSample>> nested =
                new ArrayList<>(List.of(first, second));

        analytics.flatMapFromLists(nested);

        assertEquals(List.of(first, second), nested);
        assertEquals(List.of(s1, s2), first);
        assertEquals(List.of(s3, s4), second);
    }


    // Empty lists

    @Test
    void methodsHandleEmptyLists() {
        assertTrue(
                analytics.filterByStatus(
                        List.of(), SampleStatus.READY
                ).isEmpty()
        );

        assertTrue(
                analytics.normalizedLabels(List.of()).isEmpty()
        );

        assertTrue(
                analytics.countBySource(List.of()).isEmpty()
        );

        assertTrue(
                analytics.maxByFeatureCount(List.of()).isEmpty()
        );

        assertTrue(
                analytics.sortedSamples(List.of()).isEmpty()
        );

        assertTrue(
                analytics.topN(List.of(), 3).isEmpty()
        );

        assertTrue(
                analytics.flatMapFromLists(List.of()).isEmpty()
        );
    }


    // Original list immutability

    @Test
    void methodsDoNotModifyOriginalList() {
        List<DataSample> original = new ArrayList<>(samples);
        List<DataSample> copy = new ArrayList<>(original);

        analytics.filterByStatus(original, SampleStatus.READY);
        assertEquals(copy, original);

        analytics.normalizedLabels(original);
        assertEquals(copy, original);

        analytics.countBySource(original);
        assertEquals(copy, original);

        analytics.maxByFeatureCount(original);
        assertEquals(copy, original);

        analytics.sortedSamples(original);
        assertEquals(copy, original);

        analytics.topN(original, 2);
        assertEquals(copy, original);
    }
}