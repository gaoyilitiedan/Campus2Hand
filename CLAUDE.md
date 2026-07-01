# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Campus2Hand is a campus second-hand trading platform — Vue 3 frontend + Spring Boot 3.x backend Maven multi-module monorepo.

## Repository Layout

```
frontend/        Vue 3 + TypeScript + Vite (port 3000)
backend/         Maven parent POM with 12 child modules
  campus2hand-server/       The single deployable aggregator — contains main() and configs
  campus2hand-common/       Shared: ApiResponse, ErrorCode, JwtUtil, GlobalExceptionHandler, MyBatisPlusConfig
  campus2hand-auth/         Login/register, Spring Security, JWT filter, email verification
  campus2hand-product/      Product CRUD, search, favorites, images
  campus2hand-order/        Order lifecycle (create→confirm→complete/cancel)
  campus2hand-user/         User profiles, reputation, login history
  campus2hand-chat/         WebSocket messaging, conversations
  campus2hand-review/       Post-transaction reviews, star ratings
  campus2hand-dispute/      Dispute/complaint tickets
  campus2hand-notification/ Event-driven system notifications
  campus2hand-admin/        Admin panel: audit products, resolve disputes, stats
  campus2hand-job/          Scheduled tasks (@Scheduled): order timeout, dispute timeout
docs/            Design docs, API spec, DB schema spec
```

## Build & Run

### Backend

```bash
# Build all (skip tests)
cd backend && mvn clean package -DskipTests

# Build single module
mvn clean package -pl campus2hand-order -am -DskipTests

# Run single test class
mvn test -pl campus2hand-order -Dtest=OrderServiceTest

# Start (after build, from backend/)
java -jar campus2hand-server/target/campus2hand-server-1.0.0-SNAPSHOT.jar

# Start with H2 profile (no MySQL needed, still needs Redis)
java -jar campus2hand-server/target/campus2hand-server-1.0.0-SNAPSHOT.jar --spring.profiles.active=h2
```

Backend requires **Redis** on localhost:6379 regardless of profile. MySQL mode (default `dev` profile) also needs MySQL on localhost:3306 with database `campus2hand`. Flyway auto-migrates schemas from `campus2hand-server/src/main/resources/db/migration/`.

### Frontend

```bash
cd frontend
npm install              # first time
npm run dev              # dev server on :3000, proxies /api → :8080
npm run build            # production build (type-checks with vue-tsc first)
npm test                 # all Playwright E2E tests
npm run test:e2e         # E2E tests excluding auth spec
npm run test:api         # API integration tests only
```

Playwright tests authenticate via `tests/global-setup.ts` (logs in as `2024010101`/`Pass1234` and saves state to `tests/.auth/user.json`). Two projects: `chromium` (reuses auth state, skips auth.spec) and `chromium-auth` (clean state, runs auth.spec only). Both run against `http://localhost:3000`.

## Architecture Conventions

### API Response Pattern

Every endpoint returns `ApiResponse<T>` with HTTP 200 even on errors. Success: `code=0`. Errors: `code` matches `ErrorCode` enum values. Frontend Axios interceptor auto-redirects to `/login` on code 1004/1005 (token expired/invalid).

### Auth Flow

JWT dual-token: access token (2h default) + refresh token (7d default). Tokens stored in `localStorage`. `JwtAuthenticationFilter` extracts Bearer token from `Authorization` header and sets `SecurityContext`. Public endpoints are whitelisted in `SecurityConfig`; `/api/v1/admin/**` requires `admin` role; everything else requires authentication.

### Backend Module Pattern

Every business module follows the same layered structure:
- `controller/` — REST endpoints, calls service layer
- `dto/` — request/response POJOs
- `entity/` — MyBatis-Plus `@TableName` entities
- `mapper/` — MyBatis-Plus `BaseMapper` interfaces
- `service/` — business logic

Cross-module dependencies: `order` → `product` + `auth`; `review` → `order`; `notification` → `order`. `common` is depended on by all modules (via parent POM `<dependencyManagement>`).

### Database

MyBatis-Plus configured with: `id-type: assign_id` (Snowflake), `logic-delete-field: deleted`, `map-underscore-to-camel-case: true`. Entities use `@Version` for optimistic locking. Flyway migrations are in `campus2hand-server/src/main/resources/db/migration/` — never edit existing migration files, always add new ones.

### Frontend Patterns

- `@/` alias → `src/`
- API layer: `src/api/*.ts` files wrap Axios calls; each function returns `request.<method>(url, ...).then(res => res.data)`
- Auth store: `src/store/auth.ts` — Pinia reactive state; `restoreAuth()` called on app init
- Router: `src/router/index.ts` — guard redirects unauthenticated users to `/login`; `adminOnly` meta flag restricts admin routes
- Views are lazy-loaded via dynamic `import()` in router

### Order State Machine

`OrderStatus` enum (`campus2hand-common/constant/`): `PENDING → CONFIRMED → COMPLETED`. Terminal states: `COMPLETED`, `CANCELLED`. Only `PENDING` orders can be cancelled or confirmed. Status transitions are validated in `OrderService`.

### Current Branch: `v2-bid-admin`

This branch introduces a bidding system and admin enhancements:
- Products gain `bid_count` and `current_bid` columns (V3 migration)
- Orders gain `bid_amount` and `bid_message` columns (V4 migration)
- Payment-related code (PaymentService, PayCallbackController, RefundHandleRequest, PayQueryJob, RefundTimeoutJob, SettlementRetryJob) has been **removed** — the platform no longer handles payments directly, replaced by a bid negotiation model
- OrderStatus simplified to 4 states (no PAYMENT/REFUND/SHIPPING states)

### Key Dependencies

| Dependency | Version | Usage |
|---|---|---|
| Spring Boot | 3.2.5 | Framework |
| MyBatis-Plus | 3.5.6 | ORM |
| JJWT | 0.12.5 | JWT tokens |
| Redisson | 3.29.0 | Redis client / distributed locks |
| Hutool | 5.8.27 | General utilities |
| Springdoc | 2.5.0 | Swagger UI at `/swagger-ui.html` |
| Resilience4j | 2.2.0 | Circuit breaker / retry |
| Flyway | 10.11.0 | DB migrations |
| Vue | 3.5 | Frontend framework |
| Vite | 6.2 | Build tool |
| Playwright | 1.60 | E2E testing |
