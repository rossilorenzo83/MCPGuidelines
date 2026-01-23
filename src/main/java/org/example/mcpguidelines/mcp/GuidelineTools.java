package org.example.mcpguidelines.mcp;

import org.example.mcpguidelines.model.Guideline;
import org.example.mcpguidelines.provider.GuidelineProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * MCP Tools for querying and validating against coding guidelines.
 * These tools enable AI assistants to actively check compliance rather than
 * just passively reading guideline documents.
 */
@Service
public class GuidelineTools {

    private final List<GuidelineProvider> providers;

    // Banned dependencies extracted from components guideline
    private static final Map<String, String> BANNED_DEPENDENCIES = Map.of(
            "lombok", "Use Java records and IDE generation instead",
            "axios", "Use native fetch with TanStack Query instead",
            "moment", "Use date-fns or Luxon instead (Moment.js is deprecated)",
            "redux", "Use React Hooks + Context instead",
            "vite", "Use Webpack 5 for Module Federation support",
            "parcel", "Use Webpack 5 for Module Federation support",
            "commons-lang", "Use Java 17+ built-ins instead",
            "commons-collections", "Use Java 17+ built-ins instead"
    );

    // Recommended libraries by purpose
    private static final Map<String, String> LIBRARY_RECOMMENDATIONS = Map.ofEntries(
            Map.entry("http client", "Use Spring WebFlux WebClient for reactive HTTP calls"),
            Map.entry("http", "Use Spring WebFlux WebClient for reactive HTTP calls"),
            Map.entry("rest client", "Use Spring WebFlux WebClient for reactive HTTP calls"),
            Map.entry("database", "Use Spring Data JPA with repository pattern"),
            Map.entry("jpa", "Use Spring Data JPA with repository pattern"),
            Map.entry("orm", "Use Spring Data JPA with repository pattern"),
            Map.entry("testing", "Use JUnit 5 + AssertJ + Testcontainers + WireMock"),
            Map.entry("test", "Use JUnit 5 + AssertJ + Testcontainers + WireMock"),
            Map.entry("mocking", "Use Mockito for unit tests, WireMock for HTTP mocking"),
            Map.entry("mock", "Use Mockito for unit tests, WireMock for HTTP mocking"),
            Map.entry("ui", "Use React 18+ with Material UI (MUI) v5+"),
            Map.entry("frontend", "Use React 18+ with Material UI (MUI) v5+"),
            Map.entry("component library", "Use Material UI (MUI) v5+"),
            Map.entry("state management", "Use React Hooks (useState, useReducer, useContext)"),
            Map.entry("state", "Use React Hooks (useState, useReducer, useContext)"),
            Map.entry("data fetching", "Use TanStack Query (React Query)"),
            Map.entry("fetch", "Use TanStack Query (React Query) with native fetch"),
            Map.entry("bundler", "Use Webpack 5 (required for Module Federation)"),
            Map.entry("build", "Use Webpack 5 (required for Module Federation)"),
            Map.entry("date", "Use date-fns or Luxon"),
            Map.entry("time", "Use date-fns or Luxon"),
            Map.entry("logging", "Use SLF4J with Logback (Spring Boot default)"),
            Map.entry("metrics", "Use Micrometer with Spring Boot Actuator"),
            Map.entry("tracing", "Use OpenTelemetry for distributed tracing"),
            Map.entry("security", "Use Spring Security"),
            Map.entry("auth", "Use Spring Security"),
            Map.entry("validation", "Use Jakarta Bean Validation (Hibernate Validator)")
    );

    // Hexagonal architecture layer patterns
    private static final Map<String, Pattern> LAYER_PATTERNS = Map.of(
            "domain.model", Pattern.compile(".*\\.domain\\.model$"),
            "domain.port.in", Pattern.compile(".*\\.domain\\.port\\.in$"),
            "domain.port.out", Pattern.compile(".*\\.domain\\.port\\.out$"),
            "domain.service", Pattern.compile(".*\\.domain\\.service$"),
            "adapter.in.web", Pattern.compile(".*\\.adapter\\.in\\.web$"),
            "adapter.in.messaging", Pattern.compile(".*\\.adapter\\.in\\.messaging$"),
            "adapter.out.persistence", Pattern.compile(".*\\.adapter\\.out\\.persistence$"),
            "adapter.out.client", Pattern.compile(".*\\.adapter\\.out\\.client$"),
            "config", Pattern.compile(".*\\.config$")
    );

    public GuidelineTools(List<GuidelineProvider> providers) {
        this.providers = providers;
    }

    @Tool(description = "Validate if dependencies/libraries are allowed by company guidelines. " +
            "Returns violations with explanations and recommended alternatives. " +
            "Use this BEFORE adding any new dependency to a project.")
    public ValidationResult validateDependencies(
            @ToolParam(description = "List of dependency names to validate (e.g., 'lombok', 'axios', 'moment')")
            List<String> dependencies) {

        List<Violation> violations = new ArrayList<>();
        List<String> approved = new ArrayList<>();

        for (String dep : dependencies) {
            String normalizedDep = dep.toLowerCase().trim();
            String reason = BANNED_DEPENDENCIES.get(normalizedDep);
            if (reason != null) {
                violations.add(new Violation(dep, reason));
            } else {
                approved.add(dep);
            }
        }

        return new ValidationResult(
                violations.isEmpty(),
                violations,
                approved,
                violations.isEmpty()
                    ? "All dependencies are compliant with guidelines."
                    : violations.size() + " dependency violation(s) found."
        );
    }

    @Tool(description = "Suggest the recommended library or technology for a given purpose. " +
            "Returns the company-approved library with rationale. " +
            "Use this when deciding which library to use for a specific task.")
    public LibrarySuggestion suggestLibrary(
            @ToolParam(description = "The purpose or use case (e.g., 'http client', 'testing', 'state management', 'date handling')")
            String purpose) {

        String normalizedPurpose = purpose.toLowerCase().trim();

        // Try exact match first
        String recommendation = LIBRARY_RECOMMENDATIONS.get(normalizedPurpose);

        // Try partial match if no exact match
        if (recommendation == null) {
            for (Map.Entry<String, String> entry : LIBRARY_RECOMMENDATIONS.entrySet()) {
                if (normalizedPurpose.contains(entry.getKey()) || entry.getKey().contains(normalizedPurpose)) {
                    recommendation = entry.getValue();
                    break;
                }
            }
        }

        if (recommendation != null) {
            return new LibrarySuggestion(purpose, recommendation, true,
                    "See guidelines://components/recommended-libraries for full details.");
        } else {
            return new LibrarySuggestion(purpose, null, false,
                    "No specific recommendation found. Check guidelines://components/recommended-libraries " +
                    "or consult the architecture team.");
        }
    }

    @Tool(description = "Get quick reference rules relevant to a specific task or context. " +
            "Returns a concise list of the most important rules to follow. " +
            "Use this before starting any coding task to get relevant guidelines.")
    public QuickRules getQuickRules(
            @ToolParam(description = "The task or context (e.g., 'creating a repository', 'writing tests', " +
                    "'adding a REST endpoint', 'creating a new service')")
            String context) {

        String normalizedContext = context.toLowerCase();
        List<String> rules = new ArrayList<>();
        List<String> relevantGuidelines = new ArrayList<>();

        // Architecture rules
        if (containsAny(normalizedContext, "service", "repository", "controller", "adapter", "class", "component", "new")) {
            rules.add("Follow Hexagonal Architecture: domain has zero framework dependencies");
            rules.add("Use package structure: domain/{model,port/in,port/out,service}, adapter/{in/web,out/persistence}, config");
            rules.add("Domain layer must not import from adapter layer");
            rules.add("Use dependency injection to wire ports to adapters");
            relevantGuidelines.add("guidelines://architecture/hexagonal-architecture");
        }

        // Testing rules
        if (containsAny(normalizedContext, "test", "testing", "tdd", "unit", "integration")) {
            rules.add("Test behavior, not implementation - tests should survive refactoring");
            rules.add("Prefer integration tests over excessive mocking (Test Trophy approach)");
            rules.add("Use Testcontainers for database integration tests");
            rules.add("Use WireMock for HTTP service mocking");
            rules.add("Coverage target: 70-80% for business logic, 100% for critical paths");
            relevantGuidelines.add("guidelines://testing/test-strategy");
        }

        // REST/Web rules
        if (containsAny(normalizedContext, "rest", "endpoint", "controller", "api", "web")) {
            rules.add("Controllers are PRIMARY ADAPTERS - place in adapter/in/web package");
            rules.add("Controllers should only call inbound ports (use cases), never domain services directly");
            rules.add("Use Spring WebFlux WebClient for outbound HTTP calls");
            relevantGuidelines.add("guidelines://architecture/hexagonal-architecture");
        }

        // Repository/Persistence rules
        if (containsAny(normalizedContext, "repository", "database", "persistence", "jpa", "entity")) {
            rules.add("Repositories are SECONDARY ADAPTERS - place in adapter/out/persistence package");
            rules.add("Define repository interface as outbound port in domain/port/out");
            rules.add("Use Spring Data JPA for implementation");
            rules.add("Each SCS owns its own database - never share tables across SCS");
            relevantGuidelines.add("guidelines://architecture/hexagonal-architecture");
        }

        // Dependency rules
        if (containsAny(normalizedContext, "dependency", "library", "maven", "npm", "import", "add")) {
            rules.add("BANNED: Lombok (use records), Axios (use fetch), Moment.js (use date-fns)");
            rules.add("BANNED: Redux (use React Hooks), Vite/Parcel (use Webpack 5)");
            rules.add("Use Spring Boot BOM for backend dependency management");
            relevantGuidelines.add("guidelines://components/recommended-libraries");
        }

        // Code style rules
        if (containsAny(normalizedContext, "style", "format", "naming", "code")) {
            rules.add("Max 120 characters per line");
            rules.add("Use 4 spaces for indentation (not tabs)");
            rules.add("No wildcard imports");
            rules.add("Classes: PascalCase, Methods: camelCase, Constants: SCREAMING_SNAKE");
            relevantGuidelines.add("guidelines://linting/java-code-style");
        }

        // SCS/Microservice rules
        if (containsAny(normalizedContext, "scs", "microservice", "microfrontend", "module", "deploy")) {
            rules.add("Each SCS must be independently deployable");
            rules.add("No synchronous calls to other SCS in request/response cycle");
            rules.add("Use async messaging (events) for cross-SCS communication");
            rules.add("Use Webpack Module Federation for microfrontend integration");
            rules.add("Include .sq/manifest.yml with SCS metadata");
            relevantGuidelines.add("guidelines://architecture/hexagonal-architecture");
            relevantGuidelines.add("guidelines://metadata/repository-standards");
        }

        if (rules.isEmpty()) {
            rules.add("No specific rules matched. Consider checking:");
            rules.add("- guidelines://architecture/hexagonal-architecture for structure");
            rules.add("- guidelines://testing/test-strategy for testing approach");
            rules.add("- guidelines://components/recommended-libraries for dependencies");
        }

        return new QuickRules(context, rules, relevantGuidelines.stream().distinct().toList());
    }

    @Tool(description = "Validate if a Java package name follows Hexagonal Architecture conventions. " +
            "Returns whether the package is valid and which architectural layer it belongs to. " +
            "Use this when creating new packages or classes.")
    public PackageValidation validatePackageStructure(
            @ToolParam(description = "The full Java package name (e.g., 'com.example.order.domain.model', " +
                    "'com.example.order.adapter.in.web')")
            String packageName) {

        String matchedLayer = null;
        for (Map.Entry<String, Pattern> entry : LAYER_PATTERNS.entrySet()) {
            if (entry.getValue().matcher(packageName).matches()) {
                matchedLayer = entry.getKey();
                break;
            }
        }

        if (matchedLayer != null) {
            String guidance = getLayerGuidance(matchedLayer);
            return new PackageValidation(packageName, true, matchedLayer, guidance);
        }

        // Check for common violations
        String violation = detectPackageViolation(packageName);
        if (violation != null) {
            return new PackageValidation(packageName, false, null, violation);
        }

        return new PackageValidation(packageName, false, null,
                "Package does not match standard Hexagonal Architecture layers. " +
                "Expected patterns: domain/{model,port/in,port/out,service}, " +
                "adapter/{in/web,in/messaging,out/persistence,out/client}, config");
    }

    @Tool(description = "Search guidelines by keyword or tag. Returns matching guidelines with summaries. " +
            "Use this to find relevant guidelines on a specific topic.")
    public SearchResult searchGuidelines(
            @ToolParam(description = "Search keyword or tag (e.g., 'testing', 'hexagonal', 'react', 'spring')")
            String query) {

        String normalizedQuery = query.toLowerCase().trim();
        List<GuidelineMatch> matches = new ArrayList<>();

        for (GuidelineProvider provider : providers) {
            for (Guideline guideline : provider.getAllGuidelines()) {
                int score = calculateMatchScore(guideline, normalizedQuery);
                if (score > 0) {
                    matches.add(new GuidelineMatch(
                            guideline.uri(),
                            guideline.title(),
                            guideline.category(),
                            guideline.tags(),
                            score
                    ));
                }
            }
        }

        matches.sort((a, b) -> Integer.compare(b.score(), a.score()));

        return new SearchResult(query, matches,
                matches.isEmpty()
                    ? "No guidelines found matching '" + query + "'"
                    : "Found " + matches.size() + " matching guideline(s)");
    }

    // Helper methods

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String getLayerGuidance(String layer) {
        return switch (layer) {
            case "domain.model" -> "Entities, Value Objects, Aggregates. No framework annotations. Pure Java.";
            case "domain.port.in" -> "Inbound ports (use cases). Interfaces that define what the application can do.";
            case "domain.port.out" -> "Outbound ports. Interfaces for external dependencies (repositories, gateways).";
            case "domain.service" -> "Domain services implementing use cases. Call outbound ports, never adapters directly.";
            case "adapter.in.web" -> "REST controllers, GraphQL resolvers. Call inbound ports only.";
            case "adapter.in.messaging" -> "Message listeners (Kafka, RabbitMQ). Call inbound ports only.";
            case "adapter.out.persistence" -> "JPA repositories, database adapters. Implement outbound ports.";
            case "adapter.out.client" -> "HTTP clients, external API adapters. Implement outbound ports.";
            case "config" -> "Spring configuration classes. Wires ports to adapters via dependency injection.";
            default -> "Valid hexagonal architecture layer.";
        };
    }

    private String detectPackageViolation(String packageName) {
        if (packageName.contains(".service.") && !packageName.contains(".domain.service")) {
            return "Service classes should be in 'domain.service' package, not a top-level 'service' package.";
        }
        if (packageName.contains(".repository.") && !packageName.contains(".adapter.out.persistence")) {
            return "Repository implementations should be in 'adapter.out.persistence' package.";
        }
        if (packageName.contains(".controller.") && !packageName.contains(".adapter.in.web")) {
            return "Controllers should be in 'adapter.in.web' package, not a top-level 'controller' package.";
        }
        if (packageName.contains(".util.") || packageName.contains(".utils.")) {
            return "Avoid generic 'util' packages. Place utilities in the layer that uses them or in domain if shared.";
        }
        return null;
    }

    private int calculateMatchScore(Guideline guideline, String query) {
        int score = 0;

        if (guideline.title().toLowerCase().contains(query)) score += 10;
        if (guideline.category().toLowerCase().contains(query)) score += 5;
        for (String tag : guideline.tags()) {
            if (tag.toLowerCase().contains(query) || query.contains(tag.toLowerCase())) {
                score += 3;
            }
        }
        if (guideline.content().toLowerCase().contains(query)) score += 1;

        return score;
    }

    // Result record types

    public record ValidationResult(
            boolean valid,
            List<Violation> violations,
            List<String> approved,
            String message
    ) {}

    public record Violation(String dependency, String reason) {}

    public record LibrarySuggestion(
            String purpose,
            String recommendation,
            boolean found,
            String note
    ) {}

    public record QuickRules(
            String context,
            List<String> rules,
            List<String> relevantGuidelines
    ) {}

    public record PackageValidation(
            String packageName,
            boolean valid,
            String layer,
            String guidance
    ) {}

    public record SearchResult(
            String query,
            List<GuidelineMatch> matches,
            String message
    ) {}

    public record GuidelineMatch(
            String uri,
            String title,
            String category,
            List<String> tags,
            int score
    ) {}
}
