# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Fullstack e-commerce: Spring Boot 3.3 / Java 17 / PostgreSQL API in `backend/`, Angular 19 + Bootstrap 5 app in `frontend/`. UI texts, READMEs, comments, error messages and commit messages are in Spanish.

## Commands

Backend, from `backend/` (`.\mvnw.cmd` in PowerShell, `./mvnw` in bash):

```bash
docker compose up -d postgres      # set DB_PORT if 5432 is taken, then DB_URL to match
./mvnw spring-boot:run             # API on http://localhost:8085
./mvnw test                        # needs the ecommercedb_test database
./mvnw test -Dtest=ApiSecurityTests#elPagoConfirmaElPedido   # single test
```

Tests drop and recreate the schema of `ecommercedb_test` (`TEST_DB_URL`, `TEST_DB_USERNAME`, `TEST_DB_PASSWORD` override it). Create it once: `docker compose exec postgres createdb -U danilo ecommercedb_test`.

Frontend, from `frontend/`:

```bash
npm install
npm start                                        # http://localhost:4200
npm run build
npm test -- --watch=false --browsers=ChromeHeadless
npm test -- --include='**/cart.service.spec.ts'  # single spec
```

No linter is configured.

## Local setup

- Secrets live in `backend/application-local.properties` (git-ignored; template in `.example`), imported by the `dev` profile. The API does not start without `app.jwt.secret`.
- Run the backend with `backend/` as working directory: that import and `app.upload-dir` (`./uploads`) are relative.
- Databases created before the `PENDING` state need `backend/sql/agregar_estado_pending.sql` (Hibernate does not update the CHECK constraint).
- Registration always creates a `USER`; the first admin is set with `backend/sql/asignar_admin.sql`.

## Backend architecture

Hexagonal layout under `com.danilodev.ecommerce.backend` (note the spelling `infraestructure`):

- `domain/model`, `domain/port` (repository interfaces), `domain/exception`.
- `application`: use cases without Spring stereotypes, wired in `infraestructure/config/BeanConfiguration`.
- `infraestructure/adapter`: implements each port over a Spring Data repository, converting with MapStruct. JPA entities hold relations where domain models hold ids, so a field change touches model, entity and mapper.
- `infraestructure/rest`: controllers; `ApiExceptionHandler` maps exceptions to `ProblemDetail` (the frontend shows `detail`).

Rules that span files:

- Access is path-based in `SecurityConfig` (which also holds the only CORS config). Ownership checks ("own order or ADMIN") are done in controllers through `CurrentUser`. The JWT filter never rejects: an invalid token leaves the request anonymous.
- Never trust client prices, user ids or roles: `OrderService.create` takes only product id and quantity, and the payment amount comes from the stored order.
- Order flow: `POST /orders` (`PENDING`) → `POST /payment {orderId}` (stores `paypalPaymentId`) → PayPal → `/payment/success` confirms and redirects to the Angular `payment/:result` route.
- Image URLs are stored absolute (`app.backend-url` + `/image/<file>`) and served from `app.upload-dir` by `WebConfig`.

## Frontend architecture

NgModules (not standalone). `core/` holds services, models, interceptor, guards and the signal-based auth and cart state; `shop/`, `account/`, `payment/` are declared in `AppModule`; `admin/` is a lazy module behind `adminGuard`. The API URL comes from `src/environments` (`environment.prod.ts` expects the API on the same domain under `/api/v1`).

Styling is global in `src/styles.css` on top of Bootstrap: design tokens in `:root`, shared classes (`btn-buy`, `vichy`, `stitched`, `sheet`, `split`, `panel`). Use those instead of per-component styles (the component style budget is small). Fonts are self-hosted `@fontsource-variable` packages.

## Accounting

`/api/v1/admin/accounting` (ADMIN). Sales are derived from `CONFIRMED` orders (date `confirmedAt`, falling back to `dateCreated`), never copied; only manual income/expense rows are stored (`accounting_entries`). Order lines keep a `productName` snapshot. `ddl-auto=validate` databases need `backend/sql/agregar_contabilidad.sql`.

Inventory: `Product.stock` (null = untracked) and admin-only `cost`; order lines snapshot `unitCost`. Stock changes only inside `OrderCrudRepositoryImpl.updateStateById` (take on `CONFIRMED`, return on leaving it); PayPal success confirms before charging. `ddl-auto=validate` databases need `backend/sql/agregar_inventario.sql`.
