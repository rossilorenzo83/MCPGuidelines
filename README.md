# MCP Guidelines Server

A Model Context Protocol (MCP) server that provides coding guidelines as consumable resources for AI coding assistants. Built with Spring Boot and Spring AI, this server exposes your team's coding standards, architectural patterns, and best practices through the MCP protocol.

## Why Use This?

AI coding assistants work best when they understand your team's conventions. Instead of repeatedly explaining your coding standards, this MCP server makes your guidelines available as resources that AI assistants can read and follow automatically.

**Use cases:**
- Enforce hexagonal architecture patterns
- Share approved library choices
- Distribute code style guidelines
- Centralize repository structure standards
- Sync guidelines from Confluence

## Features

- **Local Markdown Guidelines** - Store guidelines as markdown files with YAML frontmatter
- **Confluence Integration** - Pull guidelines directly from Confluence pages
- **MCP Resources** - Exposes guidelines via the standard MCP protocol
- **Multiple Categories** - Organize guidelines by architecture, components, testing, linting, etc.
- **Docker Support** - Run as a container with your custom guidelines mounted

## Quick Start

### Option 1: Using Docker (Recommended)

```bash
# Pull from GitHub Container Registry
docker pull ghcr.io/nazguul512/mcpguidelines:latest

# Run with default guidelines
docker run ghcr.io/nazguul512/mcpguidelines:latest
```

**Mount your own guidelines:**

```bash
docker run -v /path/to/your/guidelines:/app/guidelines \
  -e GUIDELINES_LOCAL_BASE_PATH=/app/guidelines \
  ghcr.io/nazguul512/mcpguidelines:latest
```

### Option 2: Build from Source

**Prerequisites:** Java 21+, Maven 3.8+

```bash
# Clone the repository
git clone https://github.com/nazguul512/MCPGuidelines.git
cd MCPGuidelines

# Build the JAR
mvn package -DskipTests

# Run the server
java -jar target/mcp-guidelines-server-1.0-SNAPSHOT.jar
```

## Integration with AI Tools

### Claude Code (CLI)

Add to your `~/.claude/claude_desktop_config.json` or project's `.mcp.json`:

```json
{
  "mcpServers": {
    "guidelines": {
      "command": "java",
      "args": ["-jar", "/path/to/mcp-guidelines-server-1.0-SNAPSHOT.jar"]
    }
  }
}
```

**Using Docker:**

```json
{
  "mcpServers": {
    "guidelines": {
      "command": "docker",
      "args": ["run", "-i", "--rm", "ghcr.io/nazguul512/mcpguidelines:latest"]
    }
  }
}
```

### Claude Desktop App

Edit the Claude Desktop configuration file:

- **macOS:** `~/Library/Application Support/Claude/claude_desktop_config.json`
- **Windows:** `%APPDATA%\Claude\claude_desktop_config.json`

```json
{
  "mcpServers": {
    "guidelines": {
      "command": "java",
      "args": ["-jar", "C:\\path\\to\\mcp-guidelines-server-1.0-SNAPSHOT.jar"]
    }
  }
}
```

### Cursor

Add to your `.cursor/mcp.json` in your project root or globally:

```json
{
  "mcpServers": {
    "guidelines": {
      "command": "java",
      "args": ["-jar", "/path/to/mcp-guidelines-server-1.0-SNAPSHOT.jar"]
    }
  }
}
```

### Windsurf (Codeium)

Add to your Windsurf MCP configuration:

```json
{
  "mcpServers": {
    "guidelines": {
      "command": "docker",
      "args": ["run", "-i", "--rm", "ghcr.io/nazguul512/mcpguidelines:latest"]
    }
  }
}
```

### VS Code with Continue Extension

Add to your Continue configuration (`~/.continue/config.json`):

```json
{
  "experimental": {
    "mcpServers": {
      "guidelines": {
        "command": "java",
        "args": ["-jar", "/path/to/mcp-guidelines-server-1.0-SNAPSHOT.jar"]
      }
    }
  }
}
```

### Cline (VS Code Extension)

Add to Cline's MCP settings in VS Code:

```json
{
  "mcpServers": {
    "guidelines": {
      "command": "java",
      "args": ["-jar", "/path/to/mcp-guidelines-server-1.0-SNAPSHOT.jar"]
    }
  }
}
```

### GitHub Copilot (VS Code / IntelliJ)

**VS Code:** Add to your `settings.json`:

```json
{
  "github.copilot.chat.mcp.servers": {
    "guidelines": {
      "command": "java",
      "args": ["-jar", "/path/to/mcp-guidelines-server-1.0-SNAPSHOT.jar"]
    }
  }
}
```

**Using Docker:**

```json
{
  "github.copilot.chat.mcp.servers": {
    "guidelines": {
      "command": "docker",
      "args": ["run", "-i", "--rm", "ghcr.io/nazguul512/mcpguidelines:latest"]
    }
  }
}
```

Once configured, you can ask Copilot Chat to use your guidelines:
- *"What are our architecture guidelines?"*
- *"List all coding guidelines"*

**IntelliJ IDEA / JetBrains IDEs:** Add to your MCP configuration in Settings > Tools > AI Assistant > Model Context Protocol (MCP):

```json
{
  "servers": {
    "guidelines": {
      "command": "java",
      "args": ["-jar", "/path/to/mcp-guidelines-server-1.0-SNAPSHOT.jar"]
    }
  }
}
```

Or using Docker:

```json
{
  "servers": {
    "guidelines": {
      "command": "docker",
      "args": ["run", "-i", "--rm", "ghcr.io/nazguul512/mcpguidelines:latest"]
    }
  }
}
```

### Amazon Q Developer

Configure in your MCP settings:

```json
{
  "mcpServers": {
    "guidelines": {
      "command": "docker",
      "args": ["run", "-i", "--rm", "ghcr.io/nazguul512/mcpguidelines:latest"]
    }
  }
}
```

## MCP Tools

The server exposes these tools that AI assistants can call to actively validate code and get recommendations:

| Tool | Description |
|------|-------------|
| `validateDependencies` | Check if dependencies are allowed. Returns violations with alternatives. |
| `suggestLibrary` | Get the recommended library for a purpose (e.g., "http client", "testing"). |
| `getQuickRules` | Get relevant rules for a task (e.g., "creating a repository", "writing tests"). |
| `validatePackageStructure` | Check if a Java package follows Hexagonal Architecture conventions. |
| `searchGuidelines` | Search guidelines by keyword or tag. |

### Example Tool Usage

**Validate dependencies before adding them:**
```
AI: Let me check if these dependencies are allowed...
→ validateDependencies(["lombok", "axios", "spring-boot-starter-web"])

Result: 2 violations found
- lombok: Use Java records and IDE generation instead
- axios: Use native fetch with TanStack Query instead
```

**Get library recommendations:**
```
AI: What should I use for HTTP calls?
→ suggestLibrary("http client")

Result: Use Spring WebFlux WebClient for reactive HTTP calls
```

**Get quick rules for a task:**
```
AI: I'm creating a new repository class...
→ getQuickRules("creating a repository")

Result:
- Repositories are SECONDARY ADAPTERS - place in adapter/out/persistence package
- Define repository interface as outbound port in domain/port/out
- Use Spring Data JPA for implementation
- Each SCS owns its own database - never share tables across SCS
```

**Validate package structure:**
```
AI: Is this package name correct?
→ validatePackageStructure("com.example.order.adapter.out.persistence")

Result: Valid - "JPA repositories, database adapters. Implement outbound ports."
```

## MCP Resources

Once connected, your AI assistant can access these resources:

| Resource URI | Description |
|--------------|-------------|
| `guidelines://list` | JSON list of all available guidelines with metadata |
| `guidelines://categories` | JSON array of all categories |
| `guidelines://{category}/{id}` | Individual guideline content in Markdown |

**Example resources:**
- `guidelines://architecture/hexagonal-architecture`
- `guidelines://components/recommended-libraries`
- `guidelines://testing/test-strategy`
- `guidelines://linting/java-code-style`

## Writing Guidelines

Guidelines are Markdown files with YAML front matter (metadata block between `---` delimiters at the top of the file). Place them in categorized subdirectories:

```
guidelines/
├── architecture/
│   └── hexagonal-architecture.md
├── components/
│   └── recommended-libraries.md
├── testing/
│   └── test-strategy.md
└── linting/
    └── java-code-style.md
```

### Guideline Format

```markdown
---
title: "Your Guideline Title"
category: architecture
tags: [java, spring, patterns]
---

## Overview

Your guideline content here...

## Rules

1. First rule
2. Second rule

## Examples

```java
// Code examples
```
```

### Frontmatter Fields

| Field | Required | Description |
|-------|----------|-------------|
| `title` | Yes | Display title for the guideline |
| `category` | Yes | Category name (should match parent folder) |
| `tags` | No | Array of tags for filtering/search |

## Configuration

### Application Properties

Configure via environment variables or `application.yml`:

```yaml
guidelines:
  local:
    enabled: true
    base-path: classpath:guidelines  # or file:/path/to/guidelines

  confluence:
    enabled: false
    base-url: https://your-domain.atlassian.net
    space-key: DEV
    username: your-email@example.com
    api-token: ${CONFLUENCE_API_TOKEN}
    parent-page-id: 12345  # Optional: only fetch children of this page
```

### Environment Variables

| Variable | Description |
|----------|-------------|
| `GUIDELINES_LOCAL_ENABLED` | Enable local markdown provider (default: true) |
| `GUIDELINES_LOCAL_BASE_PATH` | Path to guidelines directory |
| `GUIDELINES_CONFLUENCE_ENABLED` | Enable Confluence provider |
| `GUIDELINES_CONFLUENCE_BASE_URL` | Confluence instance URL |
| `GUIDELINES_CONFLUENCE_SPACE_KEY` | Confluence space key |
| `GUIDELINES_CONFLUENCE_USERNAME` | Confluence username/email |
| `GUIDELINES_CONFLUENCE_API_TOKEN` | Confluence API token |
| `GUIDELINES_CONFLUENCE_PARENT_PAGE_ID` | Optional parent page to scope guidelines |

## Confluence Integration

To pull guidelines from Confluence:

1. Generate an API token at https://id.atlassian.com/manage-profile/security/api-tokens
2. Configure the connection:

```bash
docker run -i --rm \
  -e GUIDELINES_CONFLUENCE_ENABLED=true \
  -e GUIDELINES_CONFLUENCE_BASE_URL=https://your-domain.atlassian.net \
  -e GUIDELINES_CONFLUENCE_SPACE_KEY=DEV \
  -e GUIDELINES_CONFLUENCE_USERNAME=you@company.com \
  -e GUIDELINES_CONFLUENCE_API_TOKEN=your-api-token \
  ghcr.io/nazguul512/mcpguidelines:latest
```

Confluence pages are converted to markdown and exposed as MCP resources.

## How It Works

```
┌─────────────────┐     MCP Protocol      ┌──────────────────────┐
│   AI Assistant  │◄────(stdio)──────────►│  MCP Guidelines      │
│                 │                        │      Server          │
│  - Claude       │  resources/list        │                      │
│  - Cursor       │  resources/read        │  ┌────────────────┐  │
│  - Windsurf     │◄─────────────────────►│  │ Local Provider │  │
│  - Cline        │                        │  └────────────────┘  │
│  - Continue     │                        │  ┌────────────────┐  │
│  - Amazon Q     │                        │  │Confluence Prov.│  │
└─────────────────┘                        │  └────────────────┘  │
                                           └──────────────────────┘
```

The server uses STDIO transport (stdin/stdout) for MCP communication - no HTTP ports required.

## Development

### Build & Test

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=LocalMarkdownProviderTest

# Build without tests
mvn package -DskipTests

# Run the application
mvn spring-boot:run
```

### Project Structure

```
src/main/java/org/example/mcpguidelines/
├── McpGuidelinesApplication.java    # Spring Boot entry point
├── config/
│   ├── GuidelinesProperties.java    # Configuration properties
│   └── McpResourceConfig.java       # Enables config properties
├── mcp/
│   ├── GuidelineResources.java      # MCP resource registrations
│   └── GuidelineTools.java          # MCP tools (validation, search, etc.)
├── model/
│   └── Guideline.java               # Core domain record
└── provider/
    ├── GuidelineProvider.java       # Provider interface
    ├── LocalMarkdownProvider.java   # Local .md file provider
    └── ConfluenceProvider.java      # Confluence REST API provider
```

### Tech Stack

- Java 21
- Spring Boot 3.4.x
- Spring AI MCP Server 1.0.0-M6
- CommonMark (Markdown parsing)

## Troubleshooting

### Server not connecting

1. Verify Java 21+ is installed: `java -version`
2. Check the JAR path is correct and absolute
3. Ensure no other process is using stdin/stdout

### Guidelines not appearing

1. Check guidelines directory path is correct
2. Verify frontmatter YAML syntax (title and category required)
3. Check logs for parsing errors

### Docker issues

```bash
# Test container locally
docker run -it --rm ghcr.io/nazguul512/mcpguidelines:latest

# Check container logs
docker logs <container-id>
```

## License

MIT License - See [LICENSE](LICENSE) for details.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Submit a pull request

---

Built with [Spring AI](https://spring.io/projects/spring-ai) and the [Model Context Protocol](https://modelcontextprotocol.io/)
