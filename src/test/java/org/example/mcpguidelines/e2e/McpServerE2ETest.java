package org.example.mcpguidelines.e2e;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end tests for the MCP Guidelines Server.
 *
 * These tests spawn the actual MCP server as a subprocess and connect
 * to it using the MCP client SDK to verify guidelines are accessible.
 *
 * Prerequisites:
 * - Run `mvn package -DskipTests` to build the JAR before running these tests
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class McpServerE2ETest {

    private static final Logger log = LoggerFactory.getLogger(McpServerE2ETest.class);

    private static McpSyncClient mcpClient;
    private static StdioClientTransport transport;

    @BeforeAll
    static void startMcpServer() throws Exception {
        log.info("Starting MCP Guidelines Server for E2E tests...");

        // Find Java executable - prefer JAVA_HOME
        String javaHome = System.getenv("JAVA_HOME");
        if (javaHome == null) {
            javaHome = System.getProperty("java.home");
        }

        Path javaPath = Paths.get(javaHome, "bin", "java");
        String javaExe = javaPath.toString();

        // Get absolute path to JAR
        Path projectRoot = Paths.get(System.getProperty("user.dir"));
        Path jarPath = projectRoot.resolve("target/mcp-guidelines-server-1.0-SNAPSHOT.jar");

        log.info("Java executable: {}", javaExe);
        log.info("JAR path: {}", jarPath.toAbsolutePath());

        if (!jarPath.toFile().exists()) {
            throw new IllegalStateException(
                    "JAR not found at " + jarPath.toAbsolutePath() +
                            ". Run 'mvn package -DskipTests' first.");
        }

        // Build server parameters to spawn the MCP server
        ServerParameters serverParams = ServerParameters.builder(javaExe)
                .args(
                        "-jar",
                        jarPath.toAbsolutePath().toString()
                )
                .build();

        // Create STDIO transport
        transport = new StdioClientTransport(serverParams);

        // Create MCP client
        mcpClient = McpClient.sync(transport)
                .clientInfo(new McpSchema.Implementation("e2e-test-client", "1.0.0"))
                .build();

        // Initialize connection - this triggers the MCP handshake
        log.info("Initializing MCP connection...");
        McpSchema.InitializeResult initResult = mcpClient.initialize();

        log.info("Connected to MCP server: {} v{}",
                initResult.serverInfo().name(),
                initResult.serverInfo().version());

        // Verify server capabilities include resources
        assertThat(initResult.capabilities().resources()).isNotNull();
        log.info("Server supports resources: {}", initResult.capabilities().resources());
    }

    @AfterAll
    static void stopMcpServer() {
        if (mcpClient != null) {
            try {
                mcpClient.close();
                log.info("MCP client closed");
            } catch (Exception e) {
                log.warn("Error closing MCP client", e);
            }
        }
        if (transport != null) {
            try {
                transport.close();
                log.info("Transport closed");
            } catch (Exception e) {
                log.warn("Error closing transport", e);
            }
        }
    }

    @Test
    @Order(1)
    @DisplayName("should list all available resources")
    void shouldListAllResources() {
        McpSchema.ListResourcesResult result = mcpClient.listResources();

        assertThat(result.resources()).isNotEmpty();
        log.info("Found {} resources", result.resources().size());

        // Should have at least the list and categories resources
        List<String> uris = result.resources().stream()
                .map(McpSchema.Resource::uri)
                .toList();

        assertThat(uris).contains("guidelines://list");
        assertThat(uris).contains("guidelines://categories");

        // Log all resources
        result.resources().forEach(r ->
                log.info("  Resource: {} - {}", r.uri(), r.name()));
    }

    @Test
    @Order(2)
    @DisplayName("should read guidelines list resource")
    void shouldReadGuidelinesListResource() {
        McpSchema.ReadResourceResult result = mcpClient.readResource(
                new McpSchema.ReadResourceRequest("guidelines://list")
        );

        assertThat(result.contents()).isNotEmpty();

        String content = ((McpSchema.TextResourceContents) result.contents().get(0)).text();
        log.info("Guidelines list content: {}", content);

        // Should be valid JSON array
        assertThat(content).startsWith("[");
        assertThat(content).endsWith("]");

        // Should contain our guidelines
        assertThat(content).contains("hexagonal-architecture");
        assertThat(content).contains("recommended-libraries");
        assertThat(content).contains("repository-standards");
    }

    @Test
    @Order(3)
    @DisplayName("should read categories resource")
    void shouldReadCategoriesResource() {
        McpSchema.ReadResourceResult result = mcpClient.readResource(
                new McpSchema.ReadResourceRequest("guidelines://categories")
        );

        assertThat(result.contents()).isNotEmpty();

        String content = ((McpSchema.TextResourceContents) result.contents().get(0)).text();
        log.info("Categories: {}", content);

        // Should contain our categories
        assertThat(content).contains("architecture");
        assertThat(content).contains("components");
        assertThat(content).contains("metadata");
        assertThat(content).contains("linting");
    }

    @Test
    @Order(4)
    @DisplayName("should read hexagonal architecture guideline")
    void shouldReadHexagonalArchitectureGuideline() {
        McpSchema.ReadResourceResult result = mcpClient.readResource(
                new McpSchema.ReadResourceRequest("guidelines://architecture/hexagonal-architecture")
        );

        assertThat(result.contents()).isNotEmpty();

        String content = ((McpSchema.TextResourceContents) result.contents().get(0)).text();
        log.info("Architecture guideline length: {} chars", content.length());

        // Verify hexagonal architecture content
        assertThat(content).contains("Hexagonal Architecture");
        assertThat(content).contains("Ports");
        assertThat(content).contains("Adapters");

        // Verify SCS content
        assertThat(content).contains("Self-Contained Systems");
        assertThat(content).contains("SCS");

        // Verify Module Federation content
        assertThat(content).contains("Module Federation");
        assertThat(content).contains("Webpack");
    }

    @Test
    @Order(5)
    @DisplayName("should read components guideline with React and MUI recommendations")
    void shouldReadComponentsGuideline() {
        McpSchema.ReadResourceResult result = mcpClient.readResource(
                new McpSchema.ReadResourceRequest("guidelines://components/recommended-libraries")
        );

        assertThat(result.contents()).isNotEmpty();

        String content = ((McpSchema.TextResourceContents) result.contents().get(0)).text();

        // Verify React recommendation
        assertThat(content).contains("React 18");

        // Verify hooks for state management
        assertThat(content).contains("useState");
        assertThat(content).contains("useReducer");
        assertThat(content).contains("useContext");

        // Verify Material UI
        assertThat(content).contains("Material UI");
        assertThat(content).contains("MUI");

        // Verify Webpack requirement
        assertThat(content).contains("Webpack 5");
        assertThat(content).contains("ModuleFederationPlugin");

        // Verify Vite is in avoid list
        assertThat(content).contains("Vite");
        assertThat(content).contains("Avoid");
    }

    @Test
    @Order(6)
    @DisplayName("should read metadata guideline with .sq folder requirement")
    void shouldReadMetadataGuideline() {
        McpSchema.ReadResourceResult result = mcpClient.readResource(
                new McpSchema.ReadResourceRequest("guidelines://metadata/repository-standards")
        );

        assertThat(result.contents()).isNotEmpty();

        String content = ((McpSchema.TextResourceContents) result.contents().get(0)).text();

        // Verify .sq folder requirement
        assertThat(content).contains(".sq");
        assertThat(content).contains("manifest.yml");

        // Verify maintainer format
        assertThat(content).contains("team");
        assertThat(content).contains("@company.com");

        // Verify SCS name requirement
        assertThat(content).contains("scs:");
        assertThat(content).contains("name:");
    }

    @Test
    @Order(7)
    @DisplayName("should read linting guideline")
    void shouldReadLintingGuideline() {
        McpSchema.ReadResourceResult result = mcpClient.readResource(
                new McpSchema.ReadResourceRequest("guidelines://linting/java-code-style")
        );

        assertThat(result.contents()).isNotEmpty();

        String content = ((McpSchema.TextResourceContents) result.contents().get(0)).text();

        // Verify Java code style content
        assertThat(content).contains("Java");
        assertThat(content).containsAnyOf("Checkstyle", "style", "formatting");
    }
}
