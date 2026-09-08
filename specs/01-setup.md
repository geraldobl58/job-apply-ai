# SPEC 01 — Setup do projeto

> **Status:** Implemented
> **Depends on:** (nenhuma)
> **Date:** 2026-09-08
> **Objective:** Documentar, retroativamente, a estrutura inicial do monorepo (backend Spring Boot + frontend Next.js + Postgres via Docker) tal como implementada.

Spec retroativo — escrito depois da implementação, pra registro histórico. Não muda comportamento.

## Scope

**In:**

- Monorepo com `job-apply-ai-be/` (Java 21 + Spring Boot 4.1) e `job-apply-ai-fe/` (Next.js App Router), sem tooling compartilhado entre os dois.
- `docker-compose.yml` com três serviços: `job-apply-ai-db` (Postgres 16-alpine, porta `5632`), `job-apply-ai-keycloak-db` (Postgres, porta `5633`) e `keycloak-app` (Keycloak 24.0.1, porta `8280`).
- `application.yaml` com datasource Postgres, JPA (`ddl-auto: update`), bloco `spring.security.oauth2.resourceserver` e porta do servidor `8081`.
- `pom.xml` com as dependências de framework do projeto.

**Out of scope (para futuras specs):**

- Autenticação real — o Keycloak sobe no compose mas `spring-boot-starter-security` não está no `pom.xml`, então o bloco `oauth2.resourceserver` é inerte.
- CI/CD e deploy em produção.
- Migração de schema com Flyway (fica em `ddl-auto: update` por enquanto).

## Data model

Esta spec não introduz entidades — é setup de infraestrutura.

## Implementation plan

1. Repositório monorepo criado com `job-apply-ai-be/` e `job-apply-ai-fe/`.
2. `docker-compose.yml` configurado com `job-apply-ai-db` (Postgres 16-alpine, `${DB_PORT:-5632}:5432`, healthcheck via `pg_isready`), `job-apply-ai-keycloak-db` e `keycloak-app` (`start-dev`, `${KEYCLOAK_PORT:-8280}:8080`).
3. `application.yaml` configurado: `datasource.url=jdbc:postgresql://localhost:${DB_PORT:5632}/${DB_NAME:jobapplyaidb}`, `jpa.hibernate.ddl-auto=update`, `show-sql: true`, `security.oauth2.resourceserver.jwt.issuer-uri` apontando pro Keycloak local, `server.port=8081`.
4. `pom.xml` configurado com `spring-boot-starter-data-jpa`, `spring-boot-starter-quartz`, `spring-boot-starter-validation`, `spring-boot-starter-webflux`, `spring-boot-starter-webmvc`, `spring-boot-starter-restclient`, driver `postgresql`, `lombok`, `mapstruct` (+ `mapstruct-processor` no annotation processor path), `springdoc-openapi-starter-webmvc-ui`, `jsoup`; em `test` scope: `spring-boot-starter-data-jpa-test`, `-quartz-test`, `-validation-test`, `-webflux-test`, `-webmvc-test`, `spring-boot-testcontainers`, `testcontainers-junit-jupiter`, `testcontainers-postgresql`.
5. `./mvnw spring-boot:run` e `npm run dev` confirmados rodando localmente lado a lado.

## Acceptance criteria

- [x] `docker compose up -d` sobe `job-apply-ai-db`, `job-apply-ai-keycloak-db` e `keycloak-app` sem erro.
- [x] `./mvnw spring-boot:run` sobe a API na porta `8081`, conectada ao Postgres em `localhost:5632`.
- [x] `npm run dev` sobe o frontend Next.js.
- [x] `pom.xml` contém `spring-boot-starter-data-jpa`, `-webmvc`, `-restclient`, `-validation`, `mapstruct`, `jsoup`, `lombok`.

## Decisions

- **Yes:** Postgres na porta `5632` (não a `5432` default). Evita conflito com outra instância local de Postgres na máquina do dono.
- **Yes:** Keycloak sobe no `docker-compose` desde o início, mas sem `spring-boot-starter-security` no `pom.xml`. Decisão consciente de adiar auth pro momento do deploy (ver "Dívida técnica consciente" no roadmap).
- **Yes:** `ddl-auto: update` em vez de Flyway. Mais rápido pra prototipar num projeto single-user; troca planejada antes do primeiro deploy.

## Risks

| Risk | Mitigation |
|---|---|
| `ddl-auto: update` adiciona colunas mas nunca remove — já causou `null value in column "education" violates not-null` numa reestruturação do `Profile` | Aceito como dívida técnica consciente; trocar por Flyway antes do deploy ou quando incomodar o suficiente |

## What is **not** in this spec

- Autenticação real (Keycloak inerte).
- CI/CD, deploy em produção.
- Migração de schema com Flyway.

Cada um desses, se for implementado, entra em spec própria.
