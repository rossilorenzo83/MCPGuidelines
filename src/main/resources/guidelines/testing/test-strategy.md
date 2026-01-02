---
title: "Testing Strategy and Coverage Guidelines"
category: testing
tags: [testing, test-trophy, test-pyramid, coverage, tdd, integration-tests]
---

# Testing Strategy and Coverage Guidelines

## Test Trophy vs Test Pyramid

### The Classic Test Pyramid (Traditional)

```
        /\
       /  \      E2E Tests (few)
      /----\
     /      \    Integration Tests (some)
    /--------\
   /          \  Unit Tests (many)
  --------------
```

**Origin**: Mike Cohn's approach - emphasizes many unit tests, fewer integration tests, minimal E2E tests.

**Best suited for**:
- Backend services with complex business logic
- Libraries and frameworks
- Systems where unit isolation is straightforward

### The Test Trophy (Modern Approach)

```
        ___
       /   \     E2E Tests (few)
      |     |
     /       \
    |         |  Integration Tests (MOST)
    |         |
     \_______/
        | |      Unit Tests (some)
        | |
       _____     Static Analysis (base)
```

**Origin**: Kent C. Dodds - emphasizes integration tests as the highest ROI.

**Best suited for**:
- Frontend applications (React, Vue, Angular)
- Microservices with external dependencies
- Systems where user workflows matter most

## Recommended Strategy: Hybrid Approach

### Layer 1: Static Analysis (Foundation)

**Always enforce** - catches bugs before tests even run.

| Tool | Purpose |
|------|---------|
| TypeScript / Type Hints | Type safety |
| ESLint / Checkstyle | Code style & common errors |
| SonarQube | Security & code smells |
| Prettier / Spotless | Formatting |

### Layer 2: Unit Tests

**Focus on**: Pure functions, business logic, algorithms, edge cases.

**Avoid**: Testing implementation details, mocking everything.

```java
// GOOD: Tests behavior
@Test
void shouldCalculateDiscountForPremiumCustomer() {
    var customer = new Customer(CustomerType.PREMIUM);
    var order = new Order(customer, List.of(item(100)));

    assertThat(order.totalWithDiscount()).isEqualTo(85.0);
}

// BAD: Tests implementation
@Test
void shouldCallDiscountServiceWithCorrectParameters() {
    verify(discountService).calculate(any(), eq(0.15));
}
```

**Coverage target**: 70-80% for business logic modules.

### Layer 3: Integration Tests (Highest Priority)

**Focus on**: Component interactions, API contracts, database queries, external services.

```java
// GOOD: Tests real integration
@SpringBootTest
@Testcontainers
class OrderRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @Test
    void shouldPersistAndRetrieveOrder() {
        var order = new Order(customer, items);
        repository.save(order);

        var found = repository.findById(order.getId());
        assertThat(found).contains(order);
    }
}
```

**For Frontend** (React example):
```typescript
// GOOD: Tests user behavior, not implementation
test('user can complete checkout flow', async () => {
  render(<CheckoutPage />);

  await userEvent.type(screen.getByLabelText(/email/i), 'user@test.com');
  await userEvent.click(screen.getByRole('button', { name: /place order/i }));

  expect(await screen.findByText(/order confirmed/i)).toBeInTheDocument();
});
```

**Coverage target**: Prioritize critical paths - aim for 80%+ on integration tests.

### Layer 4: E2E Tests (Critical Paths Only)

**Focus on**: Happy paths, critical user journeys, smoke tests.

**Avoid**: Testing edge cases at E2E level (too slow, flaky).

```typescript
// Playwright / Cypress example
test('user can login and view dashboard', async ({ page }) => {
  await page.goto('/login');
  await page.fill('[name="email"]', 'user@example.com');
  await page.fill('[name="password"]', 'password123');
  await page.click('button[type="submit"]');

  await expect(page.locator('h1')).toHaveText('Dashboard');
});
```

**Coverage target**: 5-10 critical user journeys.

## Coverage Guidelines

### What to Measure

| Metric | Target | Notes |
|--------|--------|-------|
| Line coverage | 70-80% | Not a goal in itself |
| Branch coverage | 70%+ | More meaningful than lines |
| Mutation testing | 60%+ | Best quality indicator |
| Critical path coverage | 100% | Payment, auth, data integrity |

### What NOT to Do

- **Don't chase 100% coverage** - diminishing returns, tests become brittle
- **Don't test getters/setters** - waste of time
- **Don't mock everything** - defeats the purpose of testing
- **Don't test framework code** - trust Spring, React, etc.

## Test Organization

### Backend (Java/Spring)

```
src/test/java/
├── unit/              # Fast, isolated tests
│   └── domain/
├── integration/       # Spring context, DB, external services
│   └── repository/
└── e2e/               # Full application tests
    └── api/
```

### Frontend (React/TypeScript)

```
src/
├── components/
│   └── Button/
│       ├── Button.tsx
│       └── Button.test.tsx    # Co-located integration tests
├── hooks/
│   └── useAuth.test.ts        # Hook tests
└── e2e/                       # Playwright/Cypress
    └── checkout.spec.ts
```

## TDD Workflow

1. **Write a failing test** - describe expected behavior
2. **Write minimal code** - make the test pass
3. **Refactor** - improve design, keep tests green

```
Red → Green → Refactor → Repeat
```

## Recommended Tools by Stack

### Java/Spring
- **JUnit 5** + **AssertJ** - unit/integration tests
- **Testcontainers** - database/service integration
- **WireMock** - HTTP service mocking
- **ArchUnit** - architecture tests
- **PIT** - mutation testing

### React/TypeScript
- **Vitest** or **Jest** - test runner
- **React Testing Library** - component tests
- **MSW** - API mocking
- **Playwright** - E2E tests
- **Stryker** - mutation testing

## Key Principles

1. **Test behavior, not implementation** - tests should survive refactoring
2. **Prefer integration over mocks** - use real dependencies when possible
3. **Keep tests fast** - slow tests don't get run
4. **Make tests deterministic** - no flaky tests in CI
5. **Test at the right level** - push tests down the trophy/pyramid when possible
