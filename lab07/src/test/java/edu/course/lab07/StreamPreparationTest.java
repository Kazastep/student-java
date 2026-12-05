package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StreamPreparationTest {

    private final StreamPreparation preparation =
            new StreamPreparation();

    @Test
    void processStrings() {
        List<String> original = new ArrayList<>(
                List.of("java", "", "git", "maven", "api")
        );

        List<String> copy = new ArrayList<>(original);

        assertEquals(
                List.of("API", "GIT", "JAVA", "MAVEN"),
                preparation.process(original)
        );

        assertEquals(copy, original);
    }

    @Test
    void processEmptyList() {
        assertTrue(
                preparation.process(List.of()).isEmpty()
        );
    }

    @Test
    void processOnlyEmptyStrings() {
        assertTrue(
                preparation.process(
                        List.of("", "", "")
                ).isEmpty()
        );
    }
}