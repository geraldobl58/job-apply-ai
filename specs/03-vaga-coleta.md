# SPEC 03 — Vaga e coleta

> **Status:** Implemented
> **Depends on:** SPEC 01
> **Date:** 2026-09-08
> **Objective:** Coletar vagas de ATS com API aberta (Greenhouse, Lever), deduplicar por URL e expor CRUD completo, agendado via cron configurável.

Spec retroativo — escrito depois da implementação, pra registro histórico. Não muda comportamento.

## Scope

**In:**

- Entidade `Job`, `url` UNIQUE — chave de deduplicação do coletor.
- `common/scraping`: `RawJob` (record), `JobBoardClient` (interface), `GreenhouseClient`, `LeverClient`, `JobText` (HTML→texto, inferência de `WorkMode`), `CollectorProperties`, `ScrapingConfig`.
- `JobCollectorService` (orquestra fetch + dedupe + persist) e `JobCollectionScheduler` (`@Scheduled` cron, condicional a `collector.enabled=true`).
- `JobController`: CRUD completo + `POST /collect` + `POST /{id}/saved`.

**Out of scope (para futuras specs):**

- Matching/score real — `matchScore` fica `null` até a SPEC 04 rodar.
- Clients pras fontes que já existem no enum `JobSource` mas sem implementação (`JOBOT`, `VAGASPJ`, `OSTRIDER`, `GUN`, `XTEAM`, `ARC`, `UPWORK`, `WELLFOUND`) — reservadas pra uma eventual Fase 7.
- Coleta assíncrona.

## Data model

```java
// job/entities/Job.java
@Entity
@Table(name = "job",
  uniqueConstraints = @UniqueConstraint(name = "uk_job_url", columnNames = "url"),
  indexes = {
    @Index(name = "idx_job_source_external_id", columnList = "source, external_id"),
    @Index(name = "idx_job_created_at", columnList = "created_at"),
    @Index(name = "idx_job_match_score", columnList = "match_score")
  })
class Job {
  UUID id;
  String title;
  String company;
  String description;   // TEXT
  String url;            // UNIQUE, até 1000 chars — chave de deduplicação
  JobSource source;       // enum
  String externalId;      // id da vaga no ATS de origem; null se cadastrada a mão
  String location;
  WorkMode workMode;
  LocalDate postedAt;     // data de publicação informada pela fonte
  Double matchScore;      // null até a SPEC 04 rodar
  boolean saved;
  LocalDateTime createdAt;
  LocalDateTime updatedAt;
}
```

```java
// common/enums/JobSource.java
enum JobSource {
  GREENHOUSE, LEVER, JOBOT, VAGASPJ, OSTRIDER, GUN, XTEAM, ARC, UPWORK, WELLFOUND, MANUAL
}
// Só GREENHOUSE e LEVER têm JobBoardClient implementado nesta spec.

// common/scraping/RawJob.java — record imutável, nasce no client, morre no collector
record RawJob(
  String title, String company, String description, String url,
  JobSource source, String externalId, String location, WorkMode workMode, LocalDate postedAt
) {
  boolean isComplete(); // title/company/description/url não podem ser nulos/vazios
}

// common/scraping/JobBoardClient.java
interface JobBoardClient {
  JobSource source();
  List<RawJob> fetch(String board);
}

// common/scraping/CollectorProperties.java — @ConfigurationProperties("collector")
class CollectorProperties {
  boolean enabled = true;
  String cron = "0 0 7 * * *";
  int timeoutSeconds = 30;
  Board greenhouse; // { List<String> boards }
  Board lever;       // { List<String> boards }
}
```

Endpoints externos consumidos:

- Greenhouse: `GET https://boards-api.greenhouse.io/v1/boards/{board}/jobs?content=true`
- Lever: `GET https://api.lever.co/v0/postings/{board}?mode=json`

## Implementation plan

1. Criar entidade `Job` com `url` UNIQUE (`uk_job_url`) e os três índices acima.
2. Criar `JobRequestDTO`/`JobResponseDTO`, `IJobMapper` (`toEntity(JobRequestDTO)`, `toEntity(RawJob)`, `updateEntity`, `toResponse` — todos ignorando `matchScore`/`saved`/`id`/timestamps na entrada).
3. Criar `JobRepository` com `findAllUrls(): Set<String>` — uma query só pra saber tudo que já existe, em vez de um `SELECT` por vaga.
4. Criar `IJobImpl`/`JobService` (`create` lança `DuplicateResourceException` → 409 em url duplicada; `findAll`; `findSaved`; `findById`; `update`; `toggleSaved`; `delete`).
5. Criar `JobController` com `POST /collect`, `POST`, `GET`, `GET /saved`, `GET /{id}`, `PUT /{id}`, `POST /{id}/saved`, `DELETE /{id}`, todos em `/api/v1/job`.
6. Criar `common/scraping/RawJob` (record), `JobBoardClient` (interface `source()` + `fetch(board)`), `JobText` (`htmlToPlainText` via Jsoup — desescapa entidades HTML antes de extrair texto, senão tags sobram no matching; `parseWorkMode` heurística por palavra-chave; `truncate`).
7. Criar `GreenhouseClient` — captura `RestClientException` e devolve lista vazia (uma empresa fora do ar não derruba as outras), filtra por `RawJob::isComplete`.
8. Criar `LeverClient` — devolve array na raiz (não objeto com `jobs`), já entrega descrição em texto puro, usa `workplaceType` explícito com fallback pra heurística de texto.
9. Criar `CollectorProperties` (espelha o bloco `collector` do `application.yaml`) e `ScrapingConfig` (`RestClient` dedicado com timeout de conexão/leitura, herda os conversores Jackson da aplicação).
10. Criar `JobCollectorService` — injeta `List<JobBoardClient>` (Spring injeta todo `@Component` que implementa a interface), busca vagas de todos os boards configurados, deduplica contra `findAllUrls()`, salva só o novo, devolve `CollectionResultDTO(fetched, created, duplicates)`. Sem `@Transactional` no método inteiro — a busca HTTP não pode segurar uma conexão do pool.
11. Criar `JobCollectionScheduler` — `@ConditionalOnProperty("collector.enabled")`, `@Scheduled(cron = "${collector.cron}")`, captura `RuntimeException` pra não matar o agendamento numa falha isolada.

## Acceptance criteria

- [x] `POST /api/v1/job/collect` roda a coleta na hora e retorna `CollectionResultDTO` (`fetched`/`created`/`duplicates`).
- [x] Rodar a coleta duas vezes seguidas não duplica vagas.
- [x] `POST /api/v1/job` com `url` repetida retorna `409`.
- [x] Descrições coletadas não têm tags HTML residuais.
- [x] Vaga sem `title`/`company`/`description`/`url` é descartada antes de virar `INSERT` (`RawJob.isComplete()`).
- [x] `POST /api/v1/job/{id}/saved` alterna o campo `saved`.
- [x] Verificado em execução: 621 vagas coletadas em ~3s (612 Greenhouse + 9 Lever de 12 — 3 descartadas por virem sem descrição). Segunda rodada: `{"fetched":621,"created":0,"duplicates":621}`.

## Decisions

- **Yes:** `url` UNIQUE como chave de deduplicação. Mais simples que compor `(source, externalId)`, e cobre cadastro manual também.
- **Yes:** `RawJob` como record puro, sem JPA — os clients de scraping não conhecem persistência; quem persiste é o `JobCollectorService`, dentro da feature `job` (regra de dependência `feature → common`, nunca o contrário).
- **Yes:** coleta síncrona (`POST /collect` segura a requisição até acabar). Aceitável até ~10 boards; virar `@Async` é dívida técnica já documentada no roadmap.
- **Yes:** `matchScore` fica `null` até a SPEC 04 rodar — `Job` não calcula nada sozinho, só coleta.
- **Yes:** `JobSource` já lista fontes futuras (`JOBOT`, `VAGASPJ`, etc.) sem client implementado — o enum reserva o vocabulário; `boardsFor()` devolve lista vazia pra elas (`default -> List.of()` no switch do `JobCollectorService`).

## Risks

| Risk | Mitigation |
|---|---|
| Um ATS fora do ar derruba a coleta inteira | Cada client captura `RestClientException` e devolve lista vazia — falha de uma empresa não impede as outras |
| Coleta síncrona trava a thread do scheduler se muitos boards forem configurados | Timeout de 30s por request (`ScrapingConfig`); virar `@Async` é a mitigação planejada se passar de ~10 boards |

## What is **not** in this spec

- Matching/score (SPEC 04).
- Clients pras fontes já presentes no enum `JobSource` mas sem implementação.
- Coleta assíncrona.

Cada um desses, se for implementado, entra em spec própria.
