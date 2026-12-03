package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class SampleTest {

    @Test
    void storesTrimmedFields() {
        Sample sample = new Sample(" S-101 ", " cat ", " camera-1 ", 128, SampleStatus.READY);

        assertEquals("S-101", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera-1", sample.getSource());
        assertEquals(128, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void rejectsBlankId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample(" ", "cat", "camera-1", 128, SampleStatus.READY));
    }

    @Test
    void rejectsNonPositiveFeatureCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("S-101", "cat", "camera-1", 0, SampleStatus.READY));
    }

    @Test
    void rejectsNullStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("S-101", "cat", "camera-1", 128, null));
    }
}
