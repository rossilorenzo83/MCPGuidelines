package org.example.mcpguidelines;

import org.example.mcpguidelines.config.GuidelinesProperties;
import org.example.mcpguidelines.provider.LocalMarkdownProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class McpGuidelinesApplicationTest {

    @Autowired
    private GuidelinesProperties properties;

    @Autowired
    private LocalMarkdownProvider localMarkdownProvider;

    @Test
    @DisplayName("should load application context")
    void contextLoads() {
        assertThat(properties).isNotNull();
        assertThat(localMarkdownProvider).isNotNull();
    }

    @Test
    @DisplayName("should load local guidelines properties")
    void shouldLoadLocalGuidelinesProperties() {
        assertThat(properties.local()).isNotNull();
        assertThat(properties.local().enabled()).isTrue();
    }

    @Test
    @DisplayName("should disable confluence by default in test")
    void shouldDisableConfluenceInTest() {
        assertThat(properties.confluence()).isNotNull();
        assertThat(properties.confluence().enabled()).isFalse();
    }

    @Test
    @DisplayName("should load guidelines from test resources")
    void shouldLoadGuidelinesFromTestResources() {
        var guidelines = localMarkdownProvider.getAllGuidelines();

        assertThat(guidelines).isNotEmpty();
    }
}
