package org.example.mcpguidelines.provider;

import org.example.mcpguidelines.config.GuidelinesProperties;
import org.example.mcpguidelines.model.Guideline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ConfluenceProvider implements GuidelineProvider {

    private static final Logger log = LoggerFactory.getLogger(ConfluenceProvider.class);
    private static final Pattern LABEL_CATEGORY_PATTERN = Pattern.compile("guideline-category-(.+)");

    private final GuidelinesProperties properties;
    private final WebClient webClient;
    private final Map<String, Guideline> guidelinesCache = new HashMap<>();

    public ConfluenceProvider(GuidelinesProperties properties, WebClient.Builder webClientBuilder) {
        this.properties = properties;

        if (properties.confluence() != null && properties.confluence().enabled()) {
            this.webClient = webClientBuilder
                    .baseUrl(properties.confluence().baseUrl())
                    .defaultHeaders(headers -> {
                        String auth = properties.confluence().username() + ":" + properties.confluence().apiToken();
                        headers.setBasicAuth(auth);
                    })
                    .build();
            loadGuidelines();
        } else {
            this.webClient = null;
            log.info("Confluence provider is disabled");
        }
    }

    private void loadGuidelines() {
        if (webClient == null) {
            return;
        }

        try {
            String spaceKey = properties.confluence().spaceKey();
            String parentPageId = properties.confluence().parentPageId();

            ConfluenceSearchResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/wiki/rest/api/content")
                            .queryParam("spaceKey", spaceKey)
                            .queryParam("type", "page")
                            .queryParam("expand", "body.storage,metadata.labels,version")
                            .queryParamIfPresent("ancestor", Optional.ofNullable(parentPageId))
                            .queryParam("limit", 100)
                            .build())
                    .retrieve()
                    .bodyToMono(ConfluenceSearchResponse.class)
                    .block();

            if (response != null && response.results() != null) {
                for (ConfluencePage page : response.results()) {
                    Guideline guideline = convertToGuideline(page);
                    guidelinesCache.put(guideline.category() + "/" + guideline.id(), guideline);
                    log.debug("Loaded Confluence guideline: {}", guideline.uri());
                }
            }

            log.info("Loaded {} guidelines from Confluence", guidelinesCache.size());
        } catch (Exception e) {
            log.error("Failed to load guidelines from Confluence", e);
        }
    }

    private Guideline convertToGuideline(ConfluencePage page) {
        String category = "general";
        List<String> tags = new ArrayList<>();

        if (page.metadata() != null && page.metadata().labels() != null) {
            for (ConfluenceLabel label : page.metadata().labels().results()) {
                Matcher matcher = LABEL_CATEGORY_PATTERN.matcher(label.name());
                if (matcher.matches()) {
                    category = matcher.group(1);
                } else {
                    tags.add(label.name());
                }
            }
        }

        String content = page.body() != null && page.body().storage() != null
                ? stripHtml(page.body().storage().value())
                : "";

        Instant lastModified = page.version() != null && page.version().when() != null
                ? Instant.parse(page.version().when())
                : Instant.now();

        return new Guideline(
                page.id(),
                page.title(),
                category,
                content,
                tags,
                "confluence",
                lastModified
        );
    }

    private String stripHtml(String html) {
        return html
                .replaceAll("<[^>]+>", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    @Override
    public String getSourceName() {
        return "confluence";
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

    record ConfluenceSearchResponse(List<ConfluencePage> results) {}

    record ConfluencePage(
            String id,
            String title,
            ConfluenceBody body,
            ConfluenceMetadata metadata,
            ConfluenceVersion version
    ) {}

    record ConfluenceBody(ConfluenceStorage storage) {}

    record ConfluenceStorage(String value) {}

    record ConfluenceMetadata(ConfluenceLabels labels) {}

    record ConfluenceLabels(List<ConfluenceLabel> results) {}

    record ConfluenceLabel(String name) {}

    record ConfluenceVersion(String when) {}
}
