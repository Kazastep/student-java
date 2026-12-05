package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProcessorScannerTest {

    private final ProcessorScanner scanner =
            new ProcessorScanner();

    @Test
    void findAnnotatedMethods() {
        assertEquals(
                List.of("countBySource", "filterByStatus"),
                scanner.searchAnn(DataAnalytics.class)
        );
    }

    @Test
    void classWithoutAnnotations() {
        assertTrue(
                scanner.searchAnn(String.class).isEmpty()
        );
    }

    @Test
    void annotationHasRuntimeRetention() {
        Retention retention =
                DataProcessor.class.getAnnotation(Retention.class);

        assertNotNull(retention);

        assertEquals(
                RetentionPolicy.RUNTIME,
                retention.value()
        );
    }

    @Test
    void annotationTargetsMethods() {
        Target target =
                DataProcessor.class.getAnnotation(Target.class);

        assertNotNull(target);

        assertArrayEquals(
                new ElementType[]{ElementType.METHOD},
                target.value()
        );
    }

    @Test
    void scannerWorksWithAnotherClass() {
        assertEquals(
                List.of("first", "second"),
                scanner.searchAnn(TestProcessor.class)
        );
    }

    private static class TestProcessor {

        @DataProcessor
        public void second() {
        }

        @DataProcessor
        public void first() {
        }
    }
}