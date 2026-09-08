# SPEC 06 — Currículo gerado por IA

> **Status:** Implementado
> **Depends on:** SPEC 02, SPEC 03, SPEC 04
> **Date:** 2026-09-08
> **Objective:** Gerar, sob demanda e por vaga, um currículo em JSON estruturado via API da Claude a partir do `Profile` e da `Job`, validar contra um subconjunto determinístico do checklist de ATS, e persistir numa `Candidatura` nova.

## Scope

A Fase 4 do roadmap (geração de conteúdo) foi dividida: esta spec cobre só o currículo. Carta de apresentação fica pra SPEC 07 (reaproveita o `ClaudeClient` daqui).

**In:**

- `common/ai`: `ClaudeClient` (via `RestClient`, mesmo padrão do `GreenhouseClient`/`LeverClient`) chamando `POST https://api.anthropic.com/v1/messages` com o modelo `claude-sonnet-5`.
- Entidade `Candidatura` (feature nova `application/`) — vínculo com `Job` (`job_id` UNIQUE, um currículo vigente por vaga), `status`, `resumeContent` (JSON serializado), `atsWarnings`.
- `POST /api/v1/application/{jobId}/generate` — gera (ou regenera, sobrescrevendo) o currículo daquela vaga.
- `GET /api/v1/application/{jobId}` — devolve a `Candidatura` salva.
- Validação determinística de um subconjunto do checklist de ATS (o que dá pra checar em JSON, sem arquivo renderizado ainda): seções padrão presentes e não vazias, datas em `MM/yyyy`, skills da vaga presentes no texto gerado. Resultado vira `atsWarnings`, nunca bloqueia a criação da `Candidatura`.
- Mover `SkillNormalizer` de `job/services/` pra `common/matching/` — agora duas features (`job` e `application`) precisam dele.

**Out of scope (para futuras specs):**

- Geração de carta de apresentação (SPEC 07).
- Exportar o currículo pra `.docx` (arquivo baixável) — só faz sentido quando a Fila de Aprovação (Fase 5) precisar de um preview real.
- Itens do checklist de ATS que só existem num arquivo renderizado: layout de coluna única, ausência de tabelas/imagens, dado crítico em header/footer, nome de arquivo padronizado.
- "Abreviações grafadas por extenso na primeira menção" — não é verificável com regra determinística simples, fica de fora.
- Fila de aprovação, edição manual do currículo gerado, e qualquer transição de `status` além de `GERADA` (Fases 5/6).
- Geração em lote automática pra todas as vagas com match — geração é sempre manual, por vaga.
- Retry automático em caso de falha da API da Claude.

## Data model

```java
// application/entities/CandidaturaStatus.java
// Vocabulario completo do roadmap ja incluido (mesmo raciocinio do JobSource
// na SPEC 03: reserva o enum agora, evita migracao de schema nas Fases 5/6).
// Esta spec so atribui GERADA — os demais valores ainda nao tem transicao.
public enum CandidaturaStatus {
    COLETADA, GERADA, AGUARDANDO_APROVACAO, APROVADA, ENVIADA, RESPONDIDA, DESCARTADA
}

// application/entities/Candidatura.java
@Entity
@Table(name = "candidatura", uniqueConstraints =
    @UniqueConstraint(name = "uk_candidatura_job", columnNames = "job_id"))
class Candidatura {
    UUID id;                    // @GeneratedValue(UUID)
    Job job;                    // @ManyToOne, obrigatorio, UNIQUE — 1 candidatura vigente por vaga
    CandidaturaStatus status;    // @Enumerated(STRING)
    String resumeContent;        // TEXT — JSON serializado de ResumeContentDTO
    List<String> atsWarnings;    // @ElementCollection, tabela candidatura_ats_warning
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
```

```java
// application/dto/ResumeContentDTO.java — usado tanto pro parse da resposta
// da IA quanto pra resposta da API (mesmo schema, sem duplicar em dois lugares)
record ResumeContentDTO(
    String headline,
    String summary,
    List<String> skills,
    List<ResumeExperienceDTO> experiences,
    List<ResumeEducationDTO> educations
) {}
record ResumeExperienceDTO(String title, String company, String startDate, String endDate, List<String> bullets) {}
record ResumeEducationDTO(String institution, String degree, String period) {}

// application/dto/CandidaturaResponseDTO.java
@Data
class CandidaturaResponseDTO {
    UUID id;
    UUID jobId;
    CandidaturaStatus status;
    ResumeContentDTO resumeContent;   // deserializado de volta, nao a string crua
    List<String> atsWarnings;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
```

```java
// common/ai/ClaudeProperties.java — @ConfigurationProperties("claude")
class ClaudeProperties {
    String apiKey;              // ${ANTHROPIC_API_KEY:}
    String model = "claude-sonnet-5";
    int maxTokens = 4096;
    int timeoutSeconds = 60;
}

// common/ai/dto/ — DTOs de wire da Anthropic Messages API (snake_case via @JsonProperty)
record ClaudeMessage(String role, String content) {}
record ClaudeMessageRequest(String model, @JsonProperty("max_tokens") int maxTokens, String system, List<ClaudeMessage> messages) {}
record ClaudeContentBlock(String type, String text) {}
record ClaudeMessageResponse(List<ClaudeContentBlock> content) {}

// common/ai/ClaudeClient.java
class ClaudeClient {
    // Chama /v1/messages, extrai content[0].text. Lanca AiGenerationException
    // se a resposta vier vazia ou a chamada falhar.
    String generateJson(String systemPrompt, String userPrompt);
}
```

```java
// common/exceptions/AiGenerationException.java
public class AiGenerationException extends ApiException {
    public AiGenerationException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
```

Convenções:

- `resumeContent` grava a string JSON já serializada (`TEXT`, sem `jsonb` nativo — não precisamos consultar dentro do JSON nesta spec, evita mapeamento extra do Hibernate).
- `startDate`/`endDate`/`period` em `ResumeExperienceDTO`/`ResumeEducationDTO` são `String` no formato `MM/yyyy` (texto livre gerado pela IA, validado depois pelo checklist — não é `LocalDate`, porque a IA pode devolver "Present"/"Atual" no `endDate`).

## Implementation plan

1. Mover `SkillNormalizer` de `job/services/SkillNormalizer.java` pra `common/matching/SkillNormalizer.java`; atualizar o import em `job/services/MatchService.java`.
2. Criar `common/exceptions/AiGenerationException.java` (502).
3. Criar `common/ai/ClaudeProperties.java` (`@ConfigurationProperties("claude")`) e o bloco `claude` em `application.yaml` (`api-key: ${ANTHROPIC_API_KEY:}`, `model: claude-sonnet-5`, `max-tokens: 4096`, `timeout-seconds: 60`); adicionar `ANTHROPIC_API_KEY` no `.env.example`.
4. Criar os DTOs de wire em `common/ai/dto/` (`ClaudeMessage`, `ClaudeMessageRequest`, `ClaudeContentBlock`, `ClaudeMessageResponse`).
5. Criar `common/ai/ClaudeConfig.java` (`RestClient` bean: `baseUrl` da Anthropic, headers `x-api-key`/`anthropic-version`, timeout) e `common/ai/ClaudeClient.java` (`generateJson`, com o passo de tirar cercas de markdown \`\`\`json/\`\`\` da resposta antes de devolver).
6. Criar a feature `application/`: `entities/CandidaturaStatus.java`, `entities/Candidatura.java`, `repositories/CandidaturaRepository.java` (`Optional<Candidatura> findByJobId(UUID)`).
7. Criar `application/dto/ResumeContentDTO.java` (+ `ResumeExperienceDTO`, `ResumeEducationDTO`) e `application/dto/CandidaturaResponseDTO.java`.
8. Criar `application/services/ResumeGenerationService` (monta o prompt com `Profile` + `Job` + instrução de responder só com JSON válido nesse schema, chama `ClaudeClient`, faz `objectMapper.readValue` da resposta pra `ResumeContentDTO`; erro de chamada ou parse joga `AiGenerationException`).
9. Criar `application/services/AtsChecklistValidator` (`List<String> validate(ResumeContentDTO, Job, Profile)`): seções não vazias, datas casando `MM/yyyy`, skills do `Profile` que batem na `Job.description` (via `SkillNormalizer`, reaproveitando a lógica da SPEC 04) presentes no texto gerado.
10. Criar `application/mapper/IApplicationMapper` (Candidatura → CandidaturaResponseDTO, deserializando `resumeContent`).
11. Criar `application/services/CandidaturaService` (+ interface `IApplicationImpl`): `generate(UUID jobId)` — busca `Job` (404 se não existir) e o único `Profile` (404 se não existir ainda), chama `ResumeGenerationService` + `AtsChecklistValidator`, sobrescreve a `Candidatura` existente do `job` ou cria uma nova, status `GERADA`; `findByJobId(UUID)` — 404 se ainda não foi gerada.
12. Criar `application/controllers/ApplicationController`: `POST /api/v1/application/{jobId}/generate`, `GET /api/v1/application/{jobId}`.

## Acceptance criteria

- [x] `POST /api/v1/application/{jobId}/generate` numa vaga sem `Candidatura` cria uma nova, `status = GERADA`.
- [x] O `resumeContent` devolvido tem `headline`, `summary`, `skills`, `experiences` (com `bullets`) e `educations` preenchidos.
- [x] Chamar `/generate` de novo pra mesma vaga sobrescreve o conteúdo — continua existindo só 1 `Candidatura` pra aquele `job_id` (constraint UNIQUE não duplica).
- [x] Uma vaga cujo currículo gerado não bate alguma regra (ex.: data fora de `MM/yyyy`, skill da vaga ausente no texto) ainda assim cria/atualiza a `Candidatura`, com `atsWarnings` preenchido.
- [x] Um currículo que passa em todas as regras tem `atsWarnings` vazio.
- [x] `GET /api/v1/application/{jobId}` devolve a `Candidatura` salva; devolve `404` se a vaga nunca foi processada.
- [x] `POST /generate` pra um `jobId` inexistente devolve `404`.
- [x] Falha na chamada à API da Claude (erro HTTP/rede) ou resposta que não parseia como JSON válido devolve `502` e **não** cria nem sobrescreve a `Candidatura`.
- [x] `SkillNormalizer` movido pra `common/matching/` continua funcionando no matching da SPEC 04 (nenhuma regressão no `POST /api/v1/job/match` ou no cálculo automático de `matchScore`).

## Decisions

- **Yes:** SPEC 06 cobre só currículo; carta de apresentação vira SPEC 07, reaproveitando o `ClaudeClient` daqui. A Fase 4 inteira era grande demais pra uma spec só.
- **Yes:** `Candidatura` nasce nesta spec, referenciando só `Job` (`Profile` fica implícito — mesmo padrão já usado pelo `MatchService` na SPEC 04, já que só existe 1 `Profile`).
- **No:** FK explícita pra `Profile` em `Candidatura`. Redundante enquanto o app for single-user.
- **Yes:** geração sempre manual, por vaga (`POST /{jobId}/generate`). Chamada à API da Claude tem custo — geração em lote automática fica de fora.
- **Yes:** saída em JSON estruturado salvo como `TEXT`, sem exportar `.docx` ainda. Decidir o formato de arquivo faz mais sentido quando a Fila de Aprovação (Fase 5) precisar renderizar um preview.
- **No:** coluna `jsonb` nativa do Postgres. Não precisamos consultar dentro do JSON agora; `TEXT` evita mapeamento extra do Hibernate.
- **Yes:** `RestClient` pra chamar a API da Claude, mesmo padrão do `GreenhouseClient`/`LeverClient`. Sem dependência nova no `pom.xml`.
- **No:** SDK oficial da Anthropic pra Java. Reduz a superfície de dependências externas do projeto.
- **Yes:** `claude-sonnet-5` como modelo.
- **Yes:** validação do checklist de ATS com regras determinísticas em código, sem 2ª chamada à IA. Mais barato, determinístico, e o subconjunto verificável (seções, datas, keywords) não precisa de julgamento semântico.
- **No:** revisão via segunda chamada à Claude. Dobraria o custo de API por geração.
- **Yes:** falha no checklist só gera `atsWarnings`, a `Candidatura` é salva mesmo assim. Checklist é apoio à decisão humana, não um gate bloqueante.
- **Yes:** regenerar (`/generate` de novo na mesma vaga) sobrescreve — `job_id` é UNIQUE em `Candidatura`. Fluxo natural de "tentar de novo" se o resultado não ficou bom, num app single-user.
- **No:** bloquear com `409` numa segunda geração. Atrito desnecessário; teria que deletar antes de tentar de novo.
- **Yes:** mover `SkillNormalizer` pra `common/matching/`. Agora 2 features (`job` e `application`) precisam dele — mesmo raciocínio já usado pro `WorkMode`/`JobSource` viverem em `common/enums` (SPEC 02/03): vocabulário/lógica usada por mais de uma feature vai pra `common`, senão arrisca divergir.
- **Yes:** `AiGenerationException` (502) quando a chamada ou o parse do JSON da Claude falha. A `Candidatura` não é criada nem sobrescrita nesse caso — mantém o estado anterior intacto.

## Risks

| Risk | Mitigation |
|---|---|
| Claude devolve o JSON envolto em cercas de markdown (\`\`\`json ... \`\`\`) apesar da instrução de responder só com JSON | `ClaudeClient.generateJson` tira as cercas antes de devolver, como fallback; o prompt já pede explicitamente JSON puro |
| Custo de tokens por chamada (perfil inteiro + descrição da vaga no prompt) | `maxTokens` configurável; geração é sempre manual e por vaga, nunca em lote automático |
| `ANTHROPIC_API_KEY` exposta se o `.env` vazar | Mesmo risco já documentado na dívida técnica do roadmap pro `KEYCLOAK_CLIENT_SECRET` — mesma mitigação (não versionar `.env`) |
| Checklist determinístico não pega tudo (ex.: "palavras-chave de forma natural" é mais sutil que presença literal) | Aceito como limitação do MVP — a checagem de keywords usa `SkillNormalizer` (mesma comparação por substring já usada no matching), não é semântica |

## What is **not** in this spec

- Geração de carta de apresentação.
- Exportação do currículo pra `.docx`.
- Itens do checklist de ATS que só existem num arquivo renderizado (layout, imagens, header/footer, nome de arquivo).
- "Abreviações grafadas por extenso" no checklist.
- Fila de aprovação, edição manual, e transições de status além de `GERADA`.
- Geração em lote automática.
- Retry automático em falha da API da Claude.

Cada um desses, se for implementado, entra em spec própria.
