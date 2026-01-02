package org.example.mcpguidelines.provider;

import org.example.mcpguidelines.config.GuidelinesProperties;
import org.example.mcpguidelines.model.Guideline;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class LocalMarkdownProviderTest {

    private LocalMarkdownProvider provider;

    @BeforeEach
    void setUp() {
        var localProps = new GuidelinesProperties.LocalProperties(true, "classpath:test-guidelines");
        var properties = new GuidelinesProperties(localProps, null);
        provider = new LocalMarkdownProvider(properties);
    }

    @Nested
    @DisplayName("getAllGuidelines")
    class GetAllGuidelines {

        @Test
        @DisplayName("should load all markdown files from configured path")
        void shouldLoadAllMarkdownFiles() {
            List<Guideline> guidelines = provider.getAllGuidelines();

            assertThat(guidelines).isNotEmpty();
            assertThat(guidelines).hasSizeGreaterThanOrEqualTo(2);
        }

        @Test
        @DisplayName("should parse front matter correctly")
        void shouldParseFrontMatter() {
            List<Guideline> guidelines = provider.getAllGuidelines();

            Optional<Guideline> testGuideline = guidelines.stream()
                    .filter(g -> g.id().equals("test-guideline"))
                    .findFirst();

            assertThat(testGuideline).isPresent();
            assertThat(testGuideline.get().title()).isEqualTo("Test Guideline");
            assertThat(testGuideline.get().category()).isEqualTo("architecture");
            assertThat(testGuideline.get().tags()).contains("test", "sample");
        }

        @Test
        @DisplayName("should set source as local")
        void shouldSetSourceAsLocal() {
            List<Guideline> guidelines = provider.getAllGuidelines();

            assertThat(guidelines).allMatch(g -> g.source().equals("local"));
        }
    }

    @Nested
    @DisplayName("getGuideline")
    class GetGuideline {

        @Test
        @DisplayName("should return guideline when found")
        void shouldReturnGuidelineWhenFound() {
            Optional<Guideline> result = provider.getGuideline("architecture", "test-guideline");

            assertThat(result).isPresent();
            assertThat(result.get().title()).isEqualTo("Test Guideline");
        }

        @Test
        @DisplayName("should return empty when not found")
        void shouldReturnEmptyWhenNotFound() {
            Optional<Guideline> result = provider.getGuideline("nonexistent", "missing");

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getCategories")
    class GetCategories {

        @Test
        @DisplayName("should return distinct sorted categories")
        void shouldReturnDistinctSortedCategories() {
            List<String> categories = provider.getCategories();

            assertThat(categories).isNotEmpty();
            assertThat(categories).contains("architecture");
            assertThat(categories).isSorted();
        }
    }

    @Nested
    @DisplayName("getSourceName")
    class GetSourceName {

        @Test
        @DisplayName("should return local as source name")
        void shouldReturnLocalAsSourceName() {
            assertThat(provider.getSourceName()).isEqualTo("local");
        }
    }

    @Nested
    @DisplayName("Guideline URI")
    class GuidelineUri {

        @Test
        @DisplayName("should generate correct URI format")
        void shouldGenerateCorrectUriFormat() {
            Optional<Guideline> guideline = provider.getGuideline("architecture", "test-guideline");

            assertThat(guideline).isPresent();
            assertThat(guideline.get().uri()).isEqualTo("guidelines://architecture/test-guideline");
        }
    }

    @Nested
    @DisplayName("Disabled provider")
    class DisabledProvider {

        @Test
        @DisplayName("should not load guidelines when disabled")
        void shouldNotLoadGuidelinesWhenDisabled() {
            var localProps = new GuidelinesProperties.LocalProperties(false, "classpath:test-guidelines");
            var properties = new GuidelinesProperties(localProps, null);
            var disabledProvider = new LocalMarkdownProvider(properties);

            assertThat(disabledProvider.getAllGuidelines()).isEmpty();
        }
    }
}
