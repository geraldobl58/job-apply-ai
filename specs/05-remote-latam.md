# SPEC 05 — Filtro de remote elegível pra LATAM/Brasil

> **Status:** Implementado
> **Depends on:** SPEC 03, SPEC 04
> **Date:** 2026-09-08
> **Objective:** Detectar por heurística de texto se uma vaga REMOTE aceita candidatos do Brasil/LATAM, salvar o resultado em `Job` e permitir filtrar por isso em `GET /api/v1/job`.

## Scope

**In:**

- `JobText.parseRemoteEligibility(WorkMode, String...)` — heurística por palavra-chave sobre `location` + `description`, só avaliada quando `workMode == REMOTE`.
- Novo campo `Job.remoteEligibleLatam` (`Boolean`, aceita `null`): `true` = achou sinal de que aceita Brasil/LATAM/worldwide; `false` = achou sinal de restrição geográfica (ex.: "US only"); `null` = não é REMOTE, ou é REMOTE mas nenhum sinal foi encontrado (incerto).
- Cálculo automático ao criar uma `Job` nova, nos dois pontos de entrada (coleta e cadastro manual) — mesmo padrão do `matchScore`.
- `POST /api/v1/job/reprocess-region` — recalcula `remoteEligibleLatam` de todas as vagas existentes, a partir do `location`/`description` já salvos (não recoleta nada).
- Filtro opcional `GET /api/v1/job?remoteOnly=true` — quando `true`, além do filtro de `minScore` já existente, só retorna vagas com `remoteEligibleLatam = true`.

**Out of scope (para futuras specs):**

- Detecção de país específico dentro de LATAM (ex.: "só Argentina") — o filtro é binário: elegível pra região LATAM/Brasil ou não.
- Editar a lista de palavras-chave via API/banco — fica hardcoded no código, mesmo padrão do mapa de sinônimos da SPEC 04.
- Aplicar a heurística em vagas HYBRID/ONSITE — `location` já é a fonte da verdade pra essas, não faz sentido geográfico "remote elegível" nelas.
- Recalcular `remoteEligibleLatam` automaticamente quando `workMode` de uma vaga muda via `PUT /api/v1/job/{id}` — é sempre via `POST /api/v1/job/reprocess-region`, sob demanda.

## Data model

```java
// job/entities/Job.java — campo novo
@Column(name = "remote_eligible_latam")
private Boolean remoteEligibleLatam; // null = nao avaliado ou REMOTE sem sinal claro
```

```java
// common/scraping/JobText.java — metodo novo
// Prioridade: EXCLUDE vence INCLUDE (mais conservador — nao promete "aceita Brasil"
// quando o texto tambem tem sinal de restricao geografica).
private static final List<String> EXCLUDE_KEYWORDS = List.of(
    "us only", "u.s. only", "usa only", "united states only", "us-based only",
    "must be based in the us", "must be located in the united states",
    "uk only", "united kingdom only", "eu only", "europe only", "emea only",
    "canada only", "within the united states"
);

private static final List<String> INCLUDE_KEYWORDS = List.of(
    "latam", "latin america", "america latina", "américa latina",
    "brazil", "brasil", "south america",
    "worldwide", "anywhere", "global", "any location"
);

public static Boolean parseRemoteEligibility(WorkMode workMode, String... candidates) {
    if (workMode != WorkMode.REMOTE) {
        return null;
    }
    String combined = normalizeForSearch(candidates); // join com espaco, lowercase, ignora null
    if (EXCLUDE_KEYWORDS.stream().anyMatch(combined::contains)) {
        return false;
    }
    if (INCLUDE_KEYWORDS.stream().anyMatch(combined::contains)) {
        return true;
    }
    return null;
}
```

```java
// job/dto/JobResponseDTO.java — campo novo
private Boolean remoteEligibleLatam;

// job/dto/RegionReprocessResultDTO.java — novo, mesmo estilo de MatchResultDTO
public record RegionReprocessResultDTO(int updated) {}
```

Convenções:

- `remoteEligibleLatam` nunca é setável pelo cliente (`IJobMapper` ignora em todos os `toEntity`/`updateEntity`, igual `matchScore`).
- Comparação por substring simples (`String.contains`), sem tokenização — mesma limitação já aceita e documentada na SPEC 04 pro `SkillNormalizer`.

## Implementation plan

1. Adicionar `remoteEligibleLatam` (`Boolean`) em `Job` (entidade).
2. Adicionar `JobText.parseRemoteEligibility(WorkMode, String...)` com as listas `EXCLUDE_KEYWORDS`/`INCLUDE_KEYWORDS` hardcoded e o helper de normalização.
3. Injetar a chamada em `JobCollectorService.persistNew()`: depois de `job.setMatchScore(...)`, `job.setRemoteEligibleLatam(JobText.parseRemoteEligibility(job.getWorkMode(), job.getLocation(), job.getDescription()))`.
4. Mesma chamada em `JobService.create()`, na mesma posição relativa ao `matchScore`.
5. Adicionar `remoteEligibleLatam` em `JobResponseDTO`; em `IJobMapper`, adicionar `@Mapping(target = "remoteEligibleLatam", ignore = true)` nos três métodos que já ignoram `matchScore`.
6. Criar `job/dto/RegionReprocessResultDTO.java`.
7. Adicionar `JobRepository.findAllByMinScoreAndRemoteOnly(double minScore, boolean remoteOnly)` (substitui `findAllByMinScore`, mesma lógica de `matchScore`/`null` + `and (:remoteOnly = false or j.remoteEligibleLatam = true)`).
8. Atualizar `IJobImpl`/`JobService.findAll` pra `findAll(Integer minScore, Boolean remoteOnly)`; adicionar `reprocessRegion(): RegionReprocessResultDTO` (busca todas as `Job`, recalcula `remoteEligibleLatam` de cada uma via `JobText.parseRemoteEligibility`, salva em lote, devolve a contagem — mesmo formato do `recalculateScores`).
9. Atualizar `JobController`: `@RequestParam(required = false) Boolean remoteOnly` em `GET /api/v1/job`; novo `POST /api/v1/job/reprocess-region`.

## Acceptance criteria

- [x] Uma vaga `HYBRID`/`ONSITE` sempre tem `remoteEligibleLatam = null`, mesmo com "Brazil" na `location`.
- [x] Uma vaga `REMOTE` com "US only" na `location` ou `description` recebe `remoteEligibleLatam = false`.
- [x] Uma vaga `REMOTE` com "LATAM", "Brazil"/"Brasil" ou "worldwide" recebe `remoteEligibleLatam = true`.
- [x] Uma vaga `REMOTE` que tenha os dois sinais ao mesmo tempo (ex.: "US only, exceptions for LATAM") recebe `remoteEligibleLatam = false` (exclude vence include).
- [x] Uma vaga `REMOTE` sem nenhum sinal geográfico recebe `remoteEligibleLatam = null` (incerta, não é tratada como `false`).
- [x] `POST /api/v1/job/collect` e `POST /api/v1/job` (manual) preenchem `remoteEligibleLatam` na hora da criação.
- [x] `POST /api/v1/job/reprocess-region` recalcula `remoteEligibleLatam` de todas as vagas já existentes e devolve `{"updated": N}`.
- [x] `GET /api/v1/job?remoteOnly=true` só retorna vagas com `remoteEligibleLatam = true` (combinado com o filtro de `minScore` já existente).
- [x] `GET /api/v1/job` sem `remoteOnly` continua com o comportamento atual (não filtra por região).

## Decisions

- **Yes:** heurística por palavra-chave hardcoded em `location` + `description`, mesmo espírito do mapa de sinônimos da SPEC 04. Sem API de ATS manda essa informação estruturada — não tem outra fonte.
- **No:** integrar com algum serviço externo de geo/NLP pra isso. Overengineering pra um app pessoal single-user.
- **Yes:** campo novo `Job.remoteEligibleLatam` calculado na criação (coleta e cadastro manual), igual `matchScore`. Filtro rápido via query, sem reprocessar texto a cada `GET`.
- **No:** calcular on-the-fly a cada `GET /api/v1/job` (`LIKE` em `location`/`description`). Mais lento conforme a base cresce, e a SPEC 04 já estabeleceu o padrão "computa na escrita, filtra na leitura".
- **Yes:** `EXCLUDE` vence `INCLUDE` quando os dois sinais aparecem juntos. Mais conservador — melhor `false`/incerto do que prometer "aceita Brasil" errado.
- **Yes:** `Boolean` nulável (3 estados: `true`/`false`/`null`) em vez de um `enum` dedicado. Mesma lógica de "incerto = null" já usada em `matchScore` (SPEC 04) e em `JobText.parseWorkMode` (SPEC 03) — não introduz um vocabulário novo pra um caso que já tem esse padrão no projeto.
- **Yes:** `POST /api/v1/job/reprocess-region` como endpoint sob demanda pro backfill das vagas já existentes — mesmo padrão do `POST /api/v1/job/match` da SPEC 04.
- **No:** recalcular `remoteEligibleLatam` automaticamente quando `workMode` muda via `PUT /api/v1/job/{id}`. Editar manualmente uma vaga é raro; o reprocess sob demanda já resolve.

## Risks

| Risk | Mitigation |
|---|---|
| Lista de palavras-chave hardcoded fica incompleta — descrições que dizem "remote (Americas)" ou usam gírias regionais não batem com nada e ficam `null` | Aceitável: `null` não exclui a vaga do `GET /api/v1/job` padrão, só fica de fora do `?remoteOnly=true`. Revisar a lista periodicamente, mesmo espírito do risco de sinônimos da SPEC 04 |
| Falso positivo: descrição menciona "we have offices in Brazil" sem ser sobre elegibilidade remota | Aceito como limitação da heurística por substring; se acontecer com frequência, é sinal pra migrar pra uma spec de extração mais precisa (fora de escopo aqui) |

## What is **not** in this spec

- Detecção de país específico dentro de LATAM.
- Lista de palavras-chave editável via API/banco.
- Heurística aplicada em vagas HYBRID/ONSITE.
- Recalculo automático disparado por edição manual de uma vaga (`PUT /api/v1/job/{id}`).

Cada um desses, se for implementado, entra em spec própria.
