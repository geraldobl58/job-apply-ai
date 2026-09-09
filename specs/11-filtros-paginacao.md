# SPEC 11 — Filtros e paginação em `GET /api/v1/job` e `GET /api/v1/application`

> **Status:** Implementado
> **Depends on:** SPEC 04, SPEC 05, SPEC 09
> **Date:** 2026-09-09
> **Objective:** Paginar `GET /api/v1/job` e `GET /api/v1/application` com `Page<T>` nativo do Spring Data, adicionar filtros novos em `job` (`saved`, `company`, `source`, `workMode`) e ordenação restrita a um conjunto seguro de campos nos dois.

## Scope

**In:**

- `GET /api/v1/job` e `GET /api/v1/application` passam a devolver `Page<T>` (envelope padrão do Spring Data: `content`, `totalElements`, `totalPages`, `number`, `size`, ...) em vez de `List<T>` — **muda o formato de resposta dos dois GETs**.
- Query params novos nos dois: `page` (default `0`), `size` (default `20`, teto `100`), `sortBy` (enum travado por endpoint), `direction` (`ASC`/`DESC`, default `DESC`).
- `GET /api/v1/job` ganha filtros novos: `saved` (`true`/`false`), `company` (contains, case-insensitive), `source` (`JobSource`), `workMode` (`WorkMode`) — somados aos já existentes `minScore`, `remoteOnly`.
- `GET /api/v1/job/saved` é **removido** — vira `GET /api/v1/job?saved=true`.
- Ordenação restrita a um enum pequeno por endpoint (não aceita nome de campo livre): `job` permite `CREATED_AT`, `MATCH_SCORE`, `POSTED_AT`, `TITLE`; `application` permite `CREATED_AT`, `UPDATED_AT`, `STATUS`.
- Parâmetros de filtro/paginação de cada endpoint agrupados num DTO próprio (`JobSearchParamsDTO`, `CandidaturaSearchParamsDTO`) — assinatura dos métodos de serviço já estava ficando grande demais pra continuar como parâmetros soltos.

**Out of scope (para futuras specs):**

- Busca full-text (ex.: keyword na `description` da vaga) — filtro por `company` é só `LIKE`, não é busca textual de verdade.
- Filtro novo em `GET /api/v1/application` além do `status` que já existe — esta spec só empacota o que já existe em paginação/ordenação, não adiciona dimensão de filtro nova nesse endpoint.
- Paginação em `GET /api/v1/job/{id}` ou `GET /api/v1/application/{jobId}` — são endpoints de item único, não fazem sentido paginados.
- Cursor-based pagination — offset-based (`page`/`size`) é suficiente pro volume atual (centenas de vagas, dezenas de candidaturas).
- Qualquer mudança no frontend — ele ainda não consome nenhum desses endpoints (scaffold vazio), então não há client pra migrar.

## Data model

Não muda entidade nenhuma — só DTOs de request/resposta e assinatura de repository/service.

```java
// job/dto/JobSortField.java
public enum JobSortField { CREATED_AT, MATCH_SCORE, POSTED_AT, TITLE }

// job/dto/JobSearchParamsDTO.java
public record JobSearchParamsDTO(
    Integer minScore,
    Boolean remoteOnly,
    Boolean saved,
    String company,
    JobSource source,
    WorkMode workMode,
    int page,
    int size,
    JobSortField sortBy,
    Sort.Direction direction
) {}
```

```java
// application/dto/CandidaturaSortField.java
public enum CandidaturaSortField { CREATED_AT, UPDATED_AT, STATUS }

// application/dto/CandidaturaSearchParamsDTO.java
public record CandidaturaSearchParamsDTO(
    CandidaturaStatus status,
    int page,
    int size,
    CandidaturaSortField sortBy,
    Sort.Direction direction
) {}
```

Convenções:

- `Sort.Direction` é o enum nativo do Spring Data (`org.springframework.data.domain.Sort.Direction`) — reaproveitado direto no DTO em vez de recriar um equivalente, já que Spring Data já é dependência do projeto e o binding de `?direction=DESC` funciona de graça no `@RequestParam`.
- `sortBy`/`direction` viram um `Sort.by(direction, propertyName)` montado no service (um `switch` mapeando o enum pro nome real da propriedade JPA) — nunca um nome de campo cru vindo da query string. É isso que evita o 500 de propriedade inexistente se o client mandar um `sort` arbitrário.
- `size` é limitado em `[1, 100]` e `page` em `[0, ∞)` — o service faz o clamp (sem validação que rejeita com erro, só ajusta silenciosamente pro limite mais próximo).
- Comportamento de `minScore` continua igual (SPEC 04): se não informado, usa o limiar atual do `MatchRule`.

## Implementation plan

1. Criar `job/dto/JobSortField.java` e `job/dto/JobSearchParamsDTO.java`.
2. Estender `JobRepository`: adicionar `saved`, `company`, `source`, `workMode` como condições opcionais no `@Query` JPQL existente (mesmo padrão `(:param IS NULL OR ...)` já usado pra `minScore`/`remoteOnly`), trocar a assinatura pra receber `Pageable` e devolver `Page<Job>` em vez de `List<Job>`. Remover o `order by` fixo do JPQL (a ordenação passa a vir do `Pageable`). Remover `findBySavedTrueOrderByCreatedAtDesc` (fica órfão).
3. Atualizar `IJobImpl`: `findAll(JobSearchParamsDTO params)` devolvendo `Page<JobResponseDTO>`; remover `findSaved`.
4. Implementar em `JobService`: resolve o `minScore` efetivo (igual já faz hoje), monta o `Sort` a partir de `sortBy`/`direction`, clampa `page`/`size`, monta `PageRequest`, chama o repository, `Page<Job>.map(jobMapper::toResponse)`. Remover o metodo `findSaved`.
5. Atualizar `JobController`: `GET /api/v1/job` ganha os `@RequestParam` novos (`saved`, `company`, `source`, `workMode`, `page`, `size`, `sortBy`, `direction`), monta o `JobSearchParamsDTO` e chama o service. Remover `GET /api/v1/job/saved`.
6. Criar `application/dto/CandidaturaSortField.java` e `application/dto/CandidaturaSearchParamsDTO.java`.
7. Estender `CandidaturaRepository`: trocar `findByStatus(CandidaturaStatus status)` por `findByStatus(CandidaturaStatus status, Pageable pageable)` devolvendo `Page<Candidatura>` (derived query paginada, suportada nativamente pelo Spring Data). O caso `status == null` usa o `findAll(Pageable)` que o `JpaRepository` já devolve de graça.
8. Atualizar `IApplicationImpl`: `findAll(CandidaturaSearchParamsDTO params)` devolvendo `Page<CandidaturaResponseDTO>`.
9. Implementar em `CandidaturaService`: monta o `Sort`/`PageRequest` (mesmo padrão do `JobService`), chama `findByStatus(status, pageable)` ou `findAll(pageable)` conforme `status == null`, `Page<Candidatura>.map(applicationMapper::toResponse)`.
10. Atualizar `ApplicationController`: `GET /api/v1/application` ganha os `@RequestParam` novos (`page`, `size`, `sortBy`, `direction`), monta o `CandidaturaSearchParamsDTO` e chama o service.

## Acceptance criteria

- [x] `GET /api/v1/job` sem `page`/`size` devolve a primeira página (20 itens) no envelope `Page` do Spring Data (`content`, `totalElements`, `totalPages`, etc.).
- [x] `GET /api/v1/job?page=1&size=5` devolve a segunda página com 5 itens.
- [x] `GET /api/v1/job?size=99999` é clampado pro teto de 100, não devolve tudo de uma vez.
- [x] `GET /api/v1/job?saved=true` devolve só as vagas salvas (equivalente ao antigo `/saved`, que deixa de existir — a rota antiga cai em `GET /{id}` e devolve `400` por falha de parse do UUID, não `404`; comportamento aceitável, a rota velha não existe mais de nenhuma forma).
- [x] `GET /api/v1/job?company=stripe` filtra por substring, case-insensitive.
- [x] `GET /api/v1/job?source=GREENHOUSE` e `?workMode=REMOTE` filtram corretamente.
- [x] `GET /api/v1/job?sortBy=MATCH_SCORE&direction=ASC` ordena pelo score crescente.
- [x] `GET /api/v1/job?sortBy=NAOEXISTE` devolve `400` (enum inválido), nunca `500`.
- [x] `minScore` sem informar continua usando o limiar atual do `MatchRule` (comportamento da SPEC 04 preservado).
- [x] `GET /api/v1/application` sem `status` pagina todas; com `?status=AGUARDANDO_APROVACAO`/`?status=DESCARTADA` pagina só as desse status.
- [x] `GET /api/v1/application?sortBy=STATUS&direction=ASC` ordena corretamente.
- [x] Todos os outros endpoints de `job`/`application` (criação, detalhe por id, transições de status, export `.docx`) continuam funcionando sem regressão.

## Decisions

- **Yes:** `Page<T>` nativo do Spring Data, não um envelope customizado — zero código extra, é o padrão idiomático (recomendação aceita pelo usuário). Aceita que isso muda o formato de resposta dos dois `GET`s.
- **Yes:** consolidar `GET /api/v1/job/saved` em `?saved=true` no endpoint principal, removendo a rota separada — já estamos mexendo nos filtros, evita manter dois caminhos pra mesma coisa (recomendação aceita pelo usuário).
- **Yes:** adicionar `company`, `source`, `workMode` como filtros novos em `job` — aproveitando o refactor (recomendação aceita pelo usuário).
- **No:** filtro novo em `application` além do `status` já existente — não foi pedido, mantém o escopo desta spec só em paginação/ordenação pra esse endpoint.
- **Yes:** ordenação travada num enum pequeno por endpoint, nunca nome de campo livre — evita `500` por `PropertyReferenceException` se o client mandar um `sort` inválido; enum inválido já devolve `400` de graça via binding do Spring (mesmo padrão que `status`/`source`/`workMode` como enum de query param) (recomendação aceita pelo usuário).
- **Yes:** agrupar os parâmetros em `JobSearchParamsDTO`/`CandidaturaSearchParamsDTO` — a lista de parâmetros passou de 2 (`minScore`, `remoteOnly`) pra até 10; um DTO evita uma assinatura de método gigante.
- **No:** `Pageable` vindo com binding automático do Spring (`?sort=campo,direction`) — a ideia é justamente não confiar em nome de campo livre vindo da query string; `page`/`size` são `@RequestParam` simples, `sortBy`/`direction` viram `Sort` montado no service.
- **No:** cursor-based pagination — volume atual (centenas de vagas) não justifica a complexidade.
- **No:** busca full-text na `description` — fora de escopo, `company` continua sendo o único filtro textual, via `LIKE`.

## Risks

| Risk | Mitigation |
|---|---|
| Mudar `List` pra `Page` quebra qualquer script/teste manual que já espere um array puro na resposta | Aceitável agora — frontend ainda não consome esses endpoints; scripts de teste manual (curl) usados nas specs anteriores precisam ser ajustados, mas não há client de produção afetado |
| `size` muito grande ainda gera uma query pesada mesmo com o teto de 100 | Teto de 100 é suficiente pro volume atual (centenas de vagas); revisitar se a base crescer bem além disso |
| Remover `GET /api/v1/job/saved` pode surpreender se alguém já tiver esse link salvo em algum lugar (Swagger bookmark, etc.) | Projeto é single-user, sem client externo de produção; o próprio Swagger UI já reflete a rota nova depois do deploy |

## What is **not** in this spec

- Busca full-text.
- Filtro novo em `GET /api/v1/application` além de `status`.
- Paginação nos endpoints de item único.
- Cursor-based pagination.
- Qualquer mudança no frontend.

Cada um desses, se for implementado, entra em spec própria.
