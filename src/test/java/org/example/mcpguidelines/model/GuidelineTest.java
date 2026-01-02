package org.example.mcpguidelines.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GuidelineTest {

    @Test
    @DisplayName("should create guideline with all fields")
    void shouldCreateGuidelineWithAllFields() {
        Instant now = Instant.now();
        Guideline guideline = new Guideline(
                "test-id",
                "Test Title",
                "architecture",
                "Test content",
                List.of("tag1", "tag2"),
                "local",
                now
        );

        assertThat(guideline.id()).isEqualTo("test-id");
        assertThat(guideline.title()).isEqualTo("Test Title");
        assertThat(guideline.category()).isEqualTo("architecture");
        assertThat(guideline.content()).isEqualTo("Test content");
        assertThat(guideline.tags()).containsExactly("tag1", "tag2");
        assertThat(guideline.source()).isEqualTo("local");
        assertThat(guideline.lastModified()).isEqualTo(now);
    }

    @Test
    @DisplayName("should generate correct URI format")
    void shouldGenerateCorrectUri() {
        Guideline guideline = new Guideline(
                "my-guideline",
                "Title",
                "linting",
                "Content",
                List.of(),
                "local",
                Instant.now()
        );

        assertThat(guideline.uri()).isEqualTo("guidelines://linting/my-guideline");
    }

    @Test
    @DisplayName("should handle empty tags list")
    void shouldHandleEmptyTags() {
        Guideline guideline = new Guideline(
                "id",
                "Title",
                "general",
                "Content",
                List.of(),
                "confluence",
                Instant.now()
        );

        assertThat(guideline.tags()).isEmpty();
    }
}
