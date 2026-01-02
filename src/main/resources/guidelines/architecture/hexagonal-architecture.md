---
title: "Hexagonal Architecture Guidelines"
category: architecture
tags: [hexagonal, ports-adapters, clean-architecture, ddd, scs, module-federation]
---

## Overview

All applications should follow Hexagonal Architecture (Ports & Adapters) to achieve loose coupling, testability, and technology independence.

## Core Principles

### Domain at the Center
- Business logic lives in the **domain layer** (innermost)
- Domain has zero dependencies on frameworks or infrastructure
- Use pure Java/Kotlin - no Spring annotations in domain

### Ports (Interfaces)
Define contracts between domain and outside world:

**Inbound Ports (Driving)**
- Use cases the application exposes
- Defined as interfaces in domain layer
- Example: `CreateOrderUseCase`, `GetUserPort`

**Outbound Ports (Driven)**
- Dependencies the domain needs
- Defined as interfaces in domain layer
- Example: `OrderRepository`, `PaymentGateway`, `NotificationSender`

### Adapters (Implementations)
Concrete implementations that connect to external systems:

**Primary Adapters (Driving)**
- REST Controllers, GraphQL resolvers, CLI, Message listeners
- Call inbound ports

**Secondary Adapters (Driven)**
- JPA repositories, HTTP clients, message publishers
- Implement outbound ports

## Package Structure

```
com.example.order/
├── domain/
│   ├── model/           # Entities, Value Objects, Aggregates
│   ├── port/
│   │   ├── in/          # Inbound ports (use cases)
│   │   └── out/         # Outbound ports (repositories, gateways)
│   └── service/         # Domain services implementing use cases
├── adapter/
│   ├── in/
│   │   ├── web/         # REST controllers
│   │   └── messaging/   # Message listeners
│   └── out/
│       ├── persistence/ # JPA adapters
│       └── client/      # HTTP clients
└── config/              # Spring configuration
```

## Dependency Rules

1. **Domain depends on nothing** - only standard library
2. **Adapters depend on domain** - implement ports
3. **Configuration wires everything** - Spring beans defined here

## Self-Contained Systems (SCS) Macro Architecture

At the macro level, follow SCS principles for system decomposition:

### SCS Core Rules

1. **Autonomous Web Applications**
   - Each SCS owns its UI, business logic, and data storage
   - Can fulfill primary use cases independently

2. **Team Ownership**
   - One team owns one SCS
   - Team has final say on code changes

3. **Asynchronous Communication**
   - No synchronous calls to other SCS in request/response cycle
   - Use events, messaging, or data replication
   - System works even if other SCS are offline

4. **Data Isolation**
   - Each SCS has its own database/schema
   - Never share database tables between SCS
   - Replicate data if needed via events

5. **UI Integration via Module Federation**
   - Use **Webpack Module Federation** for microfrontend composition
   - Each SCS exposes its UI as a federated module
   - Shell application orchestrates and loads remote modules
   - Minimizes API coupling, enables independent deployments

### SCS Boundaries

- Align SCS with Domain-Driven Design bounded contexts
- One SCS per bounded context
- Fewer SCS than microservices (coarser granularity)

### Macro vs Micro Architecture

| Macro (Cross-SCS) | Micro (Within SCS) |
|-------------------|-------------------|
| UI integration strategy | Programming language |
| Security protocols | Framework choice |
| Messaging format | Database type |
| Monitoring standards | Internal structure |

## Testing Strategy

```
├── Unit Tests        → Domain logic (no mocks needed)
├── Integration Tests → Adapters with real dependencies
└── Architecture Tests → ArchUnit to enforce boundaries
```

## Microfrontend Integration with Module Federation

Use **Webpack 5 Module Federation** as the standard for UI integration across SCS.

### Architecture Pattern

```
┌─────────────────────────────────────────────────────────────┐
│                    Shell Application                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐          │
│  │   Orders    │  │  Inventory  │  │   Users     │          │
│  │   Remote    │  │   Remote    │  │   Remote    │          │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘          │
└─────────┼────────────────┼────────────────┼─────────────────┘
          │                │                │
          ▼                ▼                ▼
    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │ Orders   │    │Inventory │    │  Users   │
    │   SCS    │    │   SCS    │    │   SCS    │
    └──────────┘    └──────────┘    └──────────┘
```

### Shell Application (Host)

```javascript
// webpack.config.js - Shell
new ModuleFederationPlugin({
  name: 'shell',
  remotes: {
    orders: 'orders@https://orders.example.com/remoteEntry.js',
    inventory: 'inventory@https://inventory.example.com/remoteEntry.js',
    users: 'users@https://users.example.com/remoteEntry.js',
  },
  shared: {
    react: { singleton: true, requiredVersion: '^18.0.0' },
    'react-dom': { singleton: true, requiredVersion: '^18.0.0' },
    '@mui/material': { singleton: true },
  },
})
```

### Remote SCS Application

```javascript
// webpack.config.js - Orders SCS
new ModuleFederationPlugin({
  name: 'orders',
  filename: 'remoteEntry.js',
  exposes: {
    './OrderList': './src/components/OrderList',
    './OrderDetails': './src/pages/OrderDetails',
    './useOrders': './src/hooks/useOrders',
  },
  shared: {
    react: { singleton: true, requiredVersion: '^18.0.0' },
    'react-dom': { singleton: true, requiredVersion: '^18.0.0' },
    '@mui/material': { singleton: true },
  },
})
```

### Module Federation Rules

| Rule | Description |
|------|-------------|
| Singleton shared deps | React, React-DOM, MUI must be singletons |
| Versioned remotes | Use versioned URLs for remoteEntry.js |
| Fallback UI | Always handle remote loading failures |
| Type sharing | Share TypeScript types via npm packages |

### Loading Remote Modules

```typescript
// Lazy load remote component with error boundary
const OrderList = React.lazy(() => import('orders/OrderList'));

function App() {
  return (
    <ErrorBoundary fallback={<FallbackUI />}>
      <Suspense fallback={<Loading />}>
        <OrderList />
      </Suspense>
    </ErrorBoundary>
  );
}
```

## Key Rules

1. Never import adapter classes in domain
2. Use dependency injection to wire ports to adapters
3. Test domain logic in isolation (no Spring context)
4. Each SCS must be independently deployable
5. Use Webpack Module Federation for all microfrontend composition
6. Shell app must handle remote module failures gracefully
