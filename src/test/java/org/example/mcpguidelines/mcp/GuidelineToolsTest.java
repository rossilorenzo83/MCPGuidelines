package org.example.mcpguidelines.mcp;

import org.example.mcpguidelines.model.Guideline;
import org.example.mcpguidelines.provider.GuidelineProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GuidelineToolsTest {

    @Mock
    private GuidelineProvider mockProvider;

    private GuidelineTools tools;

    @BeforeEach
    void setUp() {
        tools = new GuidelineTools(List.of(mockProvider));
    }

    @Nested
    @DisplayName("validateDependencies")
    class ValidateDependencies {

        @Test
        @DisplayName("should reject lombok as banned dependency")
        void shouldRejectLombok() {
            var result = tools.validateDependencies(List.of("lombok"));

            assertThat(result.valid()).isFalse();
            assertThat(result.violations()).hasSize(1);
            assertThat(result.violations().get(0).dependency()).isEqualTo("lombok");
            assertThat(result.violations().get(0).reason()).contains("records");
        }

        @Test
        @DisplayName("should reject axios as banned dependency")
        void shouldRejectAxios() {
            var result = tools.validateDependencies(List.of("axios"));

            assertThat(result.valid()).isFalse();
            assertThat(result.violations()).hasSize(1);
            assertThat(result.violations().get(0).dependency()).isEqualTo("axios");
            assertThat(result.violations().get(0).reason()).contains("fetch");
        }

        @Test
        @DisplayName("should reject moment.js as deprecated")
        void shouldRejectMoment() {
            var result = tools.validateDependencies(List.of("moment"));

            assertThat(result.valid()).isFalse();
            assertThat(result.violations().get(0).reason()).contains("date-fns");
        }

        @Test
        @DisplayName("should reject redux in favor of React Hooks")
        void shouldRejectRedux() {
            var result = tools.validateDependencies(List.of("redux"));

            assertThat(result.valid()).isFalse();
            assertThat(result.violations().get(0).reason()).contains("React Hooks");
        }

        @Test
        @DisplayName("should reject vite in favor of Webpack 5")
        void shouldRejectVite() {
            var result = tools.validateDependencies(List.of("vite"));

            assertThat(result.valid()).isFalse();
            assertThat(result.violations().get(0).reason()).contains("Webpack 5");
        }

        @Test
        @DisplayName("should approve valid dependencies")
        void shouldApproveValidDependencies() {
            var result = tools.validateDependencies(List.of("spring-boot", "junit", "assertj"));

            assertThat(result.valid()).isTrue();
            assertThat(result.violations()).isEmpty();
            assertThat(result.approved()).containsExactly("spring-boot", "junit", "assertj");
        }

        @Test
        @DisplayName("should handle mixed valid and invalid dependencies")
        void shouldHandleMixedDependencies() {
            var result = tools.validateDependencies(List.of("spring-boot", "lombok", "junit", "axios"));

            assertThat(result.valid()).isFalse();
            assertThat(result.violations()).hasSize(2);
            assertThat(result.approved()).containsExactly("spring-boot", "junit");
        }

        @Test
        @DisplayName("should be case insensitive")
        void shouldBeCaseInsensitive() {
            var result = tools.validateDependencies(List.of("LOMBOK", "Axios"));

            assertThat(result.valid()).isFalse();
            assertThat(result.violations()).hasSize(2);
        }

        @Test
        @DisplayName("should handle empty list")
        void shouldHandleEmptyList() {
            var result = tools.validateDependencies(List.of());

            assertThat(result.valid()).isTrue();
            assertThat(result.violations()).isEmpty();
            assertThat(result.approved()).isEmpty();
        }
    }

    @Nested
    @DisplayName("suggestLibrary")
    class SuggestLibrary {

        @Test
        @DisplayName("should suggest WebClient for http client")
        void shouldSuggestWebClientForHttp() {
            var result = tools.suggestLibrary("http client");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("WebClient");
        }

        @Test
        @DisplayName("should suggest Spring Data JPA for database")
        void shouldSuggestJpaForDatabase() {
            var result = tools.suggestLibrary("database");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("Spring Data JPA");
        }

        @Test
        @DisplayName("should suggest JUnit 5 and Testcontainers for testing")
        void shouldSuggestTestingTools() {
            var result = tools.suggestLibrary("testing");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("JUnit 5");
            assertThat(result.recommendation()).contains("Testcontainers");
        }

        @Test
        @DisplayName("should suggest React Hooks for state management")
        void shouldSuggestReactHooksForState() {
            var result = tools.suggestLibrary("state management");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("React Hooks");
        }

        @Test
        @DisplayName("should suggest MUI for UI components")
        void shouldSuggestMuiForUi() {
            var result = tools.suggestLibrary("ui");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("Material UI");
        }

        @Test
        @DisplayName("should suggest Webpack 5 for bundler")
        void shouldSuggestWebpackForBundler() {
            var result = tools.suggestLibrary("bundler");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("Webpack 5");
        }

        @Test
        @DisplayName("should suggest date-fns for date handling")
        void shouldSuggestDateFnsForDates() {
            var result = tools.suggestLibrary("date");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("date-fns");
        }

        @Test
        @DisplayName("should handle partial matches")
        void shouldHandlePartialMatches() {
            var result = tools.suggestLibrary("http");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("WebClient");
        }

        @Test
        @DisplayName("should be case insensitive")
        void shouldBeCaseInsensitive() {
            var result = tools.suggestLibrary("HTTP CLIENT");

            assertThat(result.found()).isTrue();
            assertThat(result.recommendation()).contains("WebClient");
        }

        @Test
        @DisplayName("should return not found for unknown purpose")
        void shouldReturnNotFoundForUnknown() {
            var result = tools.suggestLibrary("quantum computing framework");

            assertThat(result.found()).isFalse();
            assertThat(result.recommendation()).isNull();
            assertThat(result.note()).contains("No specific recommendation");
        }
    }

    @Nested
    @DisplayName("getQuickRules")
    class GetQuickRules {

        @Test
        @DisplayName("should return architecture rules for service context")
        void shouldReturnArchitectureRulesForService() {
            var result = tools.getQuickRules("creating a service");

            assertThat(result.rules()).isNotEmpty();
            assertThat(result.rules()).anyMatch(r -> r.contains("Hexagonal Architecture"));
            assertThat(result.relevantGuidelines()).contains("guidelines://architecture/hexagonal-architecture");
        }

        @Test
        @DisplayName("should return testing rules for test context")
        void shouldReturnTestingRulesForTest() {
            var result = tools.getQuickRules("writing tests");

            assertThat(result.rules()).isNotEmpty();
            assertThat(result.rules()).anyMatch(r -> r.contains("behavior"));
            assertThat(result.rules()).anyMatch(r -> r.contains("Testcontainers"));
            assertThat(result.relevantGuidelines()).contains("guidelines://testing/test-strategy");
        }

        @Test
        @DisplayName("should return REST rules for controller context")
        void shouldReturnRestRulesForController() {
            var result = tools.getQuickRules("adding a REST endpoint");

            assertThat(result.rules()).isNotEmpty();
            assertThat(result.rules()).anyMatch(r -> r.contains("PRIMARY ADAPTER") || r.contains("adapter/in/web"));
            assertThat(result.relevantGuidelines()).contains("guidelines://architecture/hexagonal-architecture");
        }

        @Test
        @DisplayName("should return repository rules for persistence context")
        void shouldReturnRepositoryRulesForPersistence() {
            var result = tools.getQuickRules("creating a repository");

            assertThat(result.rules()).isNotEmpty();
            assertThat(result.rules()).anyMatch(r -> r.contains("SECONDARY ADAPTER") || r.contains("adapter/out/persistence"));
        }

        @Test
        @DisplayName("should return dependency rules for adding libraries")
        void shouldReturnDependencyRulesForLibraries() {
            var result = tools.getQuickRules("adding a dependency");

            assertThat(result.rules()).isNotEmpty();
            assertThat(result.rules()).anyMatch(r -> r.contains("BANNED") || r.contains("Lombok"));
            assertThat(result.relevantGuidelines()).contains("guidelines://components/recommended-libraries");
        }

        @Test
        @DisplayName("should return code style rules for formatting context")
        void shouldReturnCodeStyleRules() {
            var result = tools.getQuickRules("code style");

            assertThat(result.rules()).isNotEmpty();
            assertThat(result.rules()).anyMatch(r -> r.contains("120 characters") || r.contains("4 spaces"));
            assertThat(result.relevantGuidelines()).contains("guidelines://linting/java-code-style");
        }

        @Test
        @DisplayName("should return SCS rules for microservice context")
        void shouldReturnScsRulesForMicroservice() {
            var result = tools.getQuickRules("deploying a microservice");

            assertThat(result.rules()).isNotEmpty();
            assertThat(result.rules()).anyMatch(r -> r.contains("independently deployable"));
            assertThat(result.rules()).anyMatch(r -> r.contains("async") || r.contains("synchronous"));
        }

        @Test
        @DisplayName("should combine rules for multiple matching contexts")
        void shouldCombineRulesForMultipleContexts() {
            var result = tools.getQuickRules("creating a new service with tests");

            assertThat(result.rules()).isNotEmpty();
            // Should have both architecture and testing rules
            assertThat(result.rules()).anyMatch(r -> r.contains("Hexagonal"));
            assertThat(result.rules()).anyMatch(r -> r.contains("behavior") || r.contains("Testcontainers"));
        }

        @Test
        @DisplayName("should return generic guidance for unknown context")
        void shouldReturnGenericGuidanceForUnknown() {
            var result = tools.getQuickRules("doing something completely random");

            assertThat(result.rules()).isNotEmpty();
            // Should have fallback suggestions
            assertThat(result.rules()).anyMatch(r -> r.contains("guidelines://"));
        }
    }

    @Nested
    @DisplayName("validatePackageStructure")
    class ValidatePackageStructure {

        @Test
        @DisplayName("should validate domain.model package")
        void shouldValidateDomainModel() {
            var result = tools.validatePackageStructure("com.example.order.domain.model");

            assertThat(result.valid()).isTrue();
            assertThat(result.layer()).isEqualTo("domain.model");
            assertThat(result.guidance()).contains("Entities");
        }

        @Test
        @DisplayName("should validate domain.port.in package")
        void shouldValidateDomainPortIn() {
            var result = tools.validatePackageStructure("com.example.order.domain.port.in");

            assertThat(result.valid()).isTrue();
            assertThat(result.layer()).isEqualTo("domain.port.in");
            assertThat(result.guidance()).contains("Inbound ports");
        }

        @Test
        @DisplayName("should validate domain.port.out package")
        void shouldValidateDomainPortOut() {
            var result = tools.validatePackageStructure("com.example.order.domain.port.out");

            assertThat(result.valid()).isTrue();
            assertThat(result.layer()).isEqualTo("domain.port.out");
            assertThat(result.guidance()).contains("Outbound ports");
        }

        @Test
        @DisplayName("should validate domain.service package")
        void shouldValidateDomainService() {
            var result = tools.validatePackageStructure("com.example.order.domain.service");

            assertThat(result.valid()).isTrue();
            assertThat(result.layer()).isEqualTo("domain.service");
            assertThat(result.guidance()).contains("Domain services");
        }

        @Test
        @DisplayName("should validate adapter.in.web package")
        void shouldValidateAdapterInWeb() {
            var result = tools.validatePackageStructure("com.example.order.adapter.in.web");

            assertThat(result.valid()).isTrue();
            assertThat(result.layer()).isEqualTo("adapter.in.web");
            assertThat(result.guidance()).contains("REST controllers");
        }

        @Test
        @DisplayName("should validate adapter.out.persistence package")
        void shouldValidateAdapterOutPersistence() {
            var result = tools.validatePackageStructure("com.example.order.adapter.out.persistence");

            assertThat(result.valid()).isTrue();
            assertThat(result.layer()).isEqualTo("adapter.out.persistence");
            assertThat(result.guidance()).contains("JPA repositories");
        }

        @Test
        @DisplayName("should validate config package")
        void shouldValidateConfig() {
            var result = tools.validatePackageStructure("com.example.order.config");

            assertThat(result.valid()).isTrue();
            assertThat(result.layer()).isEqualTo("config");
            assertThat(result.guidance()).contains("Spring configuration");
        }

        @Test
        @DisplayName("should reject top-level service package")
        void shouldRejectTopLevelService() {
            var result = tools.validatePackageStructure("com.example.order.service.OrderService");

            assertThat(result.valid()).isFalse();
            assertThat(result.guidance()).contains("domain.service");
        }

        @Test
        @DisplayName("should reject top-level repository package")
        void shouldRejectTopLevelRepository() {
            var result = tools.validatePackageStructure("com.example.order.repository.OrderRepository");

            assertThat(result.valid()).isFalse();
            assertThat(result.guidance()).contains("adapter.out.persistence");
        }

        @Test
        @DisplayName("should reject top-level controller package")
        void shouldRejectTopLevelController() {
            var result = tools.validatePackageStructure("com.example.order.controller.OrderController");

            assertThat(result.valid()).isFalse();
            assertThat(result.guidance()).contains("adapter.in.web");
        }

        @Test
        @DisplayName("should reject util package")
        void shouldRejectUtilPackage() {
            var result = tools.validatePackageStructure("com.example.order.util.StringUtils");

            assertThat(result.valid()).isFalse();
            assertThat(result.guidance()).contains("Avoid");
        }

        @Test
        @DisplayName("should reject non-standard package with helpful message")
        void shouldRejectNonStandardPackage() {
            var result = tools.validatePackageStructure("com.example.order.helpers");

            assertThat(result.valid()).isFalse();
            assertThat(result.guidance()).contains("Expected patterns");
        }
    }

    @Nested
    @DisplayName("searchGuidelines")
    class SearchGuidelines {

        private Guideline testingGuideline;
        private Guideline architectureGuideline;

        @BeforeEach
        void setUpGuidelines() {
            testingGuideline = new Guideline(
                    "test-strategy",
                    "Testing Strategy Guidelines",
                    "testing",
                    "Content about unit tests and integration tests",
                    List.of("testing", "tdd", "junit"),
                    "local",
                    Instant.now()
            );

            architectureGuideline = new Guideline(
                    "hexagonal",
                    "Hexagonal Architecture",
                    "architecture",
                    "Content about ports and adapters",
                    List.of("hexagonal", "clean-architecture", "ddd"),
                    "local",
                    Instant.now()
            );

            when(mockProvider.getAllGuidelines()).thenReturn(
                    List.of(testingGuideline, architectureGuideline)
            );
        }

        @Test
        @DisplayName("should find guideline by title match")
        void shouldFindByTitle() {
            var result = tools.searchGuidelines("Testing Strategy");

            assertThat(result.matches()).isNotEmpty();
            assertThat(result.matches().get(0).title()).contains("Testing");
        }

        @Test
        @DisplayName("should find guideline by category match")
        void shouldFindByCategory() {
            var result = tools.searchGuidelines("testing");

            assertThat(result.matches()).isNotEmpty();
            assertThat(result.matches()).anyMatch(m -> m.category().equals("testing"));
        }

        @Test
        @DisplayName("should find guideline by tag match")
        void shouldFindByTag() {
            var result = tools.searchGuidelines("tdd");

            assertThat(result.matches()).isNotEmpty();
            assertThat(result.matches().get(0).tags()).contains("tdd");
        }

        @Test
        @DisplayName("should find guideline by content match")
        void shouldFindByContent() {
            var result = tools.searchGuidelines("ports and adapters");

            assertThat(result.matches()).isNotEmpty();
            assertThat(result.matches().get(0).title()).contains("Hexagonal");
        }

        @Test
        @DisplayName("should rank results by relevance score")
        void shouldRankByRelevance() {
            var result = tools.searchGuidelines("testing");

            assertThat(result.matches()).hasSizeGreaterThanOrEqualTo(1);
            // Testing guideline should rank higher (matches title, category, and tags)
            assertThat(result.matches().get(0).category()).isEqualTo("testing");
        }

        @Test
        @DisplayName("should return empty for no matches")
        void shouldReturnEmptyForNoMatches() {
            var result = tools.searchGuidelines("quantum physics");

            assertThat(result.matches()).isEmpty();
            assertThat(result.message()).contains("No guidelines found");
        }

        @Test
        @DisplayName("should be case insensitive")
        void shouldBeCaseInsensitive() {
            var result = tools.searchGuidelines("HEXAGONAL");

            assertThat(result.matches()).isNotEmpty();
            assertThat(result.matches().get(0).title()).contains("Hexagonal");
        }

        @Test
        @DisplayName("should include match count in message")
        void shouldIncludeMatchCount() {
            var result = tools.searchGuidelines("architecture");

            assertThat(result.message()).contains("Found");
            assertThat(result.message()).contains("matching");
        }
    }
}
