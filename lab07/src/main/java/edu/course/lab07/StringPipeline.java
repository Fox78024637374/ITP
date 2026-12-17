package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class StringPipeline {

    public static List<String> normalize(List<String> values) {
        if (values == null) {
            throw new IllegalArgumentException("Список не может быть null");
        }
        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
