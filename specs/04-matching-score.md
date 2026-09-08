# SPEC 04 — Matching e score de compatibilidade

> **Status:** Implementado
> **Depends on:** SPEC 02, SPEC 03
> **Date:** 2026-09-08
> **Objective:** Calcular e persistir um score de compatibilidade (%) entre o `Profile` e cada `Job` coletada, com limiar configurável via API e recálculo sob demanda.

## Scope

**In:**

- Entidade `MatchRule` com uma única linha (single-user), expondo o limiar percentual (padrão 50%).
- `MatchRuleController`: `GET /api/v1/match-rule` e `PUT /api/v1/match-rule` pra ler/editar o limiar.
- `MatchService` calculando o score: quantas `Profile.skills` normalizadas aparecem em `Job.description`, dividido pelo total de skills do perfil.
- Normalização de skills (lowercase, remoção de pontuação, mapa de sinônimos hardcoded no código — ex.: `"react.js"` = `"reactjs"` = `"react"`).
- Cálculo automático do `matchScore`:
  - ao criar uma `Job` nova via coleta (`JobCollectorService`);
  - ao criar uma `Job` nova via cadastro manual (`JobService.create`).
- `POST /api/v1/job/match` — recalcula o `matchScore` de **todas** as vagas existentes, sob demanda (ex.: depois de editar o `Profile`).
- Filtro em `GET /api/v1/job`: sem `minScore`, usa o limiar atual do `MatchRule` como padrão; com `?minScore=X`, usa o valor informado (`0` mostra tudo).

**Out of scope (para futuras specs):**

- Extração de skills a partir do texto da vaga (NLP) — a fórmula usa só as skills do perfil como base.
- Tabela de sinônimos editável via API/banco — fica hardcoded nesta spec.
- Deletar ou soft-deletar vagas abaixo do limiar — o limiar só filtra a listagem, nunca apaga nem marca a vaga.
- Recalculo automático disparado por `PUT /api/v1/profile` — o recálculo em massa é sempre manual (`POST /api/v1/job/match`), pra não acoplar a feature `profile` à `job`.
- Onde o score mora quando a `Candidatura` (SPEC futura de Fila de aprovação) existir — decisão adiada, ver seção "What is not in this spec".

## Data model

```java
// job/entities/MatchRule.java (id como UUID, mesmo padrão de Profile/Job)
@Entity
@Table(name = "match_rule")
class MatchRule {
  UUID id;                       // @GeneratedValue(GenerationType.UUID)
  Integer thresholdPercentage;   // 0-100, default 50
  LocalDateTime updatedAt;       // @UpdateTimestamp
}
```

Reaproveita `Job.matchScore` (já existe na entidade `Job`, tipo `Double`, nulo até este spec rodar). `MatchService` grava o percentual calculado nele (ex.: `66.0`). Fica **definitivamente** em `Job` — fecha a "decisão pendente" registrada no roadmap.

```java
// job/dto/MatchRuleResponseDTO.java, MatchRuleUpdateDTO.java
record MatchRuleResponseDTO(UUID id, Integer thresholdPercentage, LocalDateTime updatedAt) {}
record MatchRuleUpdateDTO(@NotNull @Min(0) @Max(100) Integer thresholdPercentage) {}
```

Convenções:

- `thresholdPercentage` é inteiro (0-100), não fração. `Job.matchScore` continua `Double`.
- Normalização de skill: `toLowerCase().replaceAll("[^a-z0-9+#]", "")`, seguido de um `Map<String, String>` de sinônimos aplicado depois da limpeza (ex.: `"reactjs" -> "react"`, `"react.js"` normaliza pra `"reactjs"` antes do map, resultando em `"react"`).
- `matchScore == null` (vaga nunca calculada — cenário só possível se ainda não existir nenhum `Profile`) **nunca** é filtrada pelo `minScore` padrão. Só filtra explicitamente com `?minScore=X` maior que zero.

## Implementation plan

1. Criar entidade `MatchRule` + `MatchRuleRepository` em `job/entities/` e `job/repositories/`.
2. Criar `job/services/SkillNormalizer` — método estático de normalização (lowercase + regex) e o `Map<String, String>` de sinônimos hardcoded.
3. Criar interface `IMatchImpl` (`job/services/impl/`) + `MatchService` (`job/services/`) implementando-a: `calculateScore(Job job)` busca o `Profile` único via `ProfileRepository.findAll().stream().findFirst()`, normaliza as skills, verifica ocorrência de cada uma na `description` normalizada da vaga, retorna `Double` = `(encontradas * 100.0) / total`. Se não existir `Profile`, retorna `null`.
4. Injetar `MatchService` em `JobCollectorService`: depois de persistir uma vaga nova, calcular e gravar `matchScore` nela antes do `save`.
5. Injetar `MatchService` em `JobService.create`: mesma lógica pro cadastro manual.
6. Criar `MatchRuleResponseDTO`, `MatchRuleUpdateDTO`, `IMatchRuleMapper` (MapStruct).
7. Criar interface `IMatchRuleImpl` + `MatchRuleService`: `getOrCreate()` (se a tabela estiver vazia, cria a linha default com `thresholdPercentage = 50`) e `update(MatchRuleUpdateDTO)`.
8. Criar `MatchRuleController` com `GET /api/v1/match-rule` e `PUT /api/v1/match-rule`. Testável isoladamente via `curl`.
9. Adicionar `minScore` opcional em `GET /api/v1/job` (`JobController` → `JobService.findAll(Integer minScore)` → `JobRepository`): sem parâmetro, usa `MatchRuleService.getOrCreate().thresholdPercentage`; presente, usa o valor informado. Em ambos os casos, `matchScore == null` não é filtrado.
10. Criar `POST /api/v1/job/match` (`JobController` → novo método em `JobService`, usando `MatchService`) que recalcula `matchScore` de todas as `Job` existentes e devolve a contagem de vagas atualizadas.

## Acceptance criteria

- [x] `MatchRule` tem uma linha default com `thresholdPercentage = 50` na primeira chamada de `GET /api/v1/match-rule`.
- [x] `PUT /api/v1/match-rule` com `{"thresholdPercentage": 70}` atualiza o valor e reflete em `GET /api/v1/match-rule`.
- [x] `POST /api/v1/job/collect` preenche `matchScore` em todas as vagas novas criadas na coleta.
- [x] `POST /api/v1/job` (cadastro manual) preenche `matchScore` na vaga criada.
- [x] `"React.js"` no perfil casa com `"ReactJS"` na descrição da vaga (normalização/sinônimo funcionando).
- [x] `GET /api/v1/job` sem `minScore` só retorna vagas com `matchScore >= thresholdPercentage` atual (mais as com `matchScore == null`, se houver).
- [x] `GET /api/v1/job?minScore=0` retorna todas as vagas, inclusive as abaixo do limiar.
- [x] `POST /api/v1/job/match` recalcula o `matchScore` de todas as vagas existentes (ex.: depois de editar o `Profile` via `PUT /api/v1/profile`, chamar esse endpoint atualiza os scores).
- [x] Uma vaga com `matchScore` abaixo do limiar continua existindo no banco — não é deletada nem marcada.

## Decisions

- **Yes:** `Job.description` pura como única fonte de comparação (sem pesar o título separadamente). Simples, sem precisar extrair skills da vaga.
- **No:** extrair uma lista de skills da vaga antes de comparar (NLP). Mais preciso, mas exige um passo que não existe ainda.
- **Yes:** sinônimos de skills hardcoded num `Map` Java. Lista pequena e estável nesta fase; CRUD de sinônimos seria overengineering agora.
- **No:** tabela `SkillSynonym` no banco. Só compensa se a lista crescer ou mudar com frequência.
- **Yes:** `matchScore` fica definitivamente em `Job`. App é single-user (um `Profile` só), fecha a decisão pendente do roadmap.
- **Yes:** `MatchRule` em linha única no banco, editável via `GET`/`PUT /api/v1/match-rule`. Runtime-configurável sem redeploy.
- **No:** limiar em `application.yaml`/env var. Exigiria restart pra ajustar um número que muda com frequência.
- **Yes:** vaga abaixo do limiar fica no banco, só é filtrada da listagem por padrão (`minScore`). Preserva a dedupe por `url` e o histórico de coleta.
- **No:** deletar ou marcar (`discarded: boolean`) a vaga abaixo do limiar. Arriscaria recriação no próximo cron (dedupe é por `url`) e perde o registro de que já foi vista.
- **Yes:** recálculo automático só roda logo após a coleta e o cadastro manual (vagas novas). Recálculo em massa (`POST /api/v1/job/match`) é sempre manual, disparado pelo usuário depois de editar o `Profile`.
- **No:** `ProfileService.update` disparar o recálculo de todas as vagas automaticamente. Acoplaria a feature `profile` à `job` (regra de dependência do projeto é `feature → common`, nunca feature → feature) e poderia ficar lento com a base crescendo.
- **Yes:** `matchScore == null` nunca é filtrado pelo `minScore` padrão. Evita esconder vagas coletadas antes de existir um `Profile`.

## Risks

| Risk | Mitigation |
|---|---|
| Mapa de sinônimos hardcoded fica incompleto/desatualizado, gerando `matchScore` impreciso pra skills não mapeadas | Revisar e expandir a lista periodicamente; comentário no código apontando onde adicionar novos sinônimos |
| `POST /api/v1/job/match` percorre todas as vagas (hoje ~621) recalculando uma a uma — pode ficar lento se a base crescer muito | Aceitável hoje; se passar de alguns milhares de vagas, mover pra `@Async`, mesma dívida técnica já prevista pra coleta |
| Sem nenhum `Profile` cadastrado, `matchScore` fica `null` indefinidamente | Comportamento esperado (não é erro) — `MatchService.calculateScore` retorna `null` e `minScore` não filtra vagas nulas |

## What is **not** in this spec

- Extração de skills da própria descrição da vaga (NLP).
- Tabela de sinônimos editável via API.
- Deletar ou soft-deletar vagas abaixo do limiar.
- Recálculo automático disparado por mudança no `Profile` (é sempre manual, via `POST /api/v1/job/match`).
- Onde o `matchScore` mora quando `Candidatura` existir (SPEC futura de Fila de aprovação).

Cada um desses, se for implementado, entra em spec própria.
