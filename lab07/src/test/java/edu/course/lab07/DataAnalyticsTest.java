package edu.course.lab07;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    private static Sample sample(String id, String label, String source, int features, SampleStatus status) {
        return new Sample(id, label, source, features, status);
    }

    private static List<Sample> samples() {
        List<Sample> list = new ArrayList<>();
        list.add(sample("S-103", " Cat ", "camera-2", 128, SampleStatus.READY));
        list.add(sample("S-101", "dog", "camera-1", 8, SampleStatus.READY));
        list.add(sample("S-102", "ANT", "camera-2", 64, SampleStatus.TRAINING));
        list.add(sample("S-104", "Fox", "camera-3", 8, SampleStatus.FAILED));
        return list;
    }

    @Test
    void filtersByStatus() {
        List<Sample> source = samples();

        List<String> ready = analytics.filterByStatus(source, SampleStatus.READY).stream()
                .map(Sample::getId)
                .toList();
        assertEquals(List.of("S-103", "S-101"), ready);
        assertEquals(1, analytics.filterByStatus(source, SampleStatus.TRAINING).size());
        assertEquals(1, analytics.filterByStatus(source, SampleStatus.FAILED).size());
    }

    @Test
    void sortedNormalizedLabels() {
        assertEquals(List.of("ant", "cat", "dog", "fox"),
                analytics.sortedNormalizedLabels(samples()));
    }

    @Test
    void countsBySource() {
        Map<String, Long> counts = analytics.countBySource(samples());

        assertEquals(2L, counts.get("camera-2"));
        assertEquals(1L, counts.get("camera-1"));
        assertEquals(1L, counts.get("camera-3"));
        assertEquals(3, counts.size());
    }

    @Test
    void findsSampleWithMaxFeatureCount() {
        Sample best = analytics.maxByFeatureCount(samples()).orElseThrow();

        assertEquals("S-103", best.getId());
        assertEquals(128, best.getFeatureCount());
    }

    @Test
    void sortsByFeatureCountAndId() {
        List<Sample> sorted = analytics.sortedByFeatureCountAndId(samples());
        List<String> ids = sorted.stream().map(Sample::getId).toList();

        assertEquals(List.of("S-101", "S-104", "S-102", "S-103"), ids);
    }

    @Test
    void inputListIsNotModified() {
        List<Sample> source = samples();
        List<Sample> copy = new ArrayList<>(source);

        analytics.filterByStatus(source, SampleStatus.READY);
        analytics.sortedNormalizedLabels(source);
        analytics.countBySource(source);
        analytics.maxByFeatureCount(source);
        analytics.sortedByFeatureCountAndId(source);

        assertEquals(copy, source);
        assertSame(copy.get(0), source.get(0));
    }

    @Test
    void emptyListGivesEmptyResults() {
        List<Sample> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, SampleStatus.READY).isEmpty());
        assertTrue(analytics.sortedNormalizedLabels(empty).isEmpty());
        assertTrue(analytics.countBySource(empty).isEmpty());
        assertFalse(analytics.maxByFeatureCount(empty).isPresent());
        assertTrue(analytics.sortedByFeatureCountAndId(empty).isEmpty());
    }

    @Test
    void singleElement() {
        List<Sample> one = List.of(sample("S-101", "cat", "camera-1", 8, SampleStatus.READY));

        assertEquals(1, analytics.filterByStatus(one, SampleStatus.READY).size());
        assertEquals(List.of("cat"), analytics.sortedNormalizedLabels(one));
        assertEquals(1L, analytics.countBySource(one).get("camera-1"));
        assertEquals("S-101", analytics.maxByFeatureCount(one).orElseThrow().getId());
        assertEquals(1, analytics.sortedByFeatureCountAndId(one).size());
    }

    @Test
    void nullListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> analytics.filterByStatus(null, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortedNormalizedLabels(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.countBySource(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.maxByFeatureCount(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortedByFeatureCountAndId(null));
    }

    @Test
    void nullStatusIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> analytics.filterByStatus(samples(), null));
    }
}
