package edu.course.lab07;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class StringPipelineTest {

    @Test
    void normalizesNonEmptyValues() {
        List<String> source = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = List.copyOf(source);

        List<String> result = StringPipeline.normalize(source);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, source);
    }

    @Test
    void skipsNullAndBlankValues() {
        List<String> source = new ArrayList<>();
        source.add("b");
        source.add(null);
        source.add("   ");
        source.add("a");

        assertEquals(List.of("A", "B"), StringPipeline.normalize(source));
    }

    @Test
    void emptyListGivesEmptyResult() {
        assertTrue(StringPipeline.normalize(List.of()).isEmpty());
    }

    @Test
    void nullListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> StringPipeline.normalize(null));
    }
}
