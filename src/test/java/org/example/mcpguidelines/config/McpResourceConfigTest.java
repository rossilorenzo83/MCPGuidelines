package org.example.mcpguidelines.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class McpResourceConfigTest {

    @Autowired
    private GuidelinesProperties properties;

    @Test
    @DisplayName("should load configuration properties")
    void shouldLoadConfigurationProperties() {
        assertThat(properties).isNotNull();
        assertThat(properties.local()).isNotNull();
    }
}
