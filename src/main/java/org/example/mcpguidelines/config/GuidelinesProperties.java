package org.example.mcpguidelines.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "guidelines")
public record GuidelinesProperties(
        LocalProperties local,
        ConfluenceProperties confluence
) {
    public record LocalProperties(
            boolean enabled,
            String basePath
    ) {
        public LocalProperties {
            if (basePath == null) {
                basePath = "classpath:guidelines";
            }
        }
    }

    public record ConfluenceProperties(
            boolean enabled,
            String baseUrl,
            String spaceKey,
            String username,
            String apiToken,
            String parentPageId
    ) {}
}
