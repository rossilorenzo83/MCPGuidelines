---
title: "Java Code Style Guidelines"
category: linting
tags: [java, checkstyle, formatting]
---

## Checkstyle Configuration

Use the Google Java Style with these modifications:

### Line Length
- Maximum 120 characters per line
- Exception for URLs and long strings

### Indentation
- Use 4 spaces (not tabs)
- Continuation indent: 8 spaces

### Imports
- No wildcard imports
- Order: static imports, then regular imports
- Alphabetical within groups

### Naming Conventions

| Type | Convention | Example |
|------|------------|---------|
| Classes | PascalCase | `UserService` |
| Methods | camelCase | `findUserById` |
| Constants | SCREAMING_SNAKE | `MAX_RETRY_COUNT` |
| Packages | lowercase | `com.example.user` |

## IDE Setup

Configure your IDE to use the project's `.editorconfig` and Checkstyle configuration.

### IntelliJ IDEA
1. Install Checkstyle plugin
2. Import `config/checkstyle.xml`
3. Enable format on save

### VS Code
1. Install Checkstyle extension
2. Configure workspace settings
