![Java 25](https://img.shields.io/badge/Java_25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot 4.1](https://img.shields.io/badge/Spring_Boot_4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white) ![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL_17-4169E1?style=for-the-badge&logo=postgresql&logoColor=white) ![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=for-the-badge&logo=flyway&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white) ![Grafana](https://img.shields.io/badge/Grafana-F46800?style=for-the-badge&logo=grafana&logoColor=white) ![Loki](https://img.shields.io/badge/Loki-F46800?style=for-the-badge&logo=grafana&logoColor=white) ![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white) ![Testcontainers](https://img.shields.io/badge/Testcontainers-291A3F?style=for-the-badge&logo=testcontainers&logoColor=white) ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

[![CI](https://github.com/piressktrr/management-system-for-a-gym/actions/workflows/maven.yml/badge.svg)](https://github.com/piressktrr/management-system-for-a-gym/actions/workflows/maven.yml)

# Gym Management API

[🇧🇷 Leia em português](README.pt-BR.md)

REST API for a gym's front desk: student registration, enrollments, plans, contracts, billing, payments, a daily delinquency routine and an audit trail of everything the receptionist changes.

Built solo as a study project, from requirements gathering to CI, in about **2 months (Oct–Dec 2026, 158 commits)**.

---
## Architecture

![Architecture diagram](docs/architecture.svg)

Details in [architecture.md](architecture.md).

--- 

## Tech stack

**Core**
- Java 25
- Spring Boot 4.1 (Web MVC)
- Spring Data JPA + Hibernate
- Spring Security + JWT (jjwt): access token + refresh token with rotation
- Spring Validation (Bean Validation)
- Spring Scheduling (`@Scheduled` daily routine)
- Spring Events (`@TransactionalEventListener` for audit logs)
- Spring Profiles (`dev` / `prod`: separate security, logging and log destinations per environment)
- `ApplicationRunner` (creates the first admin on startup from environment variables)
- Hibernate Envers (internal change history)
- springdoc-openapi (Swagger UI)
- Lombok

**Data**
- PostgreSQL 17
- Flyway (13 versioned migrations; CHECK constraints and partial unique indexes enforce business rules in the database)

**Observability**
- SLF4J + Logback (JSON layout, MDC with request ID and user)
- loki4j (Logback appender that ships logs to Loki)
- Grafana Loki (separate retention for technical and audit logs)
- Grafana

**Tests and delivery**
- Unit tests: JUnit 5, Mockito, AssertJ (business rules isolated from the database)
- Integration tests: Spring Boot Test + Testcontainers (application started against a real PostgreSQL container)
- Docker + Docker Compose
- GitHub Actions (CI)

**Tools**
- IntelliJ IDEA
- Postman (manual API testing and simulated payments)
- Claude Code: used for boilerplate, documentation and code review during development. Business rules, modeling and core code were written by me.

---

## Database

Tables managed by the application (Flyway and Envers tables omitted).

```mermaid
erDiagram
    endereco ||--o{ aluno : "lives at"
    aluno ||--o{ matricula : has
    matricula ||--|| contrato : signs
    matricula ||--o{ matricula_plano : "plan history"
    plano ||--o{ matricula_plano : ""
    matricula_plano ||--o{ cobranca : "monthly bills"
    matricula ||--o{ cobranca_matricula : "enrollment fee"
    cobranca ||--o{ pagamento : ""
    cobranca_matricula ||--o{ pagamento : ""
    usuario |o--o{ pagamento : "confirms cash"
    pagamento ||--o| comprovante_pagamento : receipt
    cobranca ||--o| aviso : "blocked notice"
    usuario ||--o{ refresh_token : sessions

    endereco {
        uuid id PK
        string rua
        string numero
        string complemento
        string bairro
        string municipio
        string estado
        string pais
        string cep
    }
    aluno {
        uuid id PK
        uuid id_endereco FK
        string cpf UK
        string nome
        string sobrenome
        string sexo
        date data_nascimento
        string telefone UK
        string email UK
    }
    matricula {
        uuid id PK
        uuid id_aluno FK
        text descricao_saude
        timestamp data_matricula
        decimal valor_matricula
        string status "ATIVA | INATIVA | CANCELADA"
        string motivo_desligamento
        timestamp data_desligamento
    }
    contrato {
        uuid id PK
        uuid id_matricula FK
        text descricao_contratual
        timestamp data_assinatura
        string assinatura
        timestamp data_encerramento
    }
    plano {
        bigint id PK
        string tipo_plano "MENSAL | TRIMESTRAL | SEMESTRAL"
        decimal valor_plano
        int duracao_meses
        boolean permite_pessoa_extra
    }
    matricula_plano {
        uuid id PK
        uuid id_matricula FK
        bigint id_plano FK
        date data_inicio "billing anchor"
        date data_fim
    }
    cobranca {
        uuid id PK
        uuid id_matricula_plano FK
        date data_de_vencimento_cobranca
        decimal valor_a_pagar
        string tipo_de_cobranca "MENSALIDADE"
        string status_da_cobranca "PENDENTE | PAGA | CANCELADA"
    }
    cobranca_matricula {
        uuid id PK
        uuid id_matricula FK
        date data_cobranca
        decimal valor_a_pagar
        string tipo_cobranca "TAXA"
        string status_cobranca
    }
    pagamento {
        uuid id PK
        uuid id_cobranca FK "exactly one of the two"
        uuid id_cobranca_matricula FK
        uuid id_usuario FK "required for cash"
        string metodo_pagamento "DINHEIRO | PIX | CARTAO_*"
        string status_pagamento "APROVADO | RECUSADO"
        decimal valor_a_pagar
        timestamp data_pagamento
    }
    comprovante_pagamento {
        uuid id PK
        uuid id_pagamento FK
        date proxima_renovacao
        timestamp data_hora_pagamento
        decimal valor_pagamento
        string texto_agradecimento
        string cnpj_academia
    }
    aviso {
        bigint id PK
        uuid id_cobranca FK
        string cpf_aluno
        timestamp dia_do_aviso
    }
    usuario {
        uuid id PK
        string nome
        string sobrenome
        string email_login UK
        string senha "BCrypt hash"
        string role "ADMIN | RECEPCIONISTA"
    }
    refresh_token {
        bigint id PK
        uuid id_usuario FK
        string hash_token UK "SHA-256"
        timestamp data_expiracao
        timestamp revogado_em
    }
```

---

## Requirements engineering

Before writing code I wrote a specification ([`Backend Academia Docs.md`](Backend%20Academia%20Docs.md)) and kept revising it during development:

- **Scope:** Phase 1 (front desk: students, enrollments, billing, payments, daily routine, logs) vs. Phase 2 (biometrics, gym access, extra person) vs. explicitly out of scope (real payments, e-mail/WhatsApp, HR).
- **Actors:** receptionist (= admin = user) and the system itself (daily routine).
- **Glossary:** a precise definition for each term (enrollment, contract, bill, debt, active, blocked, cancelled, anchor, re-enrollment…), so code and spec use the same words.
- **27 business rules, 19 functional and 8 non-functional requirements**, for example:
  - the next due date is calculated from the plan's start date (anchor) + n cycles, so day 31 falls on Feb 28 and then goes back to Mar 31;
  - only one pending bill per student; the next one exists only after the previous one is paid;
  - blocked after 20 days overdue (reversible), cancelled after 50 days (irreversible);
  - the daily routine can run more than once a day without duplicating anything;
  - nothing is deleted: records are cancelled or closed and kept as history.
- **Stored vs. calculated state:** I decided which states are stored and which are derived, to avoid data that can drift out of sync:
  - **stored:** enrollment status, bill status, payment status, token revocation date (events that happened);
  - **calculated:** "blocked" contract, debt, "student can enter", token expired (all derived from dates compared with today in Brasília time).

---

## Features

- Student registration with address, enrollment, contract and enrollment-fee bill in a single transaction
- Monthly / quarterly / semi-annual plans, plan change, cancellation and re-enrollment (half fee)
- Payments by PIX, card (simulated) or cash (confirmed by the logged-in receptionist); refused attempts are recorded
- Automatic receipt and next bill after an approved payment
- Daily routine (07:01, Brasília time): registers notices for blocked contracts and cancels enrollments 50+ days overdue; idempotent
- Queries: debts by CPF, blocked contracts, payment / plan / enrollment history, summary counts
- JWT authentication with refresh token in an HttpOnly cookie, rotation, reuse detection and logout
- Audit log (who, what, before/after) sent to Loki only after the transaction commits, kept for 5 years
- Request ID on every request (MDC + `X-Request-ID` header), searchable in Grafana
- Standardized errors with `ProblemDetail` (RFC 9457)

---

## Running locally

**Requirements:** Java 25, Docker.

1. Create a `.env` file in the project root, based on `.env.example`:

   ```properties
   POSTGRES_DATABASE=gym
   POSTGRES_USER=gym
   POSTGRES_PASSWORD=change-me
   JWT_KEY=<random base64 key with at least 32 bytes>
   ADMIN_LOGIN=admin@gym.com
   ADMIN_PASSWORD=change-me-too
   ```

   To generate a key: `openssl rand -base64 32`

2. Start PostgreSQL, Loki and Grafana:

   ```bash
   docker compose up -d
   ```

3. Run the application. The `dev` profile is the default (use `prod` for the locked-down security config). On startup, Flyway creates the schema and, if no admin exists yet, the first `ADMIN` user is created from `ADMIN_LOGIN` / `ADMIN_PASSWORD`:

   ```bash
   ./mvnw spring-boot:run
   ```

| What | URL |
|---|---|
| API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/api/swagger-ui/index.html |
| Grafana (admin / admin) | http://localhost:3000 (add Loki data source at `http://loki:3100`) |

**Tests**

```bash
./mvnw test
```

Unit tests run without a database. The integration test (`contextLoads`) starts a PostgreSQL container with Testcontainers, so Docker must be running.

---

## Limitations

- **Health data is not encrypted** (requirement RNF02 was partially dropped): it is stored as plain text and never returned by the API or written to logs.
- After logout, the current access token stays valid until it expires (short lifetime by design); only the refresh token is revoked.
- Payments are simulated; receipts and notices are only recorded (no e-mail or WhatsApp).
- Phase 2 (biometrics, gym access, extra person) is not implemented.
- Runs locally only; Grafana uses default credentials.
- Small test suite, focused on the critical flows (payments, tokens, due-date calculation).

---

## What I learned

This project took me well beyond CRUD, and a lot of it was learned by getting it wrong first:

- **Requirements before code:** writing the spec, glossary and rules first exposed contradictions early; separating stored from calculated state removed a whole class of bugs.
- **Database as the last line of defense:** CHECK constraints, partial unique indexes (one active enrollment per student, one pending bill) and Flyway versioning, including learning that a single underscore in a file name makes Flyway silently skip it.
- **Time is a dependency:** injecting a `Clock` in a fixed time zone, reading "now" once per operation, and why mixing UTC with local `LocalDateTime` shifts every comparison by 3 hours.
- **Transactions:** rollback rules, `noRollbackFor` so a refused payment stays recorded, `flush` ordering, and `AFTER_COMMIT` events so the audit never logs work that was rolled back.
- **Security:** JWT is stateless and cannot be revoked, hence refresh tokens stored as hashes, rotation and reuse detection; HttpOnly / Secure / SameSite cookies; hash (BCrypt, SHA-256) vs. encryption (AES); Spring Security matchers ignore the context path.
- **Observability:** structured JSON logs, MDC, request correlation, low-cardinality labels in Loki, and separating technical logs from an audit trail with its own retention.
- **Testing:** isolating business rules with Mockito, Testcontainers for real database tests, and how a test found a `NullPointerException` that broke every enrollment-fee payment.
- **Package by feature:** reorganizing from layers (controller / service / repository) to domains (student, matricula, financy, user).
