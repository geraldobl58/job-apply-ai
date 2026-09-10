# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Personal, single-user job-application automation tool (not commercial, no multi-tenancy). It collects job postings from ATS APIs (Greenhouse, Lever), scores them against a master profile, and will eventually generate tailored resumes/cover letters via the Claude API and manage an approval → send → track pipeline.

The full product spec, phased roadmap, and current progress live in `job-apply-ai-be/roadmap-job-apply-ai.md` — **read it before starting non-trivial work**, it is the source of truth for what phase the project is in and what's intentionally deferred (e.g. auth is not wired up yet; see "Dívida técnica consciente" in that file). It is written in Portuguese, as are most code comments.

This is a monorepo with two independently run apps, no shared tooling/workspace between them:

- `job-apply-ai-be/` — Java 21 + Spring Boot 4.1 API
- `job-apply-ai-fe/` — Next.js (App Router) frontend

## Backend (`job-apply-ai-be/`)

### Commands

```bash
./run.sh                        # run the API (port 8081) — sources .env first, then ./mvnw spring-boot:run
./mvnw spring-boot:run           # same, but .env must already be exported in the shell (ANTHROPIC_API_KEY etc. come back empty otherwise — 401 from Claude)
./mvnw test                     # run all tests
./mvnw test -Dtest=ClassName    # run a single test class
./mvnw test -Dtest=ClassName#methodName   # run a single test method
./mvnw compile                  # compile only

docker compose up -d            # Postgres (+ Keycloak, currently unused — see below)
```

Postgres runs on `${DB_PORT:-5632}` (not the default 5432) via `docker-compose.yml`. Copy `.env.example` to `.env` before first run. `application.yaml` defaults: `jdbc:postgresql://localhost:5632/jobapplyaidb`, server port `8081`.

### Architecture: package-by-feature, not Clean Architecture

Deliberate choice for a single-user personal project — simpler and faster than isolating domain from framework. JPA entities *are* the domain model directly (no separate entity↔domain mapper); request validation lives on the DTOs.

```
com.job_apply_ai_be.job_apply_ai/
├── common/              # cross-cutting, used by more than one feature
│   ├── ai/              # Claude API client (Phase 4, not built yet)
│   ├── config/          # JacksonConfig, etc.
│   ├── enums/           # enums shared across features (JobSource, WorkMode)
│   ├── exceptions/      # ApiException hierarchy + GlobalExceptionHandler
│   ├── scheduler/       # JobCollectionScheduler — only decides WHEN to collect
│   └── scraping/        # ATS HTTP clients — know nothing about JPA
│       ├── JobBoardClient    (interface: source() + fetch(board))
│       ├── GreenhouseClient, LeverClient
│       ├── RawJob            (record — normalized posting from any ATS)
│       └── JobText           (HTML → plain text, WorkMode inference)
├── profile/             # master résumé: Profile → Experience, Education
├── job/                 # collected postings (CRUD + collection)
└── application/         # Candidatura (application tracking) — not started
```

Each feature repeats the same shape: `controllers/`, `dto/`, `entities/`, `mapper/` (MapStruct), `repositories/`, `services/` (+ `impl/`).

**Dependency rule: `feature → common`, never the reverse.** This is why scraping clients return `RawJob` (a plain record) instead of the `Job` entity — persistence happens in `job/services/JobCollectorService`, inside the `job` feature. Enums used by more than one feature (`WorkMode` appears on both `Experience` and `Job`) live in `common/enums/` so they can't drift into meaning different things per feature.

### Spring Boot 4 gotchas (differ from most tutorials/training data)

- Jackson 3: import from `tools.jackson.*`, not `com.fasterxml.jackson.databind`. Default `SORT_PROPERTIES_ALPHABETICALLY` is now `true` — disabled in `common/config/JacksonConfig`. Annotations (`@JsonProperty`) still come from `com.fasterxml.jackson.annotation`.
- HTTP clients are split into their own starters: `RestClient.Builder` autoconfiguration requires `spring-boot-starter-restclient` explicitly (added in `pom.xml` for the scraping clients).

### Data model

- **Profile** — master résumé, `email` is UNIQUE. Owns `Experience` (`@OneToMany`, cascade + orphanRemoval; `endDate = null` means current job) and `Education`. `skills` is an `@ElementCollection<String>` — the profile side of matching.
- **Job** — collected posting. `url` is UNIQUE and is the collector's deduplication key. `matchScore` is null until Phase 3 matching runs.
- Both entity trees are edited with the Hibernate dirty-checking pattern: load inside `@Transactional`, mutate the managed entity, don't call `save()` redundantly. When replacing an `orphanRemoval` collection, `.clear()` + `.addAll()` — never `.setXxx()` on a new list instance, or Hibernate throws on flush.

### Known-inert config

`application.yaml` has a `spring.security.oauth2.resourceserver` block and `docker-compose.yml` runs a Keycloak container, but `spring-boot-starter-security` is **not** in `pom.xml` — the API currently has no authentication at all. This is intentional for local single-user use but is a hard blocker before any deployment (see roadmap "Dívida técnica consciente").

`ddl-auto: update` is used instead of a migration tool — Hibernate adds columns but never drops them, so a restructured entity can leave orphan columns/constraints behind.

## Frontend (`job-apply-ai-fe/`)

### Commands

```bash
npm run dev      # dev server (talks to API at NEXT_PUBLIC_API_URL, default http://localhost:8081)
npm run build
npm run lint
```

No test runner is configured yet despite `SKILLS.md` prescribing one (see caveat below).

### Current state and the SKILLS.md caveat

The app is at an early scaffold stage: shadcn/ui components, a dashboard shell/sidebar, and a single `ky` client in `src/config/api.ts` pointed at `NEXT_PUBLIC_API_URL`. There is no `src/features/` directory yet.

`SKILLS.md`, `SUBAGENTS.md`, and the `next dev`-generated `AGENTS.md` in this directory were carried over from another project's template (they refer to `crivo-be`, patients/professionals, tenant guards, Material UI — none of which exist here). Treat the **architectural pattern** in `SKILLS.md` as the intended convention for this project once features are built — layered `actions/ → hooks/ → http/` per feature under `src/features/<FeatureName>/`, Server Actions as the only place that reads the session and calls `http/`, `http/` as a pure layer that never touches `next/headers` and receives the access token as a parameter, no route-handler proxy under `app/api/**`, no ad-hoc `fetch`/`ky` instances outside `src/config/api.ts` — but mentally substitute "the Java API in `job-apply-ai-be`" for "crivo-be", and shadcn/Tailwind for the Material UI examples it shows (this project uses shadcn/ui + Tailwind v4, not MUI).

There is currently no auth/session layer in this frontend (matches the backend having none yet), so the Server Action session-reading pattern described in `SKILLS.md` doesn't apply until that's built.
