# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MCP Guidelines Server - A Spring AI-based MCP (Model Context Protocol) server that provides coding guidelines as consumable resources. Guidelines can be sourced from local markdown files or Confluence pages.

## Build Environment

### IntelliJ Bundled Maven
```
"C:\Program Files\JetBrains\IntelliJ IDEA 2022.1\plugins\maven\lib\maven3\bin\mvn.cmd"
```

### Java Version
Requires Java 21. Use Azul JDK 21:
```
JAVA_HOME=C:\Users\nazgu\.jdks\azul-21.0.8
```

### Full Command Example
```bash
JAVA_HOME="C:/Users/nazgu/.jdks/azul-21.0.8" && export JAVA_HOME && "C:/Program Files/JetBrains/IntelliJ IDEA 2022.1/plugins/maven/lib/maven3/bin/mvn" test
```

## Build Commands

### Compile
```bash
mvn compile
```

### Run Tests
```bash
mvn test
```

### Run Single Test Class
```bash
mvn test -Dtest=LocalMarkdownProviderTest
```

### Run Single Test Method
```bash
mvn test -Dtest="LocalMarkdownProviderTest#shouldLoadAllMarkdownFiles"
```

### Package
```bash
mvn package -DskipTests
```

### Run Application
```bash
mvn spring-boot:run
```

## Architecture

```
src/main/java/org/example/mcpguidelines/
├── McpGuidelinesApplication.java    # Spring Boot entry point
├── config/
│   ├── GuidelinesProperties.java    # Configuration properties record
│   └── McpResourceConfig.java       # Enables configuration properties
├── mcp/
│   ├── GuidelineResources.java      # MCP resource registrations bean
│   └── GuidelineTools.java          # MCP tools (validation, search, recommendations)
├── model/
│   └── Guideline.java               # Core domain record
└── provider/
    ├── GuidelineProvider.java       # Provider interface
    ├── LocalMarkdownProvider.java   # Local .md file provider
    └── ConfluenceProvider.java      # Confluence REST API provider
```

### MCP Resources Exposed

| URI Pattern | Description |
|-------------|-------------|
| `guidelines://list` | JSON list of all guidelines |
| `guidelines://categories` | JSON list of categories |
| `guidelines://{category}/{id}` | Single guideline content (Markdown) |

### MCP Tools Exposed

| Tool | Description |
|------|-------------|
| `validateDependencies` | Check if dependencies are allowed by guidelines |
| `suggestLibrary` | Get recommended library for a purpose |
| `getQuickRules` | Get relevant rules for a task context |
| `validatePackageStructure` | Check if package follows Hexagonal Architecture |
| `searchGuidelines` | Search guidelines by keyword or tag |

### Guideline Markdown Format

Guidelines use YAML front matter:
```markdown
---
title: "Guideline Title"
category: architecture
tags: [java, spring]
---

Content here...
```

## Development Approach

This project follows TDD. When adding features:
1. Write failing test first
2. Implement minimal code to pass
3. Refactor

## Key Dependencies

- Spring Boot 3.4.1
- Spring AI MCP Server 1.0.0-M6 (uses `io.modelcontextprotocol` SDK)
- CommonMark for markdown parsing

## Configuration

See `src/main/resources/application.yml` for all configuration options. Key properties:

- `guidelines.local.enabled` - Enable local markdown provider
- `guidelines.local.base-path` - Path to guidelines directory
- `guidelines.confluence.enabled` - Enable Confluence provider
- `guidelines.confluence.*` - Confluence API settings
