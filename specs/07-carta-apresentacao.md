# SPEC 07 — Carta de apresentação gerada por IA

> **Status:** Implementado
> **Depends on:** SPEC 04, SPEC 06
> **Date:** 2026-09-09
> **Objective:** Gerar, sob demanda e por vaga, uma carta de apresentação em parágrafos via API da Claude, reaproveitando o `ClaudeClient` e persistindo na `Candidatura` já criada pelo currículo.

## Scope

**In:**

- Coluna nova `coverLetterContent` (TEXT, nullable) na entidade `Candidatura` já existente (SPEC 06) — sem tabela nova, sem FK nova.
- `application/dto/CoverLetterContentDTO.java` — `record CoverLetterContentDTO(List<String> paragraphs)`.
- `application/services/CoverLetterGenerationService` (+ interface `ICoverLetterGenerationImpl`) — monta prompt com `Profile` + `Job`, chama `ClaudeClient.generateJson` (mesma instância/config da SPEC 06), faz parse pra `CoverLetterContentDTO`.
- `POST /api/v1/application/{jobId}/generate-cover-letter` — gera (ou regenera, sobrescrevendo) a carta daquela vaga. Endpoint independente do `/generate` do currículo.
- Pré-requisito: a vaga precisa já ter uma `Candidatura` (currículo gerado pela SPEC 06). Sem isso, `404`.
- `GET /api/v1/application/{jobId}` (já existe, SPEC 06) passa a incluir `coverLetterContent` na resposta — `null` enquanto a carta não foi gerada.

**Out of scope (para futuras specs):**

- Validação/checklist determinístico sobre a carta (nada de `atsWarnings` pra ela nesta spec).
- Exportação da carta pra `.docx` — mesma decisão já tomada na SPEC 06 pro currículo, fica pra quando a Fila de Aprovação (Fase 5) precisar de preview real.
- Geração conjunta automática (currículo + carta no mesmo request) — os dois endpoints continuam independentes.
- Qualquer transição de `status` da `Candidatura` motivada pela carta — `status` continua controlado só pelo fluxo do currículo (`GERADA`).
- Edição manual da carta gerada, fila de aprovação — Fases 5/6.
- Retry automático em caso de falha da API da Claude.

## Data model

```java
// application/dto/CoverLetterContentDTO.java
record CoverLetterContentDTO(List<String> paragraphs) {}
```

```java
// application/entities/Candidatura.java — coluna nova
@Column(name = "cover_letter_content", columnDefinition = "TEXT")
private String coverLetterContent;   // JSON serializado de CoverLetterContentDTO; null ate a 1a geracao
```

```java
// application/dto/CandidaturaResponseDTO.java — campo novo
class CandidaturaResponseDTO {
    // ...campos existentes da SPEC 06...
    CoverLetterContentDTO coverLetterContent;   // null se a carta ainda nao foi gerada
}
```

Convenções (mesmas da SPEC 06):

- `coverLetterContent` grava a string JSON já serializada (`TEXT`, sem `jsonb` nativo — mesmo raciocínio do `resumeContent`).
- Cada item de `paragraphs` é um parágrafo completo, texto livre gerado pela IA — sem quebra de linha interna.

## Implementation plan

1. Adicionar a coluna `coverLetterContent` (nullable) em `application/entities/Candidatura.java`. `ddl-auto: update` adiciona a coluna sem migração manual.
2. Criar `application/dto/CoverLetterContentDTO.java`.
3. Adicionar o campo `coverLetterContent` em `application/dto/CandidaturaResponseDTO.java`.
4. Criar `application/services/impl/ICoverLetterGenerationImpl.java` — `CoverLetterContentDTO generate(Profile profile, Job job)`.
5. Criar `application/services/CoverLetterGenerationService.java` implementando a interface acima: prompt de sistema pedindo carta de apresentação profissional, em parágrafos (introdução, corpo relacionando skills/experiência do perfil com a descrição da vaga, fechamento), respondendo só com JSON `{"paragraphs":["string"]}`; monta o prompt de usuário com `Profile` (nome, headline, resumo, skills) + `Job` (título, empresa, descrição) — reaproveita a mesma estrutura de montagem de prompt da `ResumeGenerationService`, sem extrair abstração comum (specs independentes, mesmo padrão de duplicação já aceito no projeto).
6. Adicionar `generateCoverLetter(UUID jobId)` em `application/services/impl/IApplicationImpl.java`.
7. Implementar em `CandidaturaService`: busca `Candidatura` por `jobId` (`404` "Candidatura for job '{id}' not found — gere o curriculo antes da carta" se não existir), busca o único `Profile` (`404` se não existir), chama `CoverLetterGenerationService.generate(profile, candidatura.getJob())`, serializa e sobrescreve `coverLetterContent`, salva. Falha na chamada/parse da IA lança `AiGenerationException` (502) e não altera a `Candidatura`.
8. Atualizar `application/mapper/IApplicationMapper.java`: `@Mapping(target = "coverLetterContent", ignore = true)` + `@AfterMapping` que deserializa `coverLetterContent` só se não for `null` (mantém `null` na resposta se a carta nunca foi gerada).
9. Adicionar `POST /api/v1/application/{jobId}/generate-cover-letter` em `application/controllers/ApplicationController.java`, delegando pro `IApplicationImpl.generateCoverLetter`.

## Acceptance criteria

- [x] `POST /api/v1/application/{jobId}/generate-cover-letter` numa vaga com `Candidatura` existente preenche `coverLetterContent` com uma lista de parágrafos não vazia.
- [x] `POST /api/v1/application/{jobId}/generate-cover-letter` numa vaga **sem** `Candidatura` (currículo nunca gerado) devolve `404`.
- [x] Chamar `/generate-cover-letter` de novo pra mesma vaga sobrescreve `coverLetterContent` — não cria segunda `Candidatura`.
- [x] Gerar a carta não altera `resumeContent`, `atsWarnings` nem `status` da `Candidatura`.
- [x] `GET /api/v1/application/{jobId}` devolve `coverLetterContent: null` antes da geração, e o conteúdo gerado depois.
- [x] Falha na chamada à API da Claude (erro HTTP/rede) ou resposta que não parseia como JSON válido devolve `502` e **não** sobrescreve `coverLetterContent`. (mesmo caminho de erro do `/generate`, já validado na SPEC 06 — não reexecutado ao vivo nesta verificação)
- [x] `POST /generate` e `GET /{jobId}` da SPEC 06 continuam funcionando sem regressão.

## Decisions

- **Yes:** `coverLetterContent` como coluna nova na `Candidatura` existente, não tabela/entidade separada — reaproveita a relação 1:1 com `Job` já garantida pelo `job_id` UNIQUE (decisão do usuário).
- **No:** nova FK explícita pra `Profile` ou `Job` — mesmo raciocínio da SPEC 06 (single-user, `Profile` implícito).
- **Yes:** endpoint `POST /generate-cover-letter` separado do `/generate` do currículo — permite gerar só a carta sem regenerar o currículo, e vice-versa (decisão do usuário).
- **Yes:** `List<String> paragraphs` em vez de string única — mais fácil de validar/renderizar depois (`.docx` futuro), mesmo raciocínio estrutural do `ResumeContentDTO` (decisão do usuário).
- **No:** validação/`atsWarnings` pra carta nesta spec — carta de apresentação não tem checklist de ATS equivalente ao do currículo; fica de fora até haver necessidade concreta (decisão do usuário).
- **Yes:** exige `Candidatura` (currículo) já existente pra gerar a carta — reaproveita o fluxo e a chave `job_id`, evita criar uma `Candidatura` "vazia" só com carta (decisão do usuário).
- **Yes:** regenerar sobrescreve `coverLetterContent` — mesmo padrão do `resumeContent` na SPEC 06 (fluxo natural de "tentar de novo").
- **No:** mudar `status` da `Candidatura` ao gerar a carta — a carta é conteúdo adicional sobre uma candidatura já `GERADA`, não uma nova etapa do fluxo `coletada → gerada → ...`.
- **Yes:** reaproveitar `ClaudeClient`/`ClaudeConfig`/`ClaudeProperties` sem alteração — nenhuma dependência nova, mesmo padrão da SPEC 06.
- **No:** extrair um builder de prompt compartilhado entre `ResumeGenerationService` e `CoverLetterGenerationService` — os prompts têm formato de saída e instruções diferentes o bastante pra não valer a abstração agora.

## What is **not** in this spec

- Validação/checklist determinístico sobre a carta gerada.
- Exportação da carta pra `.docx`.
- Geração conjunta (currículo + carta num único request).
- Transição de `status` motivada pela carta.
- Fila de aprovação, edição manual da carta.
- Retry automático em falha da API da Claude.

Cada um desses, se for implementado, entra em spec própria.
