# SPEC 12 — Marcar candidatura como enviada e como respondida (Fase 6)

> **Status:** Implementado
> **Depends on:** SPEC 09
> **Date:** 2026-09-10
> **Objective:** Adicionar as transições manuais `APPROVED → SENT` e `SENT → RESPONDED` na `JobApplication`, com timestamp de quando cada uma aconteceu, fechando a Fase 6 (Envio e tracking) do roadmap sem tentar automatizar o envio de fato pra nenhum ATS.

## Why this spec exists

O roadmap descreve a Fase 6 como "envio automatizado das candidaturas aprovadas", mas Greenhouse e Lever não expõem API pública de submissão de candidatura — só leitura de vagas (`GET .../jobs`, `GET .../postings`). Automatizar o envio de verdade exigiria uma integração diferente por empresa/ATS, fora do escopo de uma ferramenta pessoal single-user. Esta spec reinterpreta "envio" como **o usuário aplica por fora** (com o `.docx` já exportado pela SPEC 10) **e marca manualmente** que aplicou — o app só passa a rastrear isso.

## Scope

**In:**

- `POST /api/v1/application/{jobId}/mark-sent` — move `APPROVED → SENT`, preenche `sentAt` com o timestamp atual. `409` se o status atual não for `APPROVED`.
- `POST /api/v1/application/{jobId}/mark-responded` — move `SENT → RESPONDED`, preenche `respondedAt` com o timestamp atual. `409` se o status atual não for `SENT`.
- Dois campos novos em `JobApplication`: `sentAt` e `respondedAt` (`LocalDateTime`, nullable), expostos em `JobApplicationResponseDTO`.
- `GET /api/v1/application?status=SENT` e `?status=RESPONDED` já funcionam sem mudança de código — o filtro por `status` da SPEC 11 é genérico sobre o enum `JobApplicationStatus`, que já reserva esses dois valores.

**Out of scope (para futuras specs):**

- Qualquer automação real de envio pra um ATS (upload de arquivo, preenchimento de formulário) — não existe API pública pra isso hoje.
- Subtipo de resposta (entrevista marcada, rejeição, oferta) — `RESPONDED` fica genérico; se precisar diferenciar, é campo/enum novo em spec própria.
- Tabela de histórico de transições dedicada — os timestamps (`sentAt`, `respondedAt`, mais o `updatedAt` que já existe) bastam pra "saber quando" cada coisa aconteceu.
- Endpoint pra desfazer `SENT`/`RESPONDED` — as transições são de mão única, mesmo padrão de `submit`/`approve`. Erro de clique se resolve descartando (`discard`) e gerando uma `JobApplication` nova se precisar.
- Qualquer mudança no frontend — o Job Hub já tem a coluna "Enviada" no Kanban esperando por isso, mas o botão que dispara `mark-sent`/`mark-responded` fica pra uma spec de frontend própria.
- Restringir `discard` depois de `SENT`/`RESPONDED` — o comportamento atual ("qualquer status → `DISCARDED`, sem precondição") continua valendo sem mudança.
- Sort novo por `sentAt`/`respondedAt` em `GET /api/v1/application` — os três `sortBy` existentes (`CREATED_AT`, `UPDATED_AT`, `STATUS`) continuam bastando.

## Data model

Não introduz entidade nova — dois campos a mais em `JobApplication` (mesmo padrão de `createdAt`/`updatedAt`, só que preenchidos manualmente no service, não via `@CreationTimestamp`/`@UpdateTimestamp`):

```java
// application/entities/JobApplication.java
@Column(name = "sent_at")
private LocalDateTime sentAt;

@Column(name = "responded_at")
private LocalDateTime respondedAt;
```

Convenções:

- Os dois ficam `null` até a respectiva transição acontecer — `sentAt == null` significa "ainda não marcada como enviada", nunca "enviada às 00:00".
- Setados no service com `LocalDateTime.now()` no momento exato da transição, seguindo o padrão de dirty-checking do projeto (entidade gerenciada dentro de `@Transactional`, sem `save()` redundante).
- `JobApplicationResponseDTO` ganha os mesmos dois campos, mapeamento direto no `IApplicationMapper` (igual `createdAt`/`updatedAt` já são mapeados hoje).

## Implementation plan

1. Adicionar `sentAt` e `respondedAt` (`LocalDateTime`, nullable) em `JobApplication.java`. Sistema continua rodando normalmente — colunas novas ficam `null` em todas as linhas existentes (Hibernate `ddl-auto: update` adiciona as colunas).
2. Adicionar `sentAt` e `respondedAt` em `JobApplicationResponseDTO.java` e no mapeamento do `IApplicationMapper`.
3. Implementar `markSent(UUID jobId)` em `IApplicationImpl`/`JobApplicationService`: busca a `JobApplication` (404 via o `findOrThrow` já existente), valida `status == APPROVED` (409 com mensagem no mesmo padrão de `submit`/`approve` caso contrário), seta `status = SENT` e `sentAt = LocalDateTime.now()`.
4. Implementar `markResponded(UUID jobId)`: mesmo padrão — valida `status == SENT` (409 caso contrário), seta `status = RESPONDED` e `respondedAt = LocalDateTime.now()`.
5. Adicionar os dois endpoints em `ApplicationController`: `POST /{jobId}/mark-sent` e `POST /{jobId}/mark-responded`, devolvendo `JobApplicationResponseDTO` com `ResponseEntity.status(HttpStatus.OK)`, mesmo padrão de `submit`/`approve`.
6. Verificar manualmente via `curl`: gerar → submeter → aprovar → `mark-sent` → `mark-responded`, conferindo `sentAt`/`respondedAt` no JSON de resposta a cada passo, e `409` ao chamar `mark-sent`/`mark-responded` fora de ordem (ex.: `mark-responded` numa `JobApplication` ainda `APPROVED`).

## Acceptance criteria

- [ ] `POST /{jobId}/mark-sent` numa `JobApplication` com status `APPROVED` muda pra `SENT` e preenche `sentAt` com o timestamp atual.
- [ ] `POST /{jobId}/mark-sent` numa `JobApplication` que não está `APPROVED` devolve `409`.
- [ ] `POST /{jobId}/mark-responded` numa `JobApplication` com status `SENT` muda pra `RESPONDED` e preenche `respondedAt` com o timestamp atual.
- [ ] `POST /{jobId}/mark-responded` numa `JobApplication` que não está `SENT` devolve `409`.
- [ ] `GET /api/v1/application?status=SENT` e `?status=RESPONDED` filtram corretamente, sem precisar de mudança de código no filtro (SPEC 11).
- [ ] `JobApplicationResponseDTO` passa a incluir `sentAt` e `respondedAt` (`null` até a respectiva transição acontecer).
- [ ] `discard` continua funcionando sem precondição em qualquer status, incluindo `SENT` e `RESPONDED` (comportamento herdado, sem mudança).
- [ ] Nenhuma regressão nos endpoints existentes (`generate`, `generate-cover-letter`, `submit`, `approve`, `approve-batch`, `resume.docx`, `cover-letter.docx`).

## Decisions

- **Yes:** transições manuais via botão/endpoint ("marcar como enviada"/"marcar resposta recebida"), não integração automática com ATS — Greenhouse/Lever não expõem API pública de submissão de candidatura; automatizar de verdade exigiria integração própria por empresa, fora do escopo de ferramenta pessoal (recomendação aceita pelo usuário).
- **Yes:** `RESPONDED` genérico, sem subtipo de resposta — mantém o escopo pequeno; diferenciar entrevista/rejeição/oferta vira spec própria se fizer falta (recomendação aceita pelo usuário).
- **Yes:** `sentAt`/`respondedAt` como colunas simples na própria `JobApplication`, sem tabela de histórico dedicada — suficiente pra "saber quando", evita infraestrutura nova pra um requisito que hoje é só timestamp (recomendação aceita pelo usuário).
- **Yes:** transições de mão única, sem endpoint de desfazer — mesmo padrão de `submit`/`approve`; erro de clique se resolve via `discard` (recomendação aceita pelo usuário).
- **No:** bloquear `discard` depois de `SENT`/`RESPONDED` — mantém o comportamento atual (qualquer status → `DISCARDED`, sem precondição); não foi pedida uma trava nova aqui.
- **No:** mudança no frontend nesta spec — é só backend; o botão que dispara `mark-sent`/`mark-responded` no Job Hub fica pra uma spec de frontend própria.
- **No:** `sortBy` novo por `sentAt`/`respondedAt` — não foi pedido, os três existentes (`CREATED_AT`, `UPDATED_AT`, `STATUS`) continuam bastando.

## Risks

| Risk | Mitigation |
|---|---|
| `SENT` só reflete o que o usuário clicou, não uma confirmação real da empresa/ATS de que a candidatura chegou | Aceitável — é uma ferramenta pessoal de auto-registro, não um sistema de confirmação de terceiros; documentado aqui pra não ser lido como garantia de entrega |
| Usuário clica `mark-sent`/`mark-responded` errado e não tem como desfazer | Mitigado pelo `discard`, que continua disponível em qualquer status; se precisar "reabrir", o caminho é descartar e gerar uma `JobApplication` nova pra aquela vaga |

## What is **not** in this spec

- Automação real de envio pra um ATS.
- Subtipos de resposta (entrevista/rejeição/oferta).
- Tabela de histórico de transições dedicada.
- Endpoint pra desfazer `SENT`/`RESPONDED`.
- Mudança no frontend (botões de UI pra disparar essas transições).
- Restrição nova em `discard` depois de `SENT`/`RESPONDED`.
- `sortBy` novo por `sentAt`/`respondedAt`.

Cada um desses, se for implementado, entra em spec própria.
