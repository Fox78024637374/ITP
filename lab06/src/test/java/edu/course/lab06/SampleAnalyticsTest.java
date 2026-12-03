package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SampleAnalyticsTest {

    private final SampleAnalytics analytics = new SampleAnalytics();

    private static Sample sample(String id, String source, int featureCount, SampleStatus status) {
        return new Sample(id, "label-" + id, source, featureCount, status);
    }

    private static List<Sample> samples() {
        List<Sample> samples = new ArrayList<>();
        samples.add(sample("S-103", "camera-2", 128, SampleStatus.READY));
        samples.add(sample("S-101", "camera-1", 8, SampleStatus.READY));
        samples.add(sample("S-102", "camera-2", 64, SampleStatus.TRAINING));
        samples.add(sample("S-104", "camera-3", 8, SampleStatus.FAILED));
        return samples;
    }

    private static List<String> ids(List<Sample> samples) {
        List<String> ids = new ArrayList<>();
        for (Sample sample : samples) {
            ids.add(sample.getId());
        }
        return ids;
    }

    @Test
    void countsSamplesByStatus() {
        Map<SampleStatus, Integer> counts = analytics.countByStatus(samples());

        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.TRAINING));
        assertEquals(1, counts.get(SampleStatus.FAILED));
        assertEquals(3, counts.size());
    }

    @Test
    void countsOnlyStatusesPresentInData() {
        List<Sample> onlyReady = List.of(sample("S-101", "camera-1", 8, SampleStatus.READY));

        Map<SampleStatus, Integer> counts = analytics.countByStatus(onlyReady);

        assertEquals(Set.of(SampleStatus.READY), counts.keySet());
        assertEquals(1, counts.get(SampleStatus.READY));
    }

    @Test
    void collectsUniqueSourcesInFirstAppearanceOrder() {
        Set<String> sources = analytics.uniqueSources(samples());

        assertEquals(List.of("camera-2", "camera-1", "camera-3"), List.copyOf(sources));
    }

    @Test
    void sourcesAreComparedAsStrings() {
        List<Sample> data = List.of(
                sample("S-101", "Камера 1", 8, SampleStatus.READY),
                sample("S-102", "Камера 1", 16, SampleStatus.READY));

        assertEquals(Set.of("Камера 1"), analytics.uniqueSources(data));
    }

    @Test
    void sortsByFeatureCountThenId() {
        List<Sample> sorted = analytics.sortedByFeatureCountAndId(samples());

        assertEquals(List.of("S-101", "S-104", "S-102", "S-103"), ids(sorted));
    }

    @Test
    void sortingDoesNotChangeSourceList() {
        List<Sample> source = samples();

        analytics.sortedByFeatureCountAndId(source);

        assertEquals(List.of("S-103", "S-101", "S-102", "S-104"), ids(source));
    }

    @Test
    void emptyListGivesEmptyResults() {
        List<Sample> empty = List.of();

        assertTrue(analytics.countByStatus(empty).isEmpty());
        assertTrue(analytics.uniqueSources(empty).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(empty).isEmpty());
    }

    @Test
    void nullListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> analytics.countByStatus(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.uniqueSources(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortedByFeatureCountAndId(null));
    }
}
