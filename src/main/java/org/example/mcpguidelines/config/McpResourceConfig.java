package org.example.mcpguidelines.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GuidelinesProperties.class)
public class McpResourceConfig {
    // Configuration class for enabling properties
    // MCP resources are now exposed via @McpResource annotations in GuidelineResources
}
