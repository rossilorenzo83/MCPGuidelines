# Platform Enforcement Strategy for AI-Augmented Development

This document outlines strategies for platform engineering teams to enforce coding guidelines when developers use AI assistants (Claude Code, Copilot, Cursor, etc.).

## The Enforcement Spectrum

From advisory to mandatory, each layer adds stronger guarantees:

```
Advisory ──────────────────────────────────────────────────► Mandatory

MCP Resources → CLAUDE.md → MCP Tools → Hooks → AI Gateway → Pre-commit
   (can check)  (should follow) (validates) (intercepts) (injects)  (blocks)
```

## Layer 1: Distribution (Make it Available)

**Goal**: Ensure the MCP Guidelines Server is present in every developer environment.

### Option A: Container-based Distribution

```yaml
# docker-compose.yml distributed via platform tooling
services:
  mcp-guidelines:
    image: company-registry/mcp-guidelines:latest
    restart: unless-stopped
```

### Option B: Managed Claude Code Configuration

Push MCP server config via MDM/Intune:

```json
// ~/.claude/settings.json (managed)
{
  "mcpServers": {
    "company-guidelines": {
      "command": "docker",
      "args": ["run", "-i", "company/mcp-guidelines"]
    }
  }
}
```

**Limitation**: Developers can still ignore the guidelines.

---

## Layer 2: Injection (Make it Unavoidable)

### Option A: Repository Templates

Protect CLAUDE.md via CODEOWNERS:

```markdown
<!-- CLAUDE.md -->
## MANDATORY: Coding Guidelines

Before writing ANY code, you MUST consult the guidelines server:
- Use `getQuickRules()` tool before starting any task
- Use `validateDependencies()` before adding any dependency
- Use `validatePackageStructure()` before creating new packages

Violations will be rejected in PR review.
```

### Option B: AI Gateway/Proxy (Strongest)

Route all AI traffic through a company proxy that injects system prompts:

```
┌─────────────────────────────────────────────────────────────┐
│                    Developer Workstation                     │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐      │
│  │ Claude Code │───▶│ AI Gateway  │───▶│ Claude API  │      │
│  │   / IDE     │    │  (company)  │    │             │      │
│  └─────────────┘    └──────┬──────┘    └─────────────┘      │
│                            │                                 │
│                     Injects system                           │
│                     prompt + validates                       │
└─────────────────────────────────────────────────────────────┘
```

The gateway can:
- Inject mandatory system prompts with guideline instructions
- Log all AI interactions for compliance auditing
- Block requests that don't reference required MCP servers

**This is the most robust approach** - developers cannot bypass it.

---

## Layer 3: Validation (Make it Checkable)

This layer is **implemented in this project** via MCP Tools:

| Tool | Purpose | When to Use |
|------|---------|-------------|
| `validateDependencies` | Check banned libraries | Before adding any dependency |
| `suggestLibrary` | Get approved alternatives | When choosing a library |
| `getQuickRules` | Get relevant rules | Before starting any task |
| `validatePackageStructure` | Check hexagonal compliance | When creating packages |
| `searchGuidelines` | Find relevant guidelines | For any topic |

The AI can self-check before suggesting code:

```
// AI internal flow
1. User asks: "Add axios for HTTP calls"
2. AI calls: validateDependencies(["axios"])
3. Tool returns: { valid: false, reason: "Use WebClient instead" }
4. AI responds: "Axios is not allowed. I'll use WebClient instead."
```

---

## Layer 4: Interception (Make it Enforced)

### Claude Code Hooks

Intercept every tool call with validation scripts:

```json
// .claude/hooks.json (distributed via repo template)
{
  "hooks": {
    "pre-tool-call": {
      "Edit": "python scripts/validate_edit.py",
      "Write": "python scripts/validate_write.py"
    }
  }
}
```

Example validation script:

```python
# scripts/validate_edit.py
import sys, json

BANNED_PATTERNS = [
    ("lombok", "Lombok is prohibited. Use Java records instead."),
    ("import axios", "Axios is prohibited. Use native fetch."),
    ("@Autowired", "Field injection is discouraged. Use constructor injection."),
]

edit = json.load(sys.stdin)
new_content = edit.get("new_string", "").lower()

for pattern, message in BANNED_PATTERNS:
    if pattern in new_content:
        print(f"BLOCKED: {message}")
        sys.exit(1)
```

---

## Layer 5: Final Gate (Make it Blocking)

### Pre-commit Hooks

Last line of defense - reject non-compliant code:

```yaml
# .pre-commit-config.yaml
repos:
  - repo: https://company-git/guideline-checker
    rev: v1.0.0
    hooks:
      - id: check-hexagonal-structure
        name: Validate Hexagonal Architecture
        entry: python scripts/check_hexagonal.py
        language: python
        types: [java]

      - id: check-banned-dependencies
        name: Check for banned dependencies
        entry: python scripts/check_deps.py
        language: python
        files: (pom\.xml|package\.json)

      - id: check-sq-manifest
        name: Validate SCS manifest
        entry: python scripts/check_manifest.py
        language: python
        files: \.sq/manifest\.yml
```

### CI Pipeline Validation

```yaml
# .github/workflows/guideline-check.yml
name: Guideline Compliance

on: [pull_request]

jobs:
  compliance:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Check package structure
        run: ./scripts/validate_hexagonal.sh

      - name: Check dependencies
        run: ./scripts/validate_dependencies.sh

      - name: Check SCS manifest
        run: ./scripts/validate_manifest.sh
```

---

## Recommended Implementation Roadmap

### Phase 1: Foundation (Week 1-2)
- [ ] Deploy MCP Guidelines Server as Docker image
- [ ] Add CLAUDE.md to repository templates
- [ ] Document guidelines for developers

### Phase 2: Tooling (Week 3-4)
- [ ] Implement MCP Tools (validateDependencies, etc.) ✅ **DONE**
- [ ] Write unit tests for tools ✅ **DONE**
- [ ] Create developer documentation

### Phase 3: Soft Enforcement (Week 5-6)
- [ ] Add pre-commit hooks (warning mode)
- [ ] Create CI checks (warning mode)
- [ ] Monitor adoption metrics

### Phase 4: Hard Enforcement (Week 7-8)
- [ ] Switch pre-commit hooks to blocking mode
- [ ] Switch CI checks to blocking mode
- [ ] Deploy AI Gateway with prompt injection (if available)

### Phase 5: Continuous Improvement
- [ ] Gather feedback from developers
- [ ] Add new guidelines based on common violations
- [ ] Refine MCP Tools based on usage patterns

---

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                    DEVELOPER ENVIRONMENT                             │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────────────────┐  │
│  │   IDE +     │    │  MCP        │    │    Guidelines           │  │
│  │ Claude Code │◄──▶│  Gateway    │◄──▶│    Server               │  │
│  └──────┬──────┘    └─────────────┘    │  ┌─────────────────┐   │  │
│         │                               │  │ Resources       │   │  │
│         │ Hooks intercept               │  │ - architecture  │   │  │
│         ▼                               │  │ - testing       │   │  │
│  ┌─────────────┐                        │  │ - components    │   │  │
│  │  Pre-commit │                        │  ├─────────────────┤   │  │
│  │   Hooks     │                        │  │ Tools           │   │  │
│  └──────┬──────┘                        │  │ - validate*     │   │  │
│         │                               │  │ - suggest*      │   │  │
└─────────┼───────────────────────────────│  │ - search*       │   │──┘
          │                               │  └─────────────────┘   │
          ▼                               └─────────────────────────┘
┌─────────────────────────────────────────────────────────────────────┐
│                         CI/CD PIPELINE                               │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────────────────┐  │
│  │   PR Check  │───▶│  Guideline  │───▶│  Block Merge if         │  │
│  │   Trigger   │    │  Validator  │    │  Non-Compliant          │  │
│  └─────────────┘    └─────────────┘    └─────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Metrics to Track

| Metric | Description | Target |
|--------|-------------|--------|
| Guideline queries/day | How often AI consults guidelines | > 50/dev/day |
| Violation rate | % of PRs with guideline violations | < 5% |
| Tool adoption | % of repos with MCP server configured | 100% |
| False positive rate | Legitimate code blocked by checks | < 1% |

---

## Open Questions for Future Enhancement

1. **Real-time feedback**: Can we provide IDE-level warnings as developers type?

2. **Guideline versioning**: How do we handle guideline updates across active projects?

3. **Exception handling**: How do teams request exceptions to specific rules?

4. **Cross-team consistency**: How do we ensure guidelines stay synchronized across multiple MCP server instances?

5. **AI model training**: Could we fine-tune models on our guidelines for even better compliance?

---

## Related Documents

- [Architecture Guidelines](guidelines://architecture/hexagonal-architecture)
- [Recommended Libraries](guidelines://components/recommended-libraries)
- [Testing Strategy](guidelines://testing/test-strategy)
- [Repository Standards](guidelines://metadata/repository-standards)
