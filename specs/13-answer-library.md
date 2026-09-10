# SPEC 13 — Answer Library (Fase 8)

> **Status:** Implementado
> **Depends on:** —
> **Date:** 2026-09-10
> **Objective:** Criar a feature `answerlibrary` com CRUD completo de `AnswerLibraryItem` (pergunta/resposta padrão de formulário), sem nenhuma lógica de match/preenchimento automático ainda.

## Why this spec exists

O roadmap descreve a Fase 8 como "reutilizado no preenchimento automático de candidaturas", mas esse preenchimento automático (Fase 9, Application Kits) ainda não existe — não há onde consumir um match pergunta↔resposta hoje. Esta spec entrega só a camada de dados: uma biblioteca pessoal de perguntas/respostas que o usuário mantém manualmente, pronta pra ser consumida quando a Fase 9 acontecer.

## Scope

**In:**

- Feature nova `answerlibrary`, seguindo o mesmo molde de pastas das demais (`controllers/`, `dto/`, `entities/`, `mapper/`, `repositories/`, `services/` + `impl/`).
- Entidade `AnswerLibraryItem`: `question` (obrigatório, **UNIQUE** — é a chave natural do item) e `answer` (obrigatório).
- CRUD completo, mesmo padrão de `ProfileController`/`JobController`:
  - `POST /api/v1/answer-library` — cria. `409` se `question` já existir.
  - `GET /api/v1/answer-library` — lista todos, sem paginação (volume esperado é dezenas de itens, não centenas).
  - `PUT /api/v1/answer-library/{id}` — edita `question`/`answer`. `404` se o id não existir, `409` se a nova `question` colidir com a de **outro** item.
  - `DELETE /api/v1/answer-library/{id}` — remove. `404` se o id não existir.

**Out of scope (para futuras specs):**

- Qualquer lógica de match/busca por similaridade entre uma pergunta de formulário real e os itens da biblioteca — fica pra quando a Fase 9 (Application Kits / preenchimento automático) existir de fato.
- Categoria/tag no item — só `question`/`answer` por enquanto; categorização vira campo novo em spec própria se fizer falta.
- Múltiplas respostas por pergunta (variantes) — cada item é um par 1:1 `question`→`answer`; mudar a resposta é `PUT` no item existente, não criar um novo.
- Paginação/filtros em `GET /api/v1/answer-library` — mesmo raciocínio do `ProfileController` hoje (lista simples), revisitar se o volume crescer bem além de dezenas de itens.
- Qualquer mudança no frontend — este spec é só backend.

## Data model

```java
// answerlibrary/entities/AnswerLibraryItem.java
@Entity
@Table(
    name = "answer_library_item",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_answer_library_item_question", columnNames = "question")
    }
)
public class AnswerLibraryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "question", nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(name = "answer", nullable = false, columnDefinition = "TEXT")
    private String answer;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

Convenções:

- `question` é a chave natural (`UNIQUE`), mesmo raciocínio de `Profile.email` e `Job.url` — evita duplicar a mesma pergunta com respostas divergentes.
- `TEXT` em vez de `VARCHAR` limitado — tanto pergunta quanto resposta podem ser mais longas que um `VARCHAR(255)` padrão (ex.: uma pergunta de EEOC ou uma resposta elaborada sobre pretensão salarial).
- Checagem de duplicidade feita no service via `existsByQuestion`/`existsByQuestionAndIdNot` (pré-checagem, não `try/catch` de constraint violation), mesmo padrão exato do `ProfileService.create`/`update`.

## Implementation plan

1. Criar `answerlibrary/entities/AnswerLibraryItem.java`.
2. Criar `answerlibrary/dto/AnswerLibraryItemRequestDTO.java` (`question`/`answer` com `@NotBlank`) e `answerlibrary/dto/AnswerLibraryItemResponseDTO.java` (`id`, `question`, `answer`, `createdAt`, `updatedAt`).
3. Criar `answerlibrary/mapper/IAnswerLibraryMapper.java` (MapStruct, `componentModel = "spring"`), request→entity e entity→response.
4. Criar `answerlibrary/repositories/AnswerLibraryItemRepository.java` estendendo `JpaRepository<AnswerLibraryItem, UUID>`, com `existsByQuestion(String)` e `existsByQuestionAndIdNot(String, UUID)`.
5. Criar `answerlibrary/services/impl/IAnswerLibraryImpl.java` (interface: `create`, `findAll`, `update`, `delete`) e `answerlibrary/services/AnswerLibraryService.java` implementando, mesmo padrão de pré-checagem de duplicidade do `ProfileService`.
6. Criar `answerlibrary/controllers/AnswerLibraryController.java` com os quatro endpoints (`POST`, `GET`, `PUT /{id}`, `DELETE /{id}`), mesmo padrão de `ProfileController`/`JobController` (`ResponseEntity` + `HttpStatus` explícito, `@Valid @RequestBody`).
7. Verificar manualmente via `curl`: criar um item, criar outro com a mesma `question` (espera `409`), listar, editar (`PUT`) mudando a `answer`, editar tentando colidir com a `question` de outro item (espera `409`), remover, `GET`/`PUT`/`DELETE` num id inexistente (espera `404`).

## Acceptance criteria

- [ ] `POST /api/v1/answer-library` com `question`/`answer` válidos cria o item e devolve `201`.
- [ ] `POST /api/v1/answer-library` com `question` já existente devolve `409`.
- [ ] `POST /api/v1/answer-library` sem `question` ou sem `answer` devolve `400` (validação `@NotBlank`).
- [ ] `GET /api/v1/answer-library` lista todos os itens cadastrados, sem paginação.
- [ ] `PUT /api/v1/answer-library/{id}` atualiza `question`/`answer` de um item existente.
- [ ] `PUT /api/v1/answer-library/{id}` com `question` que já pertence a **outro** item devolve `409`.
- [ ] `PUT`/`DELETE /api/v1/answer-library/{id}` num id inexistente devolve `404`.
- [ ] `DELETE /api/v1/answer-library/{id}` remove o item; uma nova `GET` não o lista mais.
- [ ] Nenhuma regressão nos endpoints de `profile`, `job` e `application` já existentes.

## Decisions

- **Yes:** feature nova isolada (`answerlibrary`), não um campo dentro de `Profile` — é uma lista de tamanho variável e sem relação hierárquica com o currículo mestre, não se encaixa como `@OneToMany` do `Profile` (recomendação aceita pelo usuário).
- **Yes:** CRUD completo (`create`/`findAll`/`update`/`delete`) já nesta primeira spec — é o mínimo pra uma biblioteca ser gerenciável de verdade (recomendação aceita pelo usuário).
- **Yes:** `question` como chave natural `UNIQUE`, seguindo o mesmo padrão de `Profile.email`/`Job.url` — coerente com o resto do projeto, e evita duas respostas divergentes pra mesma pergunta (recomendação aceita pelo usuário).
- **No:** lógica de match/similaridade entre pergunta de formulário e itens da biblioteca — não existe ainda onde usar isso (Fase 9 não foi construída); adicionar agora seria especular sobre uma interface que não existe.
- **No:** campo de categoria/tag — não foi pedido; mantém o modelo mínimo (recomendação aceita pelo usuário).
- **No:** múltiplas respostas por pergunta (variantes) — modelo 1:1 mais simples; se precisar de variantes, é spec própria com decisão de schema nova (recomendação aceita pelo usuário).
- **No:** paginação em `GET /api/v1/answer-library` — volume esperado (dezenas de itens) não justifica a complexidade agora, mesmo raciocínio do `ProfileController` atual.

## What is **not** in this spec

- Match/busca por similaridade entre pergunta de formulário e biblioteca.
- Categoria/tag no item.
- Múltiplas respostas por pergunta (variantes).
- Paginação/filtros em `GET /api/v1/answer-library`.
- Qualquer mudança no frontend.

Cada um desses, se for implementado, entra em spec própria.
