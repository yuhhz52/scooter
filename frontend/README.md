# HorizonShop frontend

The storefront and admin dashboard share a React 19 application built with Vite, React Router, Redux Toolkit, and React Admin.

## Local development

Follow the [project setup](../README.md#getting-started) to start the API and create the environment files. From this directory, run the following commands.

```bash
npm ci
npm run dev
```

Open [localhost:5175](http://localhost:5175). The [environment template](.env.example) points `VITE_API_BASE_URL` to `http://localhost:8080`. Use the API origin without a trailing slash or an `/api` suffix. Restart Vite after changing this value.

## Source guide

| Directory | Responsibility |
| --- | --- |
| [src/app](src/app) | Routing and Redux store |
| [src/core](src/core) | HTTP clients, API endpoints, and environment configuration |
| [src/features](src/features) | Storefront, checkout, account, and admin screens |
| [src/services](src/services) | Requests grouped by application feature |
| [src/shared](src/shared) | Reusable components and utilities |

## Scripts

| Command | Purpose |
| --- | --- |
| `npm run dev` | Start Vite with hot reload |
| `npm run lint` | Run ESLint |
| `npm run build` | Generate static assets in `dist/` |
| `npm run preview` | Preview the latest build locally |
| `npm run test:e2e` | Run the two Playwright checkout tests |

## Checkout tests

Use a disposable PostgreSQL database named `checkout_test` on port 55483 and Redis on port 56389. The [PR workflow](../.github/workflows/pull-request.yml) shows the service configuration. Use a clean checkout without local environment overrides. From the repository root, start the API in a separate terminal.

```bash
set -a
. frontend/e2e/test.env
set +a
cd backend
sh ./mvnw spring-boot:run
```

After Flyway finishes, run these commands from the repository root. Each run creates orders and consumes stock in the test database.

```bash
PGPASSWORD=checkout_test psql -h 127.0.0.1 -p 55483 -U postgres -d checkout_test -v ON_ERROR_STOP=1 -f frontend/e2e/seed.sql
cd frontend
npm ci
npx playwright install chromium
npm run test:e2e
```

Playwright starts Vite on port 15175. Both tests use COD. SMTP is pointed at loopback so no messages go to customers.
