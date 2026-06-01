# AI-Powered Mock Interview & Candidate Analytics Platform

Production-grade platform that uses AI to run mock technical interviews, evaluate
answers, and turn the results into candidate analytics and personalized learning
roadmaps.

> **Status — Phases 1–4 delivered:** project foundation, complete database design
> for all modules, a fully working **Authentication + User module**
> (JWT, refresh tokens, RBAC, admin user management), the **Resume module**
> (PDF upload, PDFBox text extraction, AI skill analysis), and the **Interview +
> Answer-Evaluation modules** (AI question generation by skill/role/difficulty, answer
> submission, and AI scoring 0–10 with strengths/weaknesses/suggestions) — all via Gemini
> or a built-in mock. Includes Docker, Swagger, Redis caching, audit logging, global error
> handling, and unit + integration tests. See the [roadmap](#roadmap) for what's next.

## Tech stack

| Layer    | Technology |
|----------|------------|
| Backend  | Java 21, Spring Boot 3.3, Spring Security, Spring Data JPA / Hibernate, Maven |
| Auth     | JWT (JJWT), BCrypt, role-based access control |
| Data     | PostgreSQL 16, Redis 7 (cache) |
| Docs     | OpenAPI 3 / Swagger UI (springdoc) |
| Infra    | Docker, Docker Compose |
| Tests    | JUnit 5, Mockito, Spring Boot Test, MockMvc, H2 |
| AI       | Gemini API (configurable, with a mock fallback) — added in Phase 2 |
| Frontend | React, Tailwind, Axios, React Router — added in a later phase |

## Repository layout

```
ai interview/
├── README.md                  ← you are here
├── docker-compose.yml         ← Postgres + Redis + backend
├── docs/
│   ├── architecture.md        ← layering, request flow, design decisions
│   ├── er-diagram.mermaid      ← ER diagram (all 7 modules)
│   └── database-schema.sql     ← complete PostgreSQL DDL (all modules)
└── backend/                   ← Spring Boot application
    ├── pom.xml
    ├── Dockerfile
    └── src/
        ├── main/java/com/aimock/interview/
        │   ├── config/        security-independent config (OpenAPI, Redis, JPA auditing)
        │   ├── security/      JWT + Spring Security
        │   ├── common/        base entity, ApiResponse, exceptions, audit
        │   ├── auth/          register / login / refresh / logout
        │   ├── user/          profile + admin user management
        │   └── bootstrap/     seed roles + admin
        └── test/java/...      unit + integration tests
```

## Prerequisites

- **JDK 21** (`java -version` should report 21)
- **Maven 3.9+** (or use the `mvnw` wrapper if you generate one)
- **Docker + Docker Compose** (for the one-command run)

## Quick start — Docker (recommended)

This builds the backend image and starts Postgres, Redis and the API together.

```bash
cd "ai interview"
cp backend/.env.example .env        # then edit secrets in .env
docker compose up --build
```

API: <http://localhost:8080> · Swagger UI: <http://localhost:8080/swagger-ui.html>

## Quick start — local (no Docker for the app)

1. Start Postgres and Redis (the compose file can do just these):

   ```bash
   docker compose up -d postgres redis
   ```

2. Export config (or rely on the dev defaults in `application.yml`):

   ```bash
   export JWT_SECRET=$(openssl rand -base64 48)
   export POSTGRES_USER=interview POSTGRES_PASSWORD=change-me-postgres POSTGRES_DB=interview_platform
   ```

3. Run the app (defaults to the `dev` profile):

   ```bash
   cd backend
   mvn spring-boot:run
   ```

On first boot the app seeds two roles (`ROLE_USER`, `ROLE_ADMIN`) and a bootstrap
admin account.

## Default admin credentials

| Email | Password |
|-------|----------|
| `admin@interview.local` | `Admin@12345` |

Override via `APP_ADMIN_EMAIL` / `APP_ADMIN_PASSWORD`. **Change these before any real deployment.**

## Configuration (environment variables)

| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_HOST`, `DB_PORT` | `localhost`, `5432` | PostgreSQL location |
| `POSTGRES_DB/USER/PASSWORD` | `interview_platform` / `interview` / `change-me-postgres` | DB credentials |
| `REDIS_HOST`, `REDIS_PORT` | `localhost`, `6379` | Redis location |
| `JWT_SECRET` | dev-only value | **Base64**, ≥256-bit HMAC key (`openssl rand -base64 48`) |
| `JWT_ACCESS_TOKEN_TTL` | `900` | Access token lifetime (seconds) |
| `JWT_REFRESH_TOKEN_TTL` | `604800` | Refresh token lifetime (seconds) |
| `APP_ADMIN_EMAIL/PASSWORD` | see above | Bootstrap admin |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | Allowed frontend origins |
| `GEMINI_API_KEY` | empty → mock AI | Gemini key (Phase 2) |

## API (Phase 1)

Public: `POST /api/v1/auth/register`, `/login`, `/refresh`, `/logout`
Authenticated: `GET|PUT /api/v1/users/me`, `POST /api/v1/users/me/change-password`
Admin only: `GET /api/v1/admin/users`, `GET|DELETE /api/v1/admin/users/{id}`,
`PATCH /api/v1/admin/users/{id}/status`, `PUT /api/v1/admin/users/{id}/roles`
Resume (auth): `POST /api/v1/resumes` (multipart `file`), `GET /api/v1/resumes`,
`GET /api/v1/resumes/{id}`, `POST /api/v1/resumes/{id}/analyze`, `DELETE /api/v1/resumes/{id}`
Interview (auth): `POST /api/v1/interviews`, `GET /api/v1/interviews`, `GET /api/v1/interviews/{id}`,
`POST /api/v1/interviews/questions/{questionId}/answers`, `POST /api/v1/interviews/{id}/complete`,
`POST /api/v1/interviews/{id}/abandon`, `DELETE /api/v1/interviews/{id}`

Every response uses a uniform envelope: `{ success, message, data, timestamp }`;
errors use `{ timestamp, status, error, message, path, fieldErrors }`.

### Example flow

```bash
# Register
curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"fullName":"Ada Lovelace","email":"ada@interview.local","password":"Str0ngPass!"}'

# Login -> copy data.accessToken
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"ada@interview.local","password":"Str0ngPass!"}'

# Call a protected endpoint
curl -s http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

In Swagger UI, click **Authorize** and paste the access token to try protected endpoints.

## Testing

```bash
cd backend
mvn test
```

Tests run against in-memory H2 with an in-memory cache — no PostgreSQL or Redis
needed. Coverage includes JWT issue/verify, the registration service (Mockito),
and a full MockMvc auth/RBAC flow.

## Database

The full data model for **all** modules already exists:

- [`docs/er-diagram.mermaid`](docs/er-diagram.mermaid) — render in any Mermaid viewer or GitHub
- [`docs/database-schema.sql`](docs/database-schema.sql) — 16 tables, relationships, indexes

In Phase 1 the schema is created by Hibernate (`ddl-auto=update`). For production,
switch to `ddl-auto=validate` and apply `database-schema.sql` via Flyway/Liquibase.

## Roadmap

1. ✅ **Phase 1** — Foundation, DB design, Auth + User (JWT, RBAC), Docker, Swagger, tests
2. ✅ **Phase 2** — Resume module: PDF upload, text extraction, AI skill analysis (Gemini + mock)
3. ✅ **Phase 3** — Interview module: AI question generation by skill/experience/difficulty, sessions, answers
4. ✅ **Phase 4** — Answer evaluation: AI scoring 0–10 with strengths/weaknesses/suggestions
5. Candidate analytics — overall/technical/communication/problem-solving + topic charts
6. Learning roadmap generator — weak-topic detection + resources + tracking
7. Admin dashboard — reports, analytics, candidate ranking
8. React + Tailwind frontend

See [`docs/architecture.md`](docs/architecture.md) for design details.
