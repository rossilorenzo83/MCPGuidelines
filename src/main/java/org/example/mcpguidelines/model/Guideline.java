package org.example.mcpguidelines.model;

import java.time.Instant;
import java.util.List;

public record Guideline(
        String id,
        String title,
        String category,
        String content,
        List<String> tags,
        String source,
        Instant lastModified
) {
    public String uri() {
        return "guidelines://" + category + "/" + id;
    }
}
