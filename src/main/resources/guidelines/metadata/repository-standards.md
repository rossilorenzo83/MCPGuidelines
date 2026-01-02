---
title: "Repository Metadata Standards"
category: metadata
tags: [git, repo, documentation, scs]
---

## Required Files

Every repository must contain:

### README.md
- Project description and purpose
- Quick start instructions
- Link to full documentation

### CLAUDE.md
- Build commands
- Test commands
- Architecture overview for AI assistants

### .gitignore
- IDE files (`.idea/`, `.vscode/`)
- Build output (`target/`, `build/`, `node_modules/`)
- Environment files (`.env`, `*.local`)

### .sq Folder (Required)

Every repository must include a `.sq/` folder containing SCS metadata:

```
.sq/
└── manifest.yml
```

**manifest.yml Format:**
```yaml
# SCS Manifest - Required metadata for Self-Contained System

scs:
  name: order-management        # SCS name (lowercase, hyphenated)
  description: "Handles order lifecycle and fulfillment"

maintainer:
  team: teamorders@company.com  # Format: team<name>@company.com

domain:
  bounded-context: orders       # DDD bounded context

dependencies:
  async:                        # Async dependencies (preferred)
    - inventory-events
    - payment-events
  sync: []                      # Sync dependencies (minimize)

deployment:
  independently-deployable: true
```

**Validation Rules:**
- `scs.name`: lowercase letters and hyphens only
- `maintainer.team`: must match pattern `team[a-z]+@company\.com`
- `dependencies.sync`: should be empty or minimal

## Branch Naming

```
feature/ABC-123-short-description
bugfix/ABC-456-fix-description
hotfix/ABC-789-urgent-fix
release/v1.2.3
```

## Commit Messages

Follow Conventional Commits:

```
type(scope): subject

body (optional)

footer (optional)
```

Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`

## Pull Request Template

```markdown
## Summary
Brief description of changes

## SCS Impact
- [ ] Changes are contained within this SCS
- [ ] No new sync dependencies added
- [ ] Updated .sq/manifest.yml if needed

## Testing
How to verify the changes

## Checklist
- [ ] Tests added/updated
- [ ] Documentation updated
- [ ] No breaking changes (or documented)
```

## Repository Structure

```
my-scs/
├── .sq/
│   └── manifest.yml          # SCS metadata (REQUIRED)
├── .github/
│   └── pull_request_template.md
├── src/
├── README.md
├── CLAUDE.md
└── .gitignore
```
