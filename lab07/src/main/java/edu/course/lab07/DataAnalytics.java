package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {

    public List<Sample> filterByStatus(List<Sample> samples, SampleStatus status) {
        requireSamples(samples);
        if (status == null) {
            throw new IllegalArgumentException("Статус не может быть null");
        }
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public List<String> sortedNormalizedLabels(List<Sample> samples) {
        requireSamples(samples);
        return samples.stream()
                .map(sample -> sample.getLabel().trim().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public Map<String, Long> countBySource(List<Sample> samples) {
        requireSamples(samples);
        return samples.stream()
                .collect(Collectors.groupingBy(Sample::getSource, Collectors.counting()));
    }

    public Optional<Sample> maxByFeatureCount(List<Sample> samples) {
        requireSamples(samples);
        return samples.stream()
                .max(Comparator.comparingInt(Sample::getFeatureCount));
    }

    public List<Sample> sortedByFeatureCountAndId(List<Sample> samples) {
        requireSamples(samples);
        return samples.stream()
                .sorted(Comparator.comparingInt(Sample::getFeatureCount).thenComparing(Sample::getId))
                .toList();
    }

    private static void requireSamples(List<Sample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
    }
}
