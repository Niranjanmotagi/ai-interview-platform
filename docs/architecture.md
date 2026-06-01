# Architecture Overview

AI-Powered Mock Interview & Candidate Analytics Platform — backend.

## Style

Layered / Clean Architecture with **package-by-feature**. Each feature module
(`auth`, `user`, later `resume`, `interview`, `evaluation`, `analytics`,
`roadmap`, `admin`) owns its own `domain`, `repository`, `dto`, `mapper`,
`service`, `controller` packages. Cross-cutting concerns live in `common`,
`security`, and `config`.

```
com.aimock.interview
├── InterviewPlatformApplication        # entry point
├── config/                             # OpenAPI, Redis cache, JPA auditing
├── security/                           # JWT, filters, Spring Security wiring
├── common/                             # shared building blocks
│   ├── entity/      Auditable base entity
│   ├── dto/         ApiResponse, PageResponse
│   ├── exception/   custom exceptions + GlobalExceptionHandler
│   └── audit/       AuditLog entity, repo, service, AuditorAware
├── bootstrap/                          # DataInitializer (seed roles + admin)
├── user/                               # User & Role domain, profile + admin mgmt
└── auth/                               # register / login / refresh / logout
```

## Dependency direction (Clean Architecture)

`controller → service (interface) → repository → domain`. Controllers never
touch entities directly; they speak DTOs. Services depend on repository
**interfaces** and on provider **interfaces** (e.g. the future `AiClient`),
never concrete infrastructure — this is the Dependency Inversion Principle and
is what lets us swap the real Gemini client for a mock with zero service
changes.

## Request flow (authenticated call)

```
HTTP request
  → JwtAuthenticationFilter          (validate Bearer token, build Authentication)
  → SecurityFilterChain authz        (URL rules + @PreAuthorize method security)
  → Controller                       (validate @RequestBody, map to command)
  → Service                          (business logic, @Transactional)
  → Repository (Spring Data JPA)     (persistence)
  → Mapper → DTO → ApiResponse       (uniform JSON envelope)
```

Errors are funnelled through `GlobalExceptionHandler` (`@RestControllerAdvice`)
into a single `ApiError` shape, so clients always get a predictable body.

## Security model

- Stateless JWT. Access token (~15 min) carries `sub` (email), `uid`, and
  `roles`. Refresh token is an opaque UUID persisted in `refresh_tokens` so it
  can be revoked (logout / rotation).
- RBAC via authorities `ROLE_USER` / `ROLE_ADMIN`. Enforced two ways:
  URL rules in `SecurityConfig` (`/api/v1/admin/**` → ADMIN) and method-level
  `@PreAuthorize` for fine-grained checks.
- Passwords hashed with BCrypt.

## Caching

Redis is the cache provider (`spring.cache.type=redis`). Read-heavy admin
queries (e.g. user lookups, analytics) use `@Cacheable`; writes evict. In the
test profile the cache type is `simple` (in-memory) so tests need no Redis.

## AI provider abstraction

`AiClient` interface with two implementations selected by configuration:
`GeminiAiClient` (real REST call, active when `GEMINI_API_KEY` is set) and
`MockAiClient` (deterministic sample data, the default). This keeps the whole
system runnable and testable without a key. Implemented in Phase 2 (`com.aimock.interview.ai`);
the same `AiClient` powers question generation, answer evaluation and roadmaps in Phases 3–6.

## Resume module (Phase 2)

Upload flow (`POST /api/v1/resumes`, multipart `file`):

1. Validate the upload is a PDF.
2. Extract text with Apache PDFBox (`ResumeTextExtractor`).
3. Store the bytes via `ResumeStorageService` (local disk now; swappable for S3/GCS).
4. Persist a `Resume` (status `PARSED`).
5. `ResumeAiAnalyzer` prompts the `AiClient` for skills, parses the JSON into
   `resume_skills`, sets `years_experience`, and marks the resume `ANALYZED`.
   If the AI call fails, the upload still succeeds with status `FAILED` and skills
   can be regenerated later via `POST /api/v1/resumes/{id}/analyze`.

All resume endpoints are user-scoped — a user only sees their own resumes,
enforced in the service through `findByIdAndUserId`.

## Interview & evaluation (Phases 3–4)

The full AI mock-interview loop, all user-scoped:

1. **Start** (`POST /api/v1/interviews`) — optionally references an analysed resume;
   `InterviewQuestionGenerator` prompts the `AiClient` (`QUESTION_GENERATION`) with the
   candidate's skills, role, experience and difficulty, and persists an `InterviewSession`
   with its `InterviewQuestion`s (status `IN_PROGRESS`).
2. **Answer** (`POST /api/v1/interviews/questions/{questionId}/answers`) — stores the
   `Answer`, then `AnswerEvaluator` calls the `AiClient` (`ANSWER_EVALUATION`) to produce a
   0–10 score plus technical/communication/problem-solving sub-scores and
   strengths/weaknesses/suggestions, persisted as an `AnswerEvaluation`. The evaluation is
   returned immediately.
3. **Complete** (`POST /api/v1/interviews/{id}/complete`) — averages the answer scores into
   `interview_sessions.overall_score` (this feeds Phase 5 analytics).

`referenceAnswer`/`keywords` are stored per question for grading but never exposed in the
candidate-facing `QuestionResponse`. Question generation and evaluation reuse the same
`AiClient` abstraction, so they run on the mock with no key and on Gemini when one is set.

## Phase roadmap

| Phase | Scope | Status |
|------|-------|--------|
| 1 | Foundation, full DB design, **Auth + User (JWT, RBAC)**, Docker, Swagger, tests | ✅ done |
| 2 | **Resume module** (PDF upload, text extraction, AI skill analysis) + AI provider abstraction | ✅ done |
| 3 | **Interview module** (AI question generation, sessions, answers) | ✅ done |
| 4 | **Answer evaluation** (AI scoring 0–10, strengths/weaknesses/suggestions) | ✅ done |
| 5 | Candidate analytics + topic performance | next |
| 6 | Learning roadmap generator | planned |
| 7 | Admin dashboard (reports, ranking) | planned |
| 8 | React + Tailwind frontend | planned |

The complete data model for **all** phases already exists in
[`database-schema.sql`](./database-schema.sql) and
[`er-diagram.mermaid`](./er-diagram.mermaid); later phases add the Java code on
top of tables that are already designed.
