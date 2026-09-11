# SPEC 14 — Mock Interview via GPT (Fase 10)

> **Status:** Implementado
> **Depends on:** SPEC 03 (entidade `Job`)
> **Date:** 2026-09-10
> **Objective:** Criar `GptInterviewClient` em `common/ai/` (serviço separado da Claude) e a feature `mockinterview`, permitindo gerar 5 perguntas de entrevista contextualizadas por uma vaga, capturar as respostas do usuário de uma vez e devolver feedback por resposta, tudo persistido numa sessão vinculada ao `Job`.

## Why this spec exists

O roadmap pede um provider de IA **separado** da Claude (`GptInterviewClient`, OpenAI) especificamente pra essa feature — "sem custo: usar tier gratuito/chave própria da OpenAI". Isso introduz o primeiro cliente de IA além da Claude no projeto, então esta spec também estabelece a convenção de como um segundo provider convive em `common/ai/` sem que a feature `mockinterview` conheça detalhes de nenhum dos dois SDKs.

## Scope

**In:**

- `common/ai/GptInterviewClient.java` — cliente fino pra POST `/v1/chat/completions` da OpenAI, mesmo formato de `ClaudeClient` (`generateJson(systemPrompt, userPrompt)` devolvendo o texto já sem markdown fences).
- `common/ai/GptInterviewProperties.java` (`@ConfigurationProperties(prefix = "openai")`) e `common/ai/GptInterviewConfig.java` (bean `RestClient` com `baseUrl("https://api.openai.com")` e header `Authorization: Bearer <apiKey>`), mesmo padrão de `ClaudeProperties`/`ClaudeConfig`.
- Bloco `openai` novo em `application.yaml` (`api-key: ${OPENAI_API_KEY:}`, `model: gpt-4o-mini`, `max-tokens`, `timeout-seconds`) e `OPENAI_API_KEY` adicionada ao `.env.example`.
- Feature nova `mockinterview` com o molde de pastas padrão do projeto.
- `POST /api/v1/mock-interview/{jobId}/start` — gera 5 perguntas de entrevista a partir de `Job.title`/`Job.description`, cria uma `MockInterviewSession` nova com status `IN_PROGRESS`. **Múltiplas sessões por vaga são permitidas** (cada `start` cria uma sessão independente — é prática, não um artefato único como o currículo).
- `POST /api/v1/mock-interview/session/{sessionId}/answer` — recebe as 5 respostas de uma vez (`List<String>`, exatamente 5), chama a IA pra gerar um feedback textual por resposta, marca a sessão como `COMPLETED`. `409` se a sessão já não estiver `IN_PROGRESS`.
- `GET /api/v1/mock-interview/session/{sessionId}` — devolve uma sessão (perguntas + respostas + feedback, o que já existir). `404` se não existir.
- `GET /api/v1/mock-interview/{jobId}` — lista todas as sessões daquela vaga, mais recente primeiro, sem paginação (mesmo raciocínio de volume pequeno da SPEC 13).

**Out of scope (para futuras specs):**

- Fluxo pergunta-por-pergunta (tipo chat, uma chamada de IA por resposta) — todas as 5 respostas são enviadas juntas numa única chamada de avaliação.
- Score numérico por resposta — só feedback textual, evita a falsa precisão de uma nota gerada por IA.
- Qualquer mudança no frontend — a tela `Mock Interviews` já existe como placeholder (`job-apply-ai-fe/.../mock-interviews/page.tsx`) avisando que o backend não existe; conectar o frontend fica pra spec própria.
- Limite de sessões por vaga ou por período — sem guarda-corpo de custo além do modelo mais barato (`gpt-4o-mini`) já ser o default.
- Reutilizar `AnswerLibraryItem` (SPEC 13) nas respostas — são conceitos diferentes (biblioteca de respostas padrão vs. prática de entrevista); não há integração entre as duas nesta spec.
- Editar/deletar sessão — mesmo raciocínio de "log de prática", não precisa de CRUD completo como a Answer Library.

## Data model

```java
// mockinterview/entities/MockInterviewSessionStatus.java
public enum MockInterviewSessionStatus {
    IN_PROGRESS,
    COMPLETED
}
```

```java
// mockinterview/entities/MockInterviewSession.java
@Entity
@Table(name = "mock_interview_session")
public class MockInterviewSession {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job; // SEM unique — varias sessoes por vaga

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MockInterviewSessionStatus status;

    /** JSON serializado de List<MockInterviewQuestionDTO> — mesmo padrao de JobApplication.resumeContent. */
    @Column(name = "questions_content", columnDefinition = "TEXT", nullable = false)
    private String questionsContent;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

```java
// mockinterview/dto/MockInterviewQuestionDTO.java — item da lista serializada em questionsContent
public record MockInterviewQuestionDTO(String question, String answer, String feedback) {}

// mockinterview/dto/AnswerMockInterviewRequestDTO.java
public record AnswerMockInterviewRequestDTO(
    @NotNull @Size(min = 5, max = 5, message = "Exactly 5 answers are required") List<@NotBlank String> answers
) {}

// mockinterview/dto/MockInterviewSessionResponseDTO.java
public class MockInterviewSessionResponseDTO {
    private UUID id;
    private UUID jobId;
    private MockInterviewSessionStatus status;
    private List<MockInterviewQuestionDTO> questions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

```java
// common/ai/dto/ — sem sufixo DTO, mesma convencao de ClaudeMessage/ClaudeMessageRequest
public record OpenAiChatMessage(String role, String content) {}
public record OpenAiChatRequest(String model, List<OpenAiChatMessage> messages, @JsonProperty("max_tokens") int maxTokens) {}
public record OpenAiChoice(OpenAiChatMessage message) {}
public record OpenAiChatResponse(List<OpenAiChoice> choices) {}
```

Convenções:

- `questionsContent` guarda os 5 itens desde o `start` — logo após criar a sessão, `answer` e `feedback` de cada item são `null`; o `answer` do endpoint preenche os dois por cima do mesmo JSON e resserializa. Mesmo raciocínio de `JobApplication.resumeContent`/`coverLetterContent`: conteúdo gerado por IA guardado como blob JSON, sem tabela filha.
- `List<String>`/`List<MockInterviewQuestionDTO>` trafegam pro/do `ObjectMapper` como array (`String[].class`, `MockInterviewQuestionDTO[].class`), não via `TypeReference` — mais simples com a API do Jackson 3 já usada no projeto.
- `job` **não** é `unique` em `MockInterviewSession` (diferente de `JobApplication.job`) — é o ponto central desta spec: várias práticas pra mesma vaga.
- Perguntas e feedback saem no mesmo idioma da descrição da vaga (a IA infere isso do prompt, sem campo de idioma explícito) — mesmo espírito de simplicidade do `ResumeGenerationService`, que também não tem esse campo.

## Implementation plan

1. Adicionar o bloco `openai` em `application.yaml` e `OPENAI_API_KEY=` em `.env.example`.
2. Criar `common/ai/GptInterviewProperties.java` (`apiKey`, `model` default `"gpt-4o-mini"`, `maxTokens` default `2048`, `timeoutSeconds` default `60`) e `common/ai/GptInterviewConfig.java` (bean `RestClient` `gptInterviewRestClient`, `baseUrl("https://api.openai.com")`, header `Authorization: "Bearer " + apiKey`), mesmo padrão de `ClaudeProperties`/`ClaudeConfig`.
3. Criar os records em `common/ai/dto/`: `OpenAiChatMessage`, `OpenAiChatRequest`, `OpenAiChoice`, `OpenAiChatResponse`.
4. Criar `common/ai/GptInterviewClient.java` — `generateJson(String systemPrompt, String userPrompt)`: monta `OpenAiChatRequest` com uma mensagem `system` e uma `user` (a API da OpenAI aceita `role: "system"` na própria lista de `messages`, diferente da Claude que tem um campo `system` separado), faz `POST /v1/chat/completions`, extrai `choices[0].message.content`, aplica o mesmo `stripMarkdownFences` de `ClaudeClient` (duplicado aqui — é um helper pequeno, não justifica extrair uma classe compartilhada pra uma função de 5 linhas), lança `AiGenerationException` em `RestClientException`.
5. Criar `mockinterview/entities/MockInterviewSessionStatus.java` e `mockinterview/entities/MockInterviewSession.java`.
6. Criar `mockinterview/dto/MockInterviewQuestionDTO.java`, `AnswerMockInterviewRequestDTO.java`, `MockInterviewSessionResponseDTO.java`.
7. Criar `mockinterview/services/impl/IMockInterviewGenerationImpl.java` + `mockinterview/services/MockInterviewGenerationService.java` — dois métodos: `generateQuestions(Job job)` devolvendo `List<String>` (prompt com título+descrição da vaga, pede JSON array de 5 perguntas) e `generateFeedback(List<MockInterviewQuestionDTO> answered)` devolvendo `List<String>` (prompt com os 5 pares pergunta/resposta, pede JSON array de 5 feedbacks na mesma ordem), mesmo padrão de `ResumeGenerationService` (`SYSTEM_PROMPT` constante + `ObjectMapper.readValue` num array, `AiGenerationException` se o parse falhar).
8. Criar `mockinterview/repositories/MockInterviewSessionRepository.java` (`JpaRepository<MockInterviewSession, UUID>` + `findByJobIdOrderByCreatedAtDesc(UUID jobId)`).
9. Criar `mockinterview/mapper/IMockInterviewMapper.java` — `toResponse(MockInterviewSession)` com `@Mapping(target = "jobId", source = "job.id")` e `@Mapping(target = "questions", ignore = true)` + `@AfterMapping` que deserializa `questionsContent` (mesmo padrão de `parseResumeContent` em `IApplicationMapper`).
10. Criar `mockinterview/services/impl/IMockInterviewImpl.java` (`start`, `answer`, `findById`, `findByJobId`) e `mockinterview/services/MockInterviewService.java`: `start` busca o `Job` (404), chama `generateQuestions`, monta a lista de `MockInterviewQuestionDTO` (answer/feedback `null`), serializa, salva `MockInterviewSession` nova; `answer` busca a sessão (404), valida `status == IN_PROGRESS` (409 via `InvalidStatusTransitionException`, reaproveitada — já é genérica, não específica de `JobApplication`), mescla as respostas do request nos itens deserializados, chama `generateFeedback`, mescla o feedback, resserializa, seta `COMPLETED`, salva.
11. Criar `mockinterview/controllers/MockInterviewController.java`: `POST /{jobId}/start`, `GET /{jobId}`, `GET /session/{sessionId}`, `POST /session/{sessionId}/answer`.
12. Verificar manualmente via `curl` (com uma `OPENAI_API_KEY` válida no `.env`): `start` numa vaga existente, conferir as 5 perguntas com `answer`/`feedback` nulos; `answer` com 5 respostas, conferir feedback preenchido e status `COMPLETED`; `answer` de novo na mesma sessão (espera `409`); `answer` com 4 ou 6 respostas (espera `400`); `start` de novo na mesma vaga (espera uma segunda sessão, não sobrescrever a primeira); `GET /{jobId}` listando as duas; `GET /session/{id}` num id inexistente (espera `404`).

## Acceptance criteria

- [x] `POST /{jobId}/start` cria uma sessão `IN_PROGRESS` com 5 perguntas (`answer`/`feedback` nulos), devolve `201`.
- [x] `POST /{jobId}/start` de novo na mesma vaga cria uma **segunda** sessão independente, não sobrescreve a primeira.
- [x] `POST /session/{sessionId}/answer` com exatamente 5 respostas preenche `answer` e `feedback` de cada item, muda o status pra `COMPLETED`, devolve `200`.
- [x] `POST /session/{sessionId}/answer` com menos ou mais de 5 respostas devolve `400`.
- [x] `POST /session/{sessionId}/answer` numa sessão já `COMPLETED` devolve `409`.
- [x] `GET /session/{sessionId}` devolve a sessão com as perguntas/respostas/feedback atuais; `404` se o id não existir.
- [x] `GET /{jobId}` lista todas as sessões daquela vaga, mais recente primeiro.
- [x] `POST /{jobId}/start` numa vaga inexistente devolve `404`.
- [x] Nenhuma regressão nos endpoints de `profile`, `job`, `application` e `answer-library` já existentes.

## Decisions

- **Yes:** `GptInterviewClient` em `common/ai/`, separado da Claude — exigência explícita do roadmap; estabelece o padrão de múltiplos providers de IA convivendo em `common/ai/` sem a feature conhecer o SDK (recomendação aceita pelo usuário).
- **Yes:** fluxo completo (perguntas + resposta + feedback) nesta spec, não só geração de perguntas — é o que torna a prática útil de fato (recomendação aceita pelo usuário).
- **Yes:** sessão persistida (`MockInterviewSession`), vinculada a `Job` — permite revisitar sessões antigas, mesmo padrão de `JobApplication` guardando conteúdo gerado (recomendação aceita pelo usuário).
- **Yes:** `gpt-4o-mini` como modelo default, 5 perguntas fixas por sessão — modelo mais barato da OpenAI, alinhado com "sem custo" do roadmap; número fixo mantém o prompt e a validação simples (recomendação aceita pelo usuário).
- **Yes:** todas as 5 respostas enviadas de uma vez, avaliadas numa única chamada de IA — mais simples de orquestrar e mais barato que 5 chamadas separadas (recomendação aceita pelo usuário).
- **Yes:** várias sessões por vaga, sem `unique` no `job_id` — prática é repetível por natureza, diferente do currículo (1 vigente por vaga) (recomendação aceita pelo usuário).
- **Yes:** só feedback textual, sem score numérico — evita falsa precisão de uma nota gerada por IA (recomendação aceita pelo usuário).
- **Yes:** `questionsContent` como blob JSON único (`List<MockInterviewQuestionDTO>`), sem tabela filha por pergunta — mesmo padrão já estabelecido de `resumeContent`/`coverLetterContent`, evita uma tabela nova pra um relacionamento que sempre é lido/escrito por inteiro (nunca por item individual).
- **Yes:** duplicar o helper de `stripMarkdownFences` no `GptInterviewClient` em vez de extrair uma classe compartilhada com `ClaudeClient` — é uma função de poucas linhas usada por 2 classes; a abstração custaria mais do que a duplicação.
- **No:** score numérico, limite de sessões, integração com `AnswerLibraryItem`, edição/remoção de sessão, fluxo pergunta-por-pergunta, mudança no frontend — nenhum foi pedido; cada um vira spec própria se fizer falta.

## Risks

| Risk | Mitigation |
|---|---|
| `OPENAI_API_KEY` ausente ou inválida gera `401`/`403` da OpenAI, igual ao problema já visto com a Claude | Mesmo `.env` loader do `JobApplyAiApplication` (já corrigido pra funcionar independente de como a app é iniciada) cobre `OPENAI_API_KEY` também, sem código novo — é só adicionar a chave no `.env` |
| IA não devolver um JSON array válido (5 perguntas ou 5 feedbacks) | Mesmo tratamento de `ResumeGenerationService`: `AiGenerationException` no parse, devolvida como `502` pro cliente — comportamento já conhecido e aceito no projeto |
| Prática de mock interview sem limite pode gerar custo inesperado se o usuário rodar muitas sessões | Aceitável por ora — modelo default já é o mais barato da OpenAI; revisitar se algum dia isso virar problema real |

## What is **not** in this spec

- Fluxo pergunta-por-pergunta (chat).
- Score numérico por resposta.
- Limite de sessões por vaga.
- Integração com `AnswerLibraryItem`.
- Edição/remoção de sessão.
- Qualquer mudança no frontend.

Cada um desses, se for implementado, entra em spec própria.
