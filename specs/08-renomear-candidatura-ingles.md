# SPEC 08 — Renomear `Candidatura`/`CandidaturaStatus` pra inglês

> **Status:** Implementado
> **Depends on:** SPEC 06, SPEC 07, SPEC 09, SPEC 10, SPEC 11
> **Date:** 2026-09-09 (escopo/plano atualizados em 2026-09-09 — ver nota abaixo)
> **Objective:** Renomear a entidade `Candidatura`, o enum `CandidaturaStatus` e tudo que deriva deles (repository, service, DTO, tabela/colunas no banco) pra inglês, deixando o feature `application/` com nomenclatura consistente com o resto do projeto.

> **Nota de atualização:** esta spec foi escrita logo depois da SPEC 06, quando `Candidatura` só tinha ~5 arquivos. Por decisão do usuário, ela ficou deliberadamente por último na fila, e nesse meio tempo as SPECs 09, 10 e 11 adicionaram bastante coisa nova ao feature `application/` (transições de status, export `.docx`, paginação) — tudo usando o nome `Candidatura` ainda, porque essas specs vieram antes desta ser implementada. Escopo e plano abaixo foram atualizados pra cobrir o estado atual do código antes de rodar o `/spec-impl`.

## Scope

**In:**

- Renomear identificadores Java: `Candidatura` → `JobApplication`, `CandidaturaStatus` → `JobApplicationStatus`, `CandidaturaRepository` → `JobApplicationRepository`, `CandidaturaService` → `JobApplicationService`, `CandidaturaResponseDTO` → `JobApplicationResponseDTO`, `CandidaturaSearchParamsDTO` → `JobApplicationSearchParamsDTO` (SPEC 11), `CandidaturaSortField` → `JobApplicationSortField` (SPEC 11).
- Traduzir os valores do enum: `COLETADA→COLLECTED`, `GERADA→GENERATED`, `AGUARDANDO_APROVACAO→AWAITING_APPROVAL`, `APROVADA→APPROVED`, `ENVIADA→SENT`, `RESPONDIDA→RESPONDED`, `DESCARTADA→DISCARDED`.
- Atualizar **todos** os arquivos que hoje referenciam esses nomes (levantamento atual, não só o que existia na época da SPEC 06):
  - `application/mapper/IApplicationMapper.java`
  - `application/controllers/ApplicationController.java` (todos os 11 endpoints: `generate`, `generate-cover-letter`, `findByJobId`, `submit`, `approve`, `discard`, `approve-batch`, `findAll` paginado, `resume.docx`, `cover-letter.docx`)
  - `application/services/CandidaturaService.java` → `JobApplicationService.java` (todos os métodos, incluindo os que a SPEC 06 não previa: `submit`, `approve`, `approveInternal`, `discard`, `approveBatch`, `findAll` paginado, `resumeDocx`, `coverLetterDocx` — variável local `candidatura` → `jobApplication` em todos eles)
  - `application/services/impl/IApplicationImpl.java` (mesma lista de métodos da interface)
  - `common/exceptions/InvalidStatusTransitionException.java` (javadoc menciona "Candidatura" — SPEC 09)
  - Mensagens de exceção com `"Candidatura for job '{id}'..."` → `"JobApplication for job '{id}'..."` (aparecem em `findCandidaturaOrThrow`, `generateCoverLetter`, `submit`/`approve`/`discard`, mensagens de erro do `approveBatch`)
- Renomear a tabela e os identificadores físicos no banco: `candidatura` → `job_application`, constraint `uk_candidatura_job` → `uk_job_application_job`, tabela de coleção `candidatura_ats_warning` → `job_application_ats_warning`, coluna de join `candidatura_id` → `job_application_id`.
- Atualizar `roadmap-job-apply-ai.md`, linha "Status da candidatura" na tabela de regras de negócio, pros novos valores do enum.

**Fora do escopo desta atualização (não muda):** `application/services/ResumeDocxService.java`, `CoverLetterDocxService.java`, `FilenameSanitizer.java` (SPEC 10) — não referenciam `Candidatura`/`CandidaturaStatus` em nenhum lugar (só `Profile`/`Job`), então não precisam de mudança.

**Out of scope (para futuras specs):**

- Comentários/javadocs em português — continuam em português, mesmo padrão documentado no `CLAUDE.md` ("a maioria dos comentários de código está em português"). Só identificadores (nomes de classe/arquivo/enum/tabela/coluna) mudam.
- `@Tag(name = "Candidaturas", description = "...")` no `ApplicationController` — é rótulo do Swagger UI (texto pra humano, não identificador de código), fica como está.
- Renomear qualquer outra coisa do projeto — `JobSource`, `WorkMode` e o resto já estão em inglês, não fazem parte desta spec.
- Mudança de contrato da API — nenhum path, nome de campo JSON ou comportamento muda. É refactor interno.
- Migração automatizada de dados da tabela antiga (`candidatura`) pra nova (`job_application`) — ambiente é dev local single-user, sem dado de produção; os poucos registros de teste existentes hoje são descartáveis.
- Ferramenta de migração (Flyway) — fora do escopo desta spec, já é dívida técnica conhecida e documentada à parte.

## Data model

Esta spec não introduz estrutura nova — renomeia a existente (SPEC 06/07):

```java
// application/entities/JobApplicationStatus.java (era CandidaturaStatus.java)
public enum JobApplicationStatus {
    COLLECTED, GENERATED, AWAITING_APPROVAL, APPROVED, SENT, RESPONDED, DISCARDED
}
```

```java
// application/entities/JobApplication.java (era Candidatura.java)
@Entity
@Table(name = "job_application", uniqueConstraints =
    @UniqueConstraint(name = "uk_job_application_job", columnNames = "job_id"))
class JobApplication {
    UUID id;
    Job job;                          // @ManyToOne, job_id UNIQUE
    JobApplicationStatus status;
    String resumeContent;             // TEXT
    String coverLetterContent;        // TEXT, nullable
    List<String> atsWarnings;         // @ElementCollection, tabela job_application_ats_warning
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
```

```java
// application/dto/JobApplicationSearchParamsDTO.java (era CandidaturaSearchParamsDTO.java, SPEC 11)
record JobApplicationSearchParamsDTO(
    JobApplicationStatus status,
    int page,
    int size,
    JobApplicationSortField sortBy,
    Sort.Direction direction
) {}

// application/dto/JobApplicationSortField.java (era CandidaturaSortField.java, SPEC 11)
enum JobApplicationSortField { CREATED_AT, UPDATED_AT, STATUS }
```

Convenção: variável local que antes se chamava `candidatura` nos services/mapper passa a se chamar `jobApplication`.

## Implementation plan

1. Renomear `application/entities/CandidaturaStatus.java` → `JobApplicationStatus.java`: renomear o tipo e traduzir os 7 valores do enum. Manter o javadoc em português, só trocando os nomes citados nele.
2. Renomear `application/entities/Candidatura.java` → `JobApplication.java`: renomear a classe, trocar `@Table(name = "job_application", ...)`, `@UniqueConstraint(name = "uk_job_application_job", ...)`, `@CollectionTable(name = "job_application_ats_warning", joinColumns = @JoinColumn(name = "job_application_id"))`, e o tipo do campo `status` pra `JobApplicationStatus`.
3. Renomear `application/repositories/CandidaturaRepository.java` → `JobApplicationRepository.java`: `JpaRepository<JobApplication, UUID>`, `findByJobId` sem mudança de assinatura, `findByStatus(JobApplicationStatus status, Pageable pageable)` (SPEC 11) com o tipo novo.
4. Renomear `application/dto/CandidaturaResponseDTO.java` → `JobApplicationResponseDTO.java`: troca o tipo do campo `status` pra `JobApplicationStatus`.
5. Renomear `application/dto/CandidaturaSearchParamsDTO.java` → `JobApplicationSearchParamsDTO.java` (SPEC 11): troca o tipo do campo `status` pra `JobApplicationStatus` e o tipo `sortBy` pro enum renomeado no próximo passo.
6. Renomear `application/dto/CandidaturaSortField.java` → `JobApplicationSortField.java` (SPEC 11) — só o nome do arquivo/tipo, os valores do enum (`CREATED_AT`, `UPDATED_AT`, `STATUS`) já estão em inglês.
7. Renomear `application/services/CandidaturaService.java` → `JobApplicationService.java`: atualizar `implements IApplicationImpl` (interface não muda de nome), trocar tipo/variável `candidatura`→`jobApplication` em **todos** os métodos (`generate`, `generateCoverLetter`, `findByJobId`, `submit`, `approve`, `approveInternal`, `discard`, `approveBatch`, `findAll`, `resumeDocx`, `coverLetterDocx`, `findCandidaturaOrThrow`→`findJobApplicationOrThrow`), atualizar todas as mensagens de exceção `"Candidatura for job '{id}'..."` → `"JobApplication for job '{id}'..."`.
8. Atualizar `application/mapper/IApplicationMapper.java`: parâmetro `Candidatura` → `JobApplication`, retorno `CandidaturaResponseDTO` → `JobApplicationResponseDTO` nos dois métodos de mapeamento (`toResponse` e o `@AfterMapping` de `coverLetterContent` da SPEC 07).
9. Atualizar `application/services/impl/IApplicationImpl.java`: trocar `CandidaturaStatus`/`CandidaturaResponseDTO`/`CandidaturaSearchParamsDTO` pelos tipos renomeados em todas as 10 assinaturas de método.
10. Atualizar `application/controllers/ApplicationController.java`: tipo de retorno/parâmetro renomeado nos 11 endpoints (`generate`, `generate-cover-letter`, `findByJobId`, `submit`, `approve`, `discard`, `approve-batch`, `findAll` paginado — inclusive o `@RequestParam CandidaturaSortField`, `resume.docx`, `cover-letter.docx`). `@Tag` não muda.
11. Atualizar o javadoc de `common/exceptions/InvalidStatusTransitionException.java` (troca "Candidatura" por "JobApplication" no comentário).
12. Compilar (`./mvnw clean compile`) e confirmar que o MapStruct gera o novo mapper sem erro.
13. Subir a API local, deixar o Hibernate criar `job_application` e `job_application_ats_warning` via `ddl-auto: update`, confirmar via `\d job_application` no psql que as colunas/constraints saíram com os nomes certos.
14. **Passo destrutivo, com confirmação explícita antes de rodar:** dropar as tabelas antigas `candidatura` e `candidatura_ats_warning` no Postgres local (`DROP TABLE candidatura_ats_warning; DROP TABLE candidatura;`), já que ficaram órfãs (mesmo problema do `ddl-auto: update` documentado na dívida técnica do roadmap).
15. Reexecutar o smoke test completo contra os endpoints renomeados, pra confirmar que o contrato da API não mudou: `generate` → `generate-cover-letter` → `submit` → `approve`/`discard` → `approve-batch` → `GET` paginado/filtrado por `status` → `resume.docx`/`cover-letter.docx`.
16. Atualizar `job-apply-ai-be/roadmap-job-apply-ai.md`: linha "Status da candidatura" na tabela de regras de negócio, trocando `coletada → gerada → aguardando_aprovacao → aprovada → enviada → respondida (ou descartada a qualquer momento)` pelos novos valores em inglês, mantendo o resto da frase em português.

## Acceptance criteria

- [x] Nenhum arquivo/classe/enum do pacote `application` mantém nome em português (`Candidatura`, `CandidaturaStatus`, `CandidaturaRepository`, `CandidaturaService`, `CandidaturaResponseDTO`, `CandidaturaSearchParamsDTO`, `CandidaturaSortField` não existem mais). `grep -r "Candidatura" job-apply-ai-be/src` não devolve nenhuma ocorrência de identificador (só `@Tag(name = "Candidaturas"...)`, decisão explícita de não mudar).
- [x] `./mvnw clean compile` roda sem erro, incluindo a geração do `IApplicationMapper` pelo MapStruct.
- [x] Todos os 11 endpoints de `/api/v1/application` (`generate`, `generate-cover-letter`, `findByJobId`, `submit`, `approve`, `discard`, `approve-batch`, `findAll` paginado, `resume.docx`, `cover-letter.docx`) continuam respondendo com o mesmo formato de JSON/binário de antes (nenhum campo de resposta ou path muda de nome).
- [x] Tabela `job_application` existe no Postgres local com a constraint `uk_job_application_job` e a coluna `cover_letter_content`; tabela `job_application_ats_warning` existe com a FK `job_application_id`.
- [x] Tabelas antigas `candidatura` e `candidatura_ats_warning` não existem mais no banco local (foram dropadas deliberadamente).
- [x] `roadmap-job-apply-ai.md` reflete os novos valores do enum na linha de status.
- [x] Comentários/javadocs em português nos arquivos renomeados continuam em português — só os identificadores mudaram.

## Decisions

- **Yes:** `JobApplication` como nome novo pra `Candidatura` — evita colisão com o pacote `application`/"aplicação Spring", deixa claro que é "a candidatura pra aquela vaga" (recomendação aceita pelo usuário).
- **Yes:** traduzir os valores do enum (`GENERATED`, `AWAITING_APPROVAL`, etc.) **e** atualizar a linha correspondente do roadmap — evita divergência entre o enum real e a documentação (recomendação aceita pelo usuário).
- **Yes:** renomear a tabela/colunas físicas no banco também, não só as classes Java — consistência de ponta a ponta; ambiente é dev local sem dado de produção, risco baixo (recomendação aceita pelo usuário).
- **Yes:** dropar as tabelas antigas (`candidatura`, `candidatura_ats_warning`) depois da migração — evita lixo de schema órfão (mesmo problema já documentado na dívida técnica do `ddl-auto: update`). Executado só com confirmação explícita no momento, por ser `DROP TABLE`.
- **No:** manter comentários/javadocs em português — decisão já tomada no `CLAUDE.md` do projeto, fora do escopo renomear prosa.
- **No:** mudar o `@Tag` do Swagger (`"Candidaturas"`) — é rótulo de UI pra humano, não identificador de código.
- **No:** usar Flyway ou qualquer ferramenta de migração pra esse rename — fora de escopo, dívida técnica já registrada à parte no roadmap.
- **No:** mudar contrato da API (paths, nomes de campo JSON) — o objetivo é só limpeza interna de nomenclatura.
- **Yes:** atualizar o escopo/plano desta spec pra cobrir os arquivos que as SPECs 09, 10 e 11 criaram/mudaram usando `Candidatura`/`CandidaturaStatus` (essas specs rodaram antes desta, deliberadamente) — evita implementar um rename incompleto que deixaria `CandidaturaSearchParamsDTO`/`CandidaturaSortField` (SPEC 11) e o restante dos métodos novos de `CandidaturaService` (SPEC 09/10) pra trás.

## Risks

| Risk | Mitigation |
|---|---|
| `ddl-auto: update` cria a tabela `job_application` vazia — os poucos registros de teste gerados hoje na `candidatura` (SPEC 07) se perdem | Aceito: dado de teste local, descartável. Regenerar currículo/carta pela API depois é rápido e sem custo relevante |
| Esquecer alguma referência a `Candidatura`/`CandidaturaStatus` em algum arquivo fora do pacote `application/` (import indireto) | `./mvnw clean compile` falha explicitamente se sobrar referência quebrada — passo 8 do plano cobre isso antes de seguir |
| Renomear variável local (`candidatura`→`jobApplication`) sem querer alterar comportamento | Rename é mecânico, sem lógica nova; smoke test do passo 11 confirma que o fluxo continua idêntico |

## What is **not** in this spec

- Tradução de comentários/javadocs em português.
- Mudança no `@Tag` do Swagger.
- Migração automatizada de dados ou ferramenta de migração (Flyway).
- Qualquer mudança de contrato da API (paths, formato de resposta).
- Renomear qualquer outra parte do projeto além do feature `application/`.

Cada um desses, se for implementado, entra em spec própria.
