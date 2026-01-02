---
title: "Recommended Libraries and Components"
category: components
tags: [dependencies, libraries, react, frontend, backend, webpack, module-federation]
---

## Frontend Stack

### Bundler - Webpack 5 (Required)

Use **Webpack 5** as the bundler for all frontend applications. This is mandatory to enable **Module Federation** for microfrontend integration.

```bash
npm install webpack webpack-cli webpack-dev-server html-webpack-plugin -D
npm install @pmmmwh/react-refresh-webpack-plugin react-refresh -D
```

**Base webpack.config.js:**
```javascript
const { ModuleFederationPlugin } = require('webpack').container;
const HtmlWebpackPlugin = require('html-webpack-plugin');

module.exports = {
  mode: 'development',
  entry: './src/index.tsx',
  output: {
    publicPath: 'auto',
  },
  resolve: {
    extensions: ['.tsx', '.ts', '.js'],
  },
  module: {
    rules: [
      {
        test: /\.tsx?$/,
        use: 'ts-loader',
        exclude: /node_modules/,
      },
    ],
  },
  plugins: [
    new ModuleFederationPlugin({
      name: 'myApp',
      filename: 'remoteEntry.js',
      exposes: {
        // Expose components for other SCS to consume
      },
      shared: {
        react: { singleton: true, requiredVersion: '^18.0.0' },
        'react-dom': { singleton: true, requiredVersion: '^18.0.0' },
        '@mui/material': { singleton: true },
      },
    }),
    new HtmlWebpackPlugin({ template: './public/index.html' }),
  ],
};
```

### React
Use **React 18+** as the UI framework for all frontend applications.

```bash
npm install react react-dom
npm install @types/react @types/react-dom typescript -D
```

### State Management - React Hooks

Use **React Hooks** for state management. Avoid Redux unless absolutely necessary.

| Hook | Use Case |
|------|----------|
| `useState` | Local component state |
| `useReducer` | Complex local state with actions |
| `useContext` | Shared state across component tree |
| `useMemo` / `useCallback` | Performance optimization |

**Custom Hooks Pattern**
```typescript
// useUser.ts
export function useUser(userId: string) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchUser(userId).then(setUser).finally(() => setLoading(false));
  }, [userId]);

  return { user, loading };
}
```

**For Server State**: Use **TanStack Query** (React Query) for data fetching:
```typescript
const { data, isLoading } = useQuery({
  queryKey: ['user', userId],
  queryFn: () => fetchUser(userId)
});
```

### Component Library - Material UI

Use **Material UI (MUI) v5+** as the component library.

```bash
npm install @mui/material @emotion/react @emotion/styled
```

**Theme Configuration**
```typescript
import { createTheme, ThemeProvider } from '@mui/material/styles';

const theme = createTheme({
  palette: {
    primary: { main: '#1976d2' },
    secondary: { main: '#dc004e' },
  },
});

<ThemeProvider theme={theme}>
  <App />
</ThemeProvider>
```

**Preferred Components**
- `Button`, `IconButton` - Actions
- `TextField`, `Select`, `Autocomplete` - Forms
- `DataGrid` - Tables (from `@mui/x-data-grid`)
- `Dialog`, `Drawer`, `Snackbar` - Overlays
- `Card`, `Paper`, `Box` - Layout

### Frontend Project Structure

```
src/
├── components/        # Reusable UI components
│   └── UserCard/
│       ├── UserCard.tsx
│       ├── UserCard.test.tsx
│       └── index.ts
├── hooks/             # Custom hooks
├── pages/             # Route pages
├── services/          # API clients
├── theme/             # MUI theme config
└── types/             # TypeScript types
```

## Backend Stack (Java/Spring)

### Core Dependencies
- **Spring Boot 3.x**: Application framework
- **Spring Data JPA**: Database access
- **Spring Security**: Authentication/Authorization
- **Spring Boot Actuator**: Health checks and metrics

### Observability
- **Micrometer**: Metrics
- **OpenTelemetry**: Distributed tracing
- **Logback**: Logging (default)

### Testing
- **JUnit 5**: Unit testing
- **Mockito**: Mocking
- **AssertJ**: Fluent assertions
- **Testcontainers**: Integration testing
- **WireMock**: HTTP mocking

## Libraries to Avoid

| Avoid | Use Instead | Reason |
|-------|-------------|--------|
| Vite | Webpack 5 | No Module Federation support |
| Parcel | Webpack 5 | No Module Federation support |
| esbuild (standalone) | Webpack 5 | No Module Federation support |
| Redux | React Hooks + Context | Over-engineering for most apps |
| Axios | fetch + TanStack Query | Native fetch is sufficient |
| Moment.js | date-fns or Luxon | Moment is deprecated |
| Lombok | Records, IDE generation | Reduces debugging clarity |
| Apache Commons | Java 17+ built-ins | Modern Java has equivalents |

## Version Management

- Frontend: Use `package-lock.json`, update monthly
- Backend: Use Spring Boot BOM, only override when necessary
