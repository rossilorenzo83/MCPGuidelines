package org.example.mcpguidelines.provider;

import org.example.mcpguidelines.config.GuidelinesProperties;
import org.example.mcpguidelines.model.Guideline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class LocalMarkdownProvider implements GuidelineProvider {

    private static final Logger log = LoggerFactory.getLogger(LocalMarkdownProvider.class);
    private static final Pattern FRONT_MATTER_PATTERN = Pattern.compile("^---\\s*\\n(.*?)\\n---\\s*\\n", Pattern.DOTALL);
    private static final Pattern TITLE_PATTERN = Pattern.compile("title:\\s*[\"']?([^\"'\\n]+)[\"']?");
    private static final Pattern TAGS_PATTERN = Pattern.compile("tags:\\s*\\[([^\\]]+)]");
    private static final Pattern CATEGORY_PATTERN = Pattern.compile("category:\\s*[\"']?([^\"'\\n]+)[\"']?");

    private final GuidelinesProperties properties;
    private final PathMatchingResourcePatternResolver resolver;
    private final Map<String, Guideline> guidelinesCache = new HashMap<>();

    public LocalMarkdownProvider(GuidelinesProperties properties) {
        this.properties = properties;
        this.resolver = new PathMatchingResourcePatternResolver();
        loadGuidelines();
    }

    private void loadGuidelines() {
        if (properties.local() == null || !properties.local().enabled()) {
            log.info("Local markdown provider is disabled");
            return;
        }

        try {
            String pattern = properties.local().basePath() + "/**/*.md";
            Resource[] resources = resolver.getResources(pattern);

            for (Resource resource : resources) {
                try {
                    Guideline guideline = parseMarkdownFile(resource);
                    guidelinesCache.put(guideline.category() + "/" + guideline.id(), guideline);
                    log.debug("Loaded guideline: {}", guideline.uri());
                } catch (Exception e) {
                    log.warn("Failed to parse guideline file: {}", resource.getFilename(), e);
                }
            }

            log.info("Loaded {} guidelines from local markdown files", guidelinesCache.size());
        } catch (IOException e) {
            log.error("Failed to load local guidelines", e);
        }
    }

    private Guideline parseMarkdownFile(Resource resource) throws IOException {
        String content = resource.getContentAsString(StandardCharsets.UTF_8);
        String filename = resource.getFilename();
        String id = filename != null ? filename.replace(".md", "") : UUID.randomUUID().toString();

        String title = id;
        String category = "general";
        List<String> tags = new ArrayList<>();
        String body = content;

        Matcher frontMatterMatcher = FRONT_MATTER_PATTERN.matcher(content);
        if (frontMatterMatcher.find()) {
            String frontMatter = frontMatterMatcher.group(1);
            body = content.substring(frontMatterMatcher.end());

            Matcher titleMatcher = TITLE_PATTERN.matcher(frontMatter);
            if (titleMatcher.find()) {
                title = titleMatcher.group(1).trim();
            }

            Matcher categoryMatcher = CATEGORY_PATTERN.matcher(frontMatter);
            if (categoryMatcher.find()) {
                category = categoryMatcher.group(1).trim().toLowerCase();
            }

            Matcher tagsMatcher = TAGS_PATTERN.matcher(frontMatter);
            if (tagsMatcher.find()) {
                String tagsStr = tagsMatcher.group(1);
                tags = Arrays.stream(tagsStr.split(","))
                        .map(String::trim)
                        .map(s -> s.replaceAll("[\"']", ""))
                        .toList();
            }
        }

        return new Guideline(
                id,
                title,
                category,
                body.trim(),
                tags,
                "local",
                Instant.now()
        );
    }

    @Override
    public String getSourceName() {
        return "local";
    }

    @Override
    public List<Guideline> getAllGuidelines() {
        return new ArrayList<>(guidelinesCache.values());
    }

    @Override
    public Optional<Guideline> getGuideline(String category, String id) {
        return Optional.ofNullable(guidelinesCache.get(category + "/" + id));
    }

    @Override
    public List<String> getCategories() {
        return guidelinesCache.values().stream()
                .map(Guideline::category)
                .distinct()
                .sorted()
                .toList();
    }

    public void refresh() {
        guidelinesCache.clear();
        loadGuidelines();
    }
}
