package org.example.mcpguidelines.config;

import org.example.mcpguidelines.mcp.GuidelineTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GuidelinesProperties.class)
public class McpResourceConfig {

    /**
     * Exposes GuidelineTools methods annotated with @Tool to the MCP server.
     * This enables AI assistants to call validateDependencies, suggestLibrary,
     * getQuickRules, validatePackageStructure, and searchGuidelines.
     */
    @Bean
    public ToolCallbackProvider guidelineToolProvider(GuidelineTools guidelineTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(guidelineTools)
                .build();
    }
}
