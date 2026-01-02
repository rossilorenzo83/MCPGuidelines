package org.example.mcpguidelines.mcp;

import io.modelcontextprotocol.server.McpServerFeatures;
import org.example.mcpguidelines.model.Guideline;
import org.example.mcpguidelines.provider.GuidelineProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuidelineResourcesTest {

    @Mock
    private GuidelineProvider mockProvider;

    private GuidelineResources resources;
    private Guideline sampleGuideline;

    @BeforeEach
    void setUp() {
        sampleGuideline = new Guideline(
                "test-guideline",
                "Test Guideline Title",
                "architecture",
                "This is test content",
                List.of("java", "spring"),
                "local",
                Instant.parse("2024-01-15T10:00:00Z")
        );
    }

    @Nested
    @DisplayName("guidelineResourceRegistrations")
    class ResourceRegistrations {

        @Test
        @DisplayName("should register list and categories resources plus individual guidelines")
        void shouldRegisterAllResources() {
            when(mockProvider.getAllGuidelines()).thenReturn(List.of(sampleGuideline));

            resources = new GuidelineResources(List.of(mockProvider));
            List<McpServerFeatures.SyncResourceRegistration> registrations =
                    resources.guidelineResourceRegistrations();

            // Should have: list + categories + 1 guideline = 3
            assertThat(registrations).hasSize(3);
        }

        @Test
        @DisplayName("should register guidelines://list resource")
        void shouldRegisterListResource() {
            when(mockProvider.getAllGuidelines()).thenReturn(List.of(sampleGuideline));

            resources = new GuidelineResources(List.of(mockProvider));
            List<McpServerFeatures.SyncResourceRegistration> registrations =
                    resources.guidelineResourceRegistrations();

            boolean hasListResource = registrations.stream()
                    .anyMatch(r -> r.resource().uri().equals("guidelines://list"));
            assertThat(hasListResource).isTrue();
        }

        @Test
        @DisplayName("should register guidelines://categories resource")
        void shouldRegisterCategoriesResource() {
            when(mockProvider.getAllGuidelines()).thenReturn(List.of(sampleGuideline));

            resources = new GuidelineResources(List.of(mockProvider));
            List<McpServerFeatures.SyncResourceRegistration> registrations =
                    resources.guidelineResourceRegistrations();

            boolean hasCategoriesResource = registrations.stream()
                    .anyMatch(r -> r.resource().uri().equals("guidelines://categories"));
            assertThat(hasCategoriesResource).isTrue();
        }

        @Test
        @DisplayName("should register individual guideline resources")
        void shouldRegisterIndividualGuidelineResources() {
            when(mockProvider.getAllGuidelines()).thenReturn(List.of(sampleGuideline));

            resources = new GuidelineResources(List.of(mockProvider));
            List<McpServerFeatures.SyncResourceRegistration> registrations =
                    resources.guidelineResourceRegistrations();

            boolean hasGuidelineResource = registrations.stream()
                    .anyMatch(r -> r.resource().uri().equals("guidelines://architecture/test-guideline"));
            assertThat(hasGuidelineResource).isTrue();
        }

        @Test
        @DisplayName("should handle empty provider list")
        void shouldHandleEmptyProviderList() {
            when(mockProvider.getAllGuidelines()).thenReturn(List.of());

            resources = new GuidelineResources(List.of(mockProvider));
            List<McpServerFeatures.SyncResourceRegistration> registrations =
                    resources.guidelineResourceRegistrations();

            // Should still have list and categories resources
            assertThat(registrations).hasSize(2);
        }
    }
}
