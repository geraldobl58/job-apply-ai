# SPEC 09 — Fila de aprovação

> **Status:** Implementado
> **Depends on:** SPEC 06, SPEC 07
> **Date:** 2026-09-09
> **Objective:** Implementar as transições de status da `Candidatura` (`submit`, `approve`, `discard`, aprovação em lote) e a listagem filtrada por status, fechando o backend da Fase 5 do roadmap.

## Scope

**In:**

- `POST /api/v1/application/{jobId}/submit` — move `GERADA → AGUARDANDO_APROVACAO`. `409` se o status atual não for `GERADA`.
- `POST /api/v1/application/{jobId}/approve` — move `AGUARDANDO_APROVACAO → APROVADA`. `409` se o status atual não for `AGUARDANDO_APROVACAO`.
- `POST /api/v1/application/{jobId}/discard` — move **qualquer status atual** `→ DESCARTADA`, sem guarda de precondição (mesma redação do roadmap: "descartada a qualquer momento").
- `POST /api/v1/application/approve-batch` — recebe uma lista explícita de `jobId`s, tenta `approve` em cada um, best-effort (não aborta o lote inteiro se algum item falhar); devolve quais foram aprovados e quais falharam com o motivo.
- `GET /api/v1/application` — lista todas as `Candidatura`s; com `?status=X` (`CandidaturaStatus`), filtra só as nesse status.
- Todas as ações de transição (`submit`/`approve`/`discard`) devolvem `404` se a vaga não tiver `Candidatura` (mesmo padrão já usado em `generateCoverLetter`/`findByJobId`).

**Out of scope (para futuras specs):**

- Edição manual do conteúdo do currículo/carta gerados — o roadmap menciona "editar" na Fase 5, mas é edição de conteúdo, não transição de status; fica pra spec própria se for adiante.
- `ENVIADA` e `RESPONDIDA` — pertencem à Fase 6 (envio/tracking), fora desta spec.
- UI de fila de aprovação no frontend — esta spec cobre só o backend.
- Renomear `Candidatura`/`CandidaturaStatus` pra inglês — decisão deliberada de deixar a SPEC 08 por último; esta spec usa os nomes que já existem hoje no código. **Nota:** quando a SPEC 08 for implementada, o plano dela vai precisar ser revisado pra também cobrir os arquivos novos criados aqui (`InvalidStatusTransitionException`, os novos métodos de `CandidaturaService`, os novos DTOs de batch).
- Notificação/e-mail ao aprovar ou descartar — não existe integração de notificação no projeto ainda.

## Data model

Esta spec não introduz entidade nova — só transições sobre a `Candidatura` já existente (SPEC 06/07) e DTOs novos pra requisição/resposta em lote.

```java
// common/exceptions/InvalidStatusTransitionException.java
public class InvalidStatusTransitionException extends ApiException {
    public InvalidStatusTransitionException(String message) {
        super(HttpStatus.CONFLICT, message);   // 409
    }
}
```

```java
// application/dto/ApproveBatchRequestDTO.java
record ApproveBatchRequestDTO(@NotEmpty List<UUID> jobIds) {}

// application/dto/BatchApprovalResultDTO.java
record BatchApprovalResultDTO(
    List<UUID> approved,
    List<BatchApprovalErrorDTO> failed
) {}

// application/dto/BatchApprovalErrorDTO.java
record BatchApprovalErrorDTO(UUID jobId, String reason) {}
```

Convenção: `reason` em `BatchApprovalErrorDTO` é a mensagem da exceção capturada (`"Candidatura for job '...' not found"` ou `"Cannot approve from status GERADA..."`), sem código estruturado — mesmo nível de simplicidade das outras mensagens de erro do projeto.

## Implementation plan

1. Criar `common/exceptions/InvalidStatusTransitionException.java` (`409`, mesmo padrão de `DuplicateResourceException`).
2. Criar `application/dto/ApproveBatchRequestDTO.java`, `BatchApprovalResultDTO.java`, `BatchApprovalErrorDTO.java`.
3. Adicionar `submit(UUID jobId)`, `approve(UUID jobId)`, `discard(UUID jobId)`, `approveBatch(ApproveBatchRequestDTO request)` e `findAll(CandidaturaStatus status)` em `application/services/impl/IApplicationImpl.java`.
4. Implementar `submit`/`approve` em `CandidaturaService`: busca a `Candidatura` (404), valida o status atual (`GERADA` pro `submit`, `AGUARDANDO_APROVACAO` pro `approve` — senão `InvalidStatusTransitionException`), atualiza o `status`, salva.
5. Implementar `discard` em `CandidaturaService`: busca a `Candidatura` (404), seta `status = DESCARTADA` sem checar o status atual, salva.
6. Implementar `approveBatch` em `CandidaturaService`: itera `request.jobIds()`, chama a mesma lógica interna do `approve` por item dentro de um `try/catch` que captura `ApiException`, acumulando sucesso em `approved` e falha (com `getMessage()`) em `failed`. Cada item é uma transação própria (`@Transactional` por item, não um único `@Transactional` pro lote inteiro) — um item que falha não desfaz os que já foram aprovados antes dele.
7. Implementar `findAll(CandidaturaStatus status)` em `CandidaturaService`: `status == null` → `candidaturaRepository.findAll()`; senão, novo método `findByStatus` no `CandidaturaRepository`.
8. Adicionar os endpoints em `ApplicationController`: `POST /{jobId}/submit`, `POST /{jobId}/approve`, `POST /{jobId}/discard`, `POST /approve-batch`, `GET` (com `@RequestParam(required = false) CandidaturaStatus status`).

## Acceptance criteria

- [ ] `POST /{jobId}/submit` numa `Candidatura` em `GERADA` move pra `AGUARDANDO_APROVACAO`.
- [ ] `POST /{jobId}/submit` numa `Candidatura` que não está em `GERADA` devolve `409`.
- [ ] `POST /{jobId}/approve` numa `Candidatura` em `AGUARDANDO_APROVACAO` move pra `APROVADA`.
- [ ] `POST /{jobId}/approve` numa `Candidatura` que não está em `AGUARDANDO_APROVACAO` (ex.: ainda em `GERADA`) devolve `409`.
- [ ] `POST /{jobId}/discard` funciona a partir de `GERADA`, `AGUARDANDO_APROVACAO` **e** `APROVADA`, sempre movendo pra `DESCARTADA`.
- [ ] `POST /{jobId}/submit`, `/approve` e `/discard` devolvem `404` se a vaga não tiver `Candidatura`.
- [ ] `POST /approve-batch` com uma lista de 3 `jobId`s onde 1 é inválido (404) e 1 está em status errado (409) aprova os 2 válidos e reporta os 2 outros em `failed`, sem abortar o lote.
- [ ] `GET /api/v1/application?status=AGUARDANDO_APROVACAO` retorna só as `Candidatura`s nesse status.
- [ ] `GET /api/v1/application` sem `status` retorna todas, independente do status.

## Decisions

- **Yes:** endpoint explícito `submit` (`GERADA → AGUARDANDO_APROVACAO`) em vez de a `Candidatura` já nascer em `AGUARDANDO_APROVACAO` — permite gerar/regenerar currículo e carta livremente (SPEC 06/07) antes de formalmente entrar na fila.
- **Yes:** `approve` exige `AGUARDANDO_APROVACAO` (`409` caso contrário) — reforça a regra de negócio "aprovação sempre com prévia, nunca envia sem revisão manual" do roadmap.
- **Yes:** `discard` sem guarda de status, funciona de qualquer estado — replica literalmente a redação do roadmap ("descartada a qualquer momento").
- **Yes:** `approve-batch` recebe uma lista explícita de `jobId`s (não "aprova tudo que está na fila agora") — mantém a decisão deliberada por item; evita aprovar algo que mudou de status entre a listagem na UI e o clique do usuário.
- **Yes:** `approve-batch` é best-effort, item por item, não all-or-nothing — um `jobId` inválido ou em status errado não deve travar a aprovação dos outros itens do lote.
- **No:** endpoint de edição manual do conteúdo gerado — é feature de edição de conteúdo, não de transição de status; fora do escopo desta spec.
- **No:** nomes em inglês pros novos identificadores — decisão de manter a nomenclatura atual (`Candidatura`) até a SPEC 08 rodar por último; evita retrabalho de rename no meio da implementação desta spec.
- **No:** notificação (e-mail/webhook) ao aprovar ou descartar — não existe integração de notificação no projeto.

## Risks

| Risk | Mitigation |
|---|---|
| `approve-batch` com muitos ids pode ficar lento (loop sequencial, uma transação por item) | Aceitável no volume atual (single-user, dezenas de candidaturas); se crescer, mover pra `@Async` é a mesma dívida técnica já prevista pra outras operações em massa do projeto |
| Usuário chama `discard` sem querer numa `Candidatura` já `APROVADA`, sem confirmação no backend | Aceito como limitação do MVP — confirmação de intenção é responsabilidade da futura UI (Fase 5), não do backend |
| SPEC 08 (rename) esquecer de cobrir os arquivos novos desta spec quando for implementada | Nota já registrada no "Out of scope" desta spec; revisar o plano da SPEC 08 antes de rodar `/spec-impl 08-...` |

## What is **not** in this spec

- Edição manual do currículo/carta gerados.
- Transições `ENVIADA`/`RESPONDIDA` (Fase 6).
- UI de fila de aprovação.
- Rename `Candidatura`/`CandidaturaStatus` pra inglês (SPEC 08, deliberadamente por último).
- Notificação ao aprovar/descartar.

Cada um desses, se for implementado, entra em spec própria.
