# Architecture

![Architecture diagram](docs/architecture.svg)

A modular monolith: one Spring Boot application with code organized **by domain** and a single PostgreSQL database. Logs and audit go to Grafana Loki. Everything runs locally with Docker Compose.

---

## 1. Packages

```
org.pires.springstudy
├── student/         students and addresses (registration, debt and history queries)
├── matricula/       enrollments, plans, contracts, plan change, re-enrollment
├── financy/         bills, enrollment fees, payments, receipts
├── user/            receptionists, login, refresh token, logout
├── resume/          summary counts for the front desk
└── infrastructure/  cross-cutting concerns
    ├── config/      security (dev/prod), JWT, filters, Clock, OpenAPI, first admin
    ├── exceptions/  exception hierarchy + GlobalExceptionHandler
    ├── logs/        AuditoriaLogger and the Acao enum
    ├── entity/      domain events, shared enums, Aviso
    ├── scheduled/   daily delinquency routine
    └── onlylogic/   pure functions (due-date calculator)
```

Each domain has its own `controller`, `dto`, `entity`, `repository` and `service`. Entities can reference entities of other domains (an enrollment points to a student), because the domains are coupled by nature. What matters is that each class has a clear owner.

---

## 2. Request lifecycle

1. **`RequestIdFilter`** generates a UUID, puts it in the MDC (`requestId`) and returns it in the `X-Request-ID` header. Every log line from this request carries the ID.
2. **`JwtRequestFilter`** reads `Authorization: Bearer <jwt>`, validates it with `JwtUtil`, loads the user via `AuthorizationConfig` (`UserDetailsService`) with its roles, fills the `SecurityContext` and adds `usuario` to the MDC.
3. **`SecurityFilterChain`** (`prod`) checks the route: `login`, `refresh`, `logout` and Swagger are public; `POST /v1/usuario/register` requires `ADMIN`; everything else requires authentication.
4. **Controller** receives a DTO validated by **Bean Validation** (`@Valid`), calls the service and returns a response DTO. Entities never leave the service layer.
5. **Service** runs the business rules in a **`@Transactional`** method, using repositories, the injected **`Clock`** and domain events.
6. **Repository** (Spring Data JPA) reads and writes PostgreSQL; complex queries use `@Query` (JPQL).
7. On error, **`GlobalExceptionHandler`** turns the exception into a `ProblemDetail` (RFC 9457).

The `context-path` is `/api`, so every URL starts with `/api/v1/...`. Spring Security matchers use the path **without** the context path.

---

## 3. Authentication

| Token | Format | Lifetime | Stored on the server | Sent in |
|---|---|---|---|---|
| Access | JWT signed with HMAC-SHA256 | 15 min | nowhere (stateless) | `Authorization` header |
| Refresh | 32 random bytes (Base64URL) | 7 days | SHA-256 hash in `refresh_token` | `HttpOnly; Secure; SameSite=Strict` cookie, `Path=/api/v1/auth` |

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthController
    participant S as RefreshTokenService
    participant DB as PostgreSQL

    C->>A: POST /login (login + password)
    A->>S: emitir(login)
    S->>DB: save hash(refresh)
    A-->>C: access JWT (body) + refresh (cookie)

    Note over C: access token expires
    C->>A: POST /refresh (cookie)
    A->>S: rotacionar(refresh)
    S->>DB: find by hash
    alt revoked token reused
        S->>DB: revoke ALL user's tokens
        A-->>C: 401
    else valid
        S->>DB: revoke old, save new hash
        A-->>C: new access JWT + new refresh cookie
    end

    C->>A: POST /logout (cookie)
    A->>S: revogar(refresh)
    A-->>C: 204 + cookie Max-Age=0
```

- **Rotation:** each refresh token works once. Reuse of a revoked token means it was copied, so all of the user's sessions are revoked (`noRollbackFor` keeps that revocation even though an exception is thrown).
- **Logout** revokes the refresh token. The current access token stays valid until it expires, which is why it is short-lived.
- **Passwords** are stored with BCrypt.
- **Roles:** `ADMIN` (creates users) and `RECEPCIONISTA` (operates the system). The first admin is created at startup by `FirstAdminClass` (`ApplicationRunner`) from `ADMIN_LOGIN` / `ADMIN_PASSWORD`, only if no admin exists.

---

## 4. Data

- **PostgreSQL 17**, schema versioned by **Flyway** (`V<n>__<verb>_<object>.sql`). Hibernate only validates (`ddl-auto=validate`), it never changes the schema.
- **Business rules also live in the database**, as a last line of defense:
  - CHECK constraints (valid statuses, consistent cancellation data, cash payment requires a user);
  - partial unique indexes (one active enrollment per student, one open plan per enrollment, one pending bill per enrollment plan);
  - a payment references exactly one of `cobranca` or `cobranca_matricula`.
- **Nothing is deleted** (RN04): records are cancelled or closed and kept as history.
- **Hibernate Envers** (`@Audited`) keeps the internal change history of students and addresses.
- **Stored vs. calculated state:** only facts are stored (enrollment, bill and payment status, revocation date). "Blocked contract", "debt" and "expired token" are calculated from dates every time they are needed, so they can never drift out of sync.

---

## 5. Time

- A single **`Clock`** bean in `America/Sao_Paulo` (`TimeConfiguration`) is injected into services. "Now" is read once per operation and passed along, so one operation never sees two different times.
- Due dates follow the anchor rule (plan start + n cycles) in `CalculadoraVencimentoCobranca`, a pure function covered by parameterized tests (month-end and leap-year cases).

---

## 6. Transactions and events

- Write operations are `@Transactional(rollbackFor = Exception.class)`.
- A refused payment uses `noRollbackFor = PaymentRefusedException.class`: the attempt is saved and the 406 is still returned (RN11).
- Services publish **domain events** (`PagamentoEvent`, `RematriculaEvent`, `MatriculaCancelamentoEvent`…) that carry only IDs, enums and values, never JPA entities.
- Listeners use **`@TransactionalEventListener(phase = AFTER_COMMIT)`**, so the audit log is written only if the transaction committed. Events published outside a transaction (login) use `@EventListener`.

---

## 7. Observability and audit (RNF01)

| Channel | Logger | Loki label | Retention | Content |
|---|---|---|---|---|
| Technical | root | `tipo=tecnico` | 7 days | application logs, errors, SQL (dev) |
| Audit | `AUDITORIA` (`additivity=false`) | `tipo=auditoria` | 5 years | who, action, entity, id, before, after |

- **SLF4J + Logback** with a JSON layout; MDC adds `requestId` and `usuario` to every line.
- **loki4j** ships logs to **Grafana Loki**. Loki keeps low-cardinality labels (`app`, `level`, `tipo`); everything else goes as structured metadata.
- **`AuditoriaLogger`** writes key-value pairs (`acao`, `entidade`, `id`, `campos_antes`, `campos_alterados_depois`) through the SLF4J fluent API.
- `loki-config.yaml`: tsdb index with a 24h period, compactor with retention enabled, and `retention_stream` for `{tipo="auditoria"}`.
- Audit logs are append-only and live outside the application, so a user of the API cannot edit them.
- Passwords and health data are never logged.

---

## 8. Daily routine (RF18)

`CancelarMatriculasVencidas` runs every day at 07:01 (Brasília time):

1. registers an `Aviso` for each bill more than 20 days overdue whose contract has no notice yet;
2. cancels enrollments with a bill more than 50 days overdue.

It is **idempotent** (RNF06): the queries skip what was already handled, and unique constraints block duplicates, so running it twice on the same day changes nothing. Each cancellation is isolated in a try/catch, so one failure does not stop the others. Its logs use `usuario=sistema`.

---

## 9. Errors

Every response error is a `ProblemDetail`. Business exceptions extend a few base classes, so a new exception gets the right status without touching the handler:

| Base exception | Status |
|---|---|
| `ResourceNotFoundException` | 404 |
| `InvalidRequestException` | 400 |
| `BusinessRuleException` (duplicates, invalid state changes) | 409 |
| `InvalidRefreshTokenException` | 401 |
| `PaymentRefusedException` | 406 |
| `DataIntegrityViolationException` (database constraint) | 409, without exposing database details |

---

## 10. Profiles

| | `dev` (default) | `prod` |
|---|---|---|
| Security | all routes open | JWT required, roles enforced |
| SQL log | on | off |
| Log level | INFO | WARN |

---

## 11. Tests and CI

- **Unit tests** (JUnit 5, Mockito, AssertJ): business rules with mocked repositories, no database: payments, refresh token lifecycle, JWT, due-date calculation.
- **Integration test** (Spring Boot Test + Testcontainers): starts the whole application against a real PostgreSQL container and runs all Flyway migrations.
- **GitHub Actions** builds and runs all tests on pull requests, with test-only environment variables defined in the workflow.

---

## 12. Key decisions

| Decision | Why |
|---|---|
| Modular monolith, package by feature | Small team (one person), one database; domains are found by folder instead of by layer |
| Rules enforced in the service **and** in the database | The service gives clear errors; the database guarantees consistency if a check is missed |
| Store facts, calculate derived states | Avoids data that drifts out of sync (blocked, debt, expired) |
| Injected `Clock` | Deterministic time, testable rules, one time zone |
| Audit in Loki, not in a table | Append-only, outside the application, separate retention (RNF01) |
| Audit only `AFTER_COMMIT` | Never record work that was rolled back |
| Refresh token as opaque random value + hash | Revocable sessions; a database dump does not expose usable tokens |
| No hard deletes | Full history and student return (RN04) |
