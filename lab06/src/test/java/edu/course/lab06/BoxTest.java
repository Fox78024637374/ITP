package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class BoxTest {

    // box.set(42) для Box<String> не компилируется: параметр типа не принимает Integer

    @Test
    void storesStringValue() {
        Box<String> box = new Box<>("first");

        assertEquals("first", box.get());

        box.set("second");

        assertEquals("second", box.get());
    }

    @Test
    void storesIntegerValue() {
        Box<Integer> box = new Box<>(42);

        assertEquals(42, box.get());

        box.set(7);

        assertEquals(7, box.get());
    }

    @Test
    void returnsDeclaredTypeWithoutCast() {
        Box<String> box = new Box<>("text");

        String value = box.get();

        assertEquals("text", value);
    }
}
