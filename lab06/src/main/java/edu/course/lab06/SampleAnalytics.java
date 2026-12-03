package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SampleAnalytics {

    public Map<SampleStatus, Integer> countByStatus(List<Sample> samples) {
        requireSamples(samples);
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (Sample sample : samples) {
            SampleStatus status = sample.getStatus();
            Integer current = counts.get(status);
            counts.put(status, current == null ? 1 : current + 1);
        }
        return counts;
    }

    public Set<String> uniqueSources(List<Sample> samples) {
        requireSamples(samples);
        Set<String> sources = new LinkedHashSet<>();
        for (Sample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public List<Sample> sortedByFeatureCountAndId(List<Sample> samples) {
        requireSamples(samples);
        List<Sample> sorted = new ArrayList<>(samples);
        sorted.sort(Comparator.comparingInt(Sample::getFeatureCount).thenComparing(Sample::getId));
        return sorted;
    }

    private static void requireSamples(List<Sample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
    }
}
