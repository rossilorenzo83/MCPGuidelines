package org.example.mcpguidelines.mcp;

import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.spec.McpSchema;
import org.example.mcpguidelines.model.Guideline;
import org.example.mcpguidelines.provider.GuidelineProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Configuration
public class GuidelineResources {

    private static final Logger log = LoggerFactory.getLogger(GuidelineResources.class);

    private final List<GuidelineProvider> providers;

    public GuidelineResources(List<GuidelineProvider> providers) {
        this.providers = providers;
    }

    @Bean
    public List<McpServerFeatures.SyncResourceRegistration> guidelineResourceRegistrations() {
        List<McpServerFeatures.SyncResourceRegistration> registrations = new ArrayList<>();

        // Register guidelines://list resource
        registrations.add(new McpServerFeatures.SyncResourceRegistration(
                new McpSchema.Resource(
                        "guidelines://list",
                        "Guidelines List",
                        "List of all available coding guidelines",
                        "application/json",
                        null
                ),
                request -> {
                    String json = listGuidelines();
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                    "guidelines://list",
                                    "application/json",
                                    json
                            ))
                    );
                }
        ));

        // Register guidelines://categories resource
        registrations.add(new McpServerFeatures.SyncResourceRegistration(
                new McpSchema.Resource(
                        "guidelines://categories",
                        "Categories",
                        "List of all guideline categories",
                        "application/json",
                        null
                ),
                request -> {
                    String json = listCategories();
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                    "guidelines://categories",
                                    "application/json",
                                    json
                            ))
                    );
                }
        ));

        // Register individual guideline resources dynamically
        for (GuidelineProvider provider : providers) {
            for (Guideline guideline : provider.getAllGuidelines()) {
                registrations.add(createGuidelineResource(guideline));
            }
        }

        log.info("Registered {} MCP resource(s)", registrations.size());
        return registrations;
    }

    private McpServerFeatures.SyncResourceRegistration createGuidelineResource(Guideline guideline) {
        return new McpServerFeatures.SyncResourceRegistration(
                new McpSchema.Resource(
                        guideline.uri(),
                        guideline.title(),
                        "Guideline: " + guideline.title(),
                        "text/markdown",
                        null
                ),
                request -> {
                    String content = formatGuidelineContent(guideline);
                    return new McpSchema.ReadResourceResult(
                            List.of(new McpSchema.TextResourceContents(
                                    guideline.uri(),
                                    "text/markdown",
                                    content
                            ))
                    );
                }
        );
    }

    private String listGuidelines() {
        List<Guideline> allGuidelines = providers.stream()
                .flatMap(p -> p.getAllGuidelines().stream())
                .toList();

        return allGuidelines.stream()
                .map(g -> String.format(
                        "{\"uri\":\"%s\",\"title\":\"%s\",\"category\":\"%s\",\"source\":\"%s\",\"tags\":%s}",
                        g.uri(),
                        escapeJson(g.title()),
                        g.category(),
                        g.source(),
                        g.tags().stream()
                                .map(t -> "\"" + escapeJson(t) + "\"")
                                .collect(Collectors.joining(",", "[", "]"))
                ))
                .collect(Collectors.joining(",", "[", "]"));
    }

    private String listCategories() {
        List<String> categories = providers.stream()
                .flatMap(p -> p.getCategories().stream())
                .distinct()
                .sorted()
                .toList();

        return categories.stream()
                .map(c -> "\"" + c + "\"")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private String formatGuidelineContent(Guideline g) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(g.title()).append("\n\n");
        sb.append("**Category:** ").append(g.category()).append("\n");
        sb.append("**Source:** ").append(g.source()).append("\n");
        if (!g.tags().isEmpty()) {
            sb.append("**Tags:** ").append(String.join(", ", g.tags())).append("\n");
        }
        sb.append("**Last Modified:** ").append(g.lastModified()).append("\n\n");
        sb.append("---\n\n");
        sb.append(g.content());
        return sb.toString();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
