# Job Apply AI — Roadmap e stack técnica

Ferramenta pessoal de automação de candidaturas, single-user, sem uso comercial. Integrada com a API da Claude.

## Regras de negócio (consolidado)

| Área | Regra |
|---|---|
| Escopo | Uso pessoal, single user, não comercial |
| Fonte de vagas | Prioridade: ATS com API aberta (Greenhouse, Lever). LinkedIn fica pra fase futura — risco de bloqueio por automação |
| Matching | % de skills do perfil vs. vaga. Limiar ajustável, padrão inicial 50% |
| Currículo | Reescrito por vaga, seguindo checklist de ATS (ver abaixo) |
| Fluxo | Coleta → Match/Score → Geração → Fila de aprovação → Envio em lote → Tracking |
| Aprovação | Sempre com prévia — nunca envia sem revisão manual |
| Status da candidatura | `COLLECTED` → `GENERATED` → `AWAITING_APPROVAL` → `APPROVED` → `SENT` → `RESPONDED` (ou `DISCARDED` a qualquer momento) — nomes em inglês desde a SPEC 08 |

### Checklist de ATS (validação do currículo gerado)
- Layout de coluna única, sem tabelas ou caixas de texto
- Sem imagens, ícones ou gráficos
- Cabeçalhos de seção padrão (Experience, Education, Skills)
- Sem dado crítico em header/footer
- Bullets simples (•/-)
- Datas em formato consistente (MM/AAAA)
- Skills listadas explicitamente em seção própria
- Abreviações grafadas por extenso na primeira menção
- Arquivo `.docx`, nome padronizado (`Nome_Sobrenome_Cargo.docx`)
- Palavras-chave da vaga presentes de forma natural no texto

## Stack técnica

**Backend:** Java 21 + Spring Boot 4.1
- Spring Data JPA + PostgreSQL — persistência (perfil, vagas, candidaturas, histórico)
- Spring Scheduler (`@Scheduled` + cron) — coleta periódica. Quartz só se precisar de persistência de agendamento
- `RestClient` (`spring-boot-starter-restclient`) — consumo das APIs abertas do Greenhouse e Lever
- Jsoup — limpeza do HTML das descrições de vaga
- MapStruct — mapeamento entity ↔ DTO
- REST API consumida pelo front

**Pontos de atenção do Boot 4** (diferem do que a maioria dos tutoriais mostra):
- Jackson 3 (`tools.jackson.*`, não `com.fasterxml.jackson.databind`). O default de
  `SORT_PROPERTIES_ALPHABETICALLY` virou `true` — desligado em `common/config/JacksonConfig`
- Clients HTTP em starters próprios: `RestClient.Builder` só existe com `spring-boot-starter-restclient`
- As anotações (`@JsonProperty`) continuam no pacote `com.fasterxml.jackson.annotation`

**Frontend:** Next.js (App Router) + React + Tailwind
- Consome a API Java via fetch
- Telas: Perfil, Fila de vagas coletadas, Fila de aprovação, Tracking de candidaturas

**IA:** API da Anthropic (Claude), chamada a partir do backend Java — geração de currículo/carta e cálculo de match

**Auth:** simples, sem multi-tenant (single-user) — variável de ambiente ou login básico

**Deploy (pessoal):** backend em Railway/Render (ou local), frontend em Vercel, banco Postgres gerenciado (Railway/Neon)

## Arquitetura de pastas (decisão)

Optamos por **camadas por feature** (não Clean Architecture com domínio isolado de framework) — mais simples e mais rápido pra projeto pessoal single-user. Entidade JPA faz o papel de domínio direto (sem mapper entidade-domínio separado); validação de entrada vive nos DTOs de request.

```
com.job_apply_ai_be.job_apply_ai/
├── common/                    ← transversal, usado por várias features
│   ├── ai/                    ← cliente da API da Claude (Fase 4)
│   ├── config/
│   │   └── JacksonConfig       (ordem dos campos + formato de data no JSON)
│   ├── enums/
│   │   ├── JobSource           (GREENHOUSE, LEVER, MANUAL, ...)
│   │   └── WorkMode            (REMOTE, HYBRID, ONSITE)
│   ├── exceptions/
│   ├── scheduler/
│   │   └── JobCollectionScheduler  (só decide QUANDO coletar)
│   └── scraping/               ← só fala HTTP, não conhece JPA
│       ├── JobBoardClient      (interface: source() + fetch(board))
│       ├── GreenhouseClient
│       ├── LeverClient
│       ├── RawJob              (record: vaga normalizada de qualquer ATS)
│       ├── JobText             (HTML → texto puro, dedução de WorkMode)
│       ├── CollectorProperties (@ConfigurationProperties "collector")
│       └── ScrapingConfig      (RestClient com timeout)
│
├── profile/                   ✅ fechado
│   ├── controllers/ProfileController
│   ├── dto/            ProfileRequest/Response, ExperienceRequest/Response,
│   │                   EducationRequest/Response
│   ├── entities/       Profile (raiz) → Experience, Education
│   ├── mapper/         IProfileMapper
│   ├── repositories/   ProfileRepository
│   └── services/       IProfileImpl (interface) + ProfileService
│
├── job/                       ✅ fechado (CRUD + coleta)
│   ├── controllers/JobController
│   ├── dto/            JobRequestDTO, JobResponseDTO, CollectionResultDTO
│   ├── entities/       Job
│   ├── mapper/         IJobMapper  (DTO→entity, RawJob→entity, entity→DTO)
│   ├── repositories/   JobRepository
│   └── services/       IJobImpl + JobService
│                       IJobCollectorImpl + JobCollectorService
│
├── application/                ← Candidatura, depois
│   └── (mesmo padrão do profile)
│
└── JobApplyAiApplication       (@EnableScheduling)
```

Cada nova feature repete esse molde: `controllers/`, `dto/`, `entities/`, `mapper/`, `repositories/`, `services/` (+ `impl/`).

**Regra de dependência:** `feature → common`, nunca o contrário. Por isso os clients de
scraping devolvem `RawJob` (um record puro) em vez de `Job` (entidade JPA) — quem persiste
é o `JobCollectorService`, dentro da feature `job`. E enums usados por mais de uma feature
(`WorkMode` está em `Experience` **e** em `Job`) vivem em `common/enums/`, senão o `REMOTE`
de um lado poderia deixar de ser o `REMOTE` do outro no matching da Fase 3.

## Modelo de dados (entidades principais)

- **Profile** ✅ — currículo mestre. `email` é UNIQUE (`uk_profile_email`). Agrega:
  - **Experience** (`@OneToMany`, cascade + orphanRemoval) — cargo, empresa, período,
    `responsibilities` como `@ElementCollection` ordenada. `endDate = null` significa
    "trabalho atual"; `isCurrent()` e `getDuration()` são `@Transient`, derivados
  - **Education** (`@OneToMany`) — instituição, grau, área, período, `inProgress`
  - **skills** — `@ElementCollection` de String, é o lado do perfil no matching
- **Job** ✅ — vaga coletada. `url` UNIQUE = chave de deduplicação
- **Candidatura** — vínculo Profile+Job, status, currículo/carta gerados, timestamps
- **MatchRule** — configuração ajustável do limiar de % de skills

## Roadmap

### Fase 0 — Setup ✅ concluída
- Repositórios (backend Java + frontend Next.js)
- Banco de dados Postgres
- Estrutura de projeto Spring Boot + Next.js rodando localmente

### Fase 1 — Perfil mestre ✅ concluída
- [x] Entidade `Profile` + `Experience` + `Education`, estruturadas conforme checklist de ATS
- [x] DTOs de request com validação em cascata (`@Valid` nas listas aninhadas)
- [x] `IProfileImpl` / `ProfileService` (create, findAll, update) — 409 em email duplicado
- [x] `ProfileController` (`POST`, `GET`, `PUT /api/v1/profile`)
- [x] `IProfileMapper` com `@AfterMapping` religando `Experience.profile` e `Education.profile`

### Fase 2 — Vaga + Coleta ✅ concluída
1. [x] Entidade `Job` — título, empresa, descrição, url, `source` (ATS), `externalId`, localização, `workMode`, `postedAt`, `matchScore`, `saved`, timestamps. `url` é **UNIQUE** (`uk_job_url`) — é a chave de deduplicação do coletor
2. [x] `JobRepository`, `IJobImpl`/`JobService`, `JobController` — CRUD completo
3. [x] `GreenhouseClient` — `GET boards-api.greenhouse.io/v1/boards/{board}/jobs?content=true`
4. [x] `LeverClient` — `GET api.lever.co/v0/postings/{board}?mode=json`
5. [x] `JobCollectionScheduler` (`@Scheduled(cron)`) + `JobCollectorService`

**Endpoints:**

| Método | Rota | O que faz |
|---|---|---|
| `POST` | `/api/v1/job` | cadastro manual (409 se a url repetir) |
| `GET` | `/api/v1/job` | todas, mais recentes primeiro |
| `GET` | `/api/v1/job/saved` | só as marcadas |
| `GET` | `/api/v1/job/{id}` | uma vaga |
| `PUT` | `/api/v1/job/{id}` | edita |
| `POST` | `/api/v1/job/{id}/saved` | alterna salva/não salva |
| `POST` | `/api/v1/job/collect` | dispara a coleta na hora, sem esperar o cron |
| `DELETE` | `/api/v1/job/{id}` | remove |

**Configuração da coleta** (`application.yaml`, bloco `collector`) — os boards de exemplo
(`stripe`, `leverdemo`) são placeholders, troque pelas empresas que interessam:

```yaml
collector:
  enabled: true
  cron: "0 0 7 * * *"     # todo dia às 07:00
  timeout-seconds: 30
  greenhouse: { boards: [stripe] }
  lever:      { boards: [leverdemo] }
```

O "board" é o identificador público da empresa no ATS — sai da própria URL da página de
vagas (`jobs.lever.co/`**`netflix`** ou `boards.greenhouse.io/`**`stripe`**).

**Verificado em execução:** 621 vagas coletadas em ~3s (612 Greenhouse + 9 Lever de 12 —
3 descartadas por virem sem descrição). Segunda rodada: `{"fetched":621,"created":0,
"duplicates":621}`. Descrições sem nenhuma tag ou entidade HTML residual.

### Fase 3 — Matching/Score (próximos passos)
1. `MatchRule` — entidade com o limiar configurável (padrão 50%), single-user
2. `MatchService` em `job/services/` — cruza `Profile.skills` com `Job.description`,
   grava o resultado em `Job.matchScore`
3. Rodar o matching logo depois da coleta (o `JobCollectorService` já devolve quantas
   vagas novas entraram) e também sob demanda quando o perfil mudar
4. `GET /api/v1/job?minScore=X` — filtro por score
5. Descarte automático abaixo do limiar

**Decisão pendente:** o `matchScore` hoje mora em `Job`. Como o app é single-user (um
`Profile` só), isso funciona e é mais simples. Se a `Candidatura` da Fase 5 também tiver
score, escolher **um** dos dois lugares antes de duplicar a informação.

**Cuidado com a normalização de skills:** `"React.js"` no perfil não bate com `"ReactJS"` na
vaga por comparação literal. Precisa de um passo de normalização (lowercase, tirar pontuação,
tabela de sinônimos) antes de comparar.

### Fase 4 — Geração de conteúdo
- Integração com API da Claude
- Geração de currículo otimizado por vaga
- Geração de carta de apresentação
- Validação automática do checklist de ATS

### Fase 5 — Fila de aprovação
- UI para revisar, editar ou descartar candidaturas geradas
- Aprovação em lote

### Fase 6 — Envio e tracking
- Envio automatizado das candidaturas aprovadas
- Atualização de status e histórico

### Fase 7 — Expansão (futuro)
- Avaliar scraping de LinkedIn com mitigação de risco
- Outras fontes de vaga

### Fase 8 — Answer Library
- Entidade `AnswerLibraryItem` (pergunta/resposta padrão de formulário)
- Reutilizado no preenchimento automático de candidaturas

### Fase 9 — Application Kits (painel de candidaturas)
- Tela que lista `Candidatura` com status, currículo e carta vinculados (equivalente ao "Job Hub" do aiApply)
- Botão de envio em massa das aprovadas

### Fase 10 — Mock Interview (GPT)
- Cliente `GptInterviewClient` em `common/ai/` — serviço separado do Claude, só pra prática de entrevista
- Sessão de mock interview vinculada a uma `Vaga` (perguntas contextualizadas pela descrição real)
- Sem custo: usar tier gratuito/chave própria da OpenAI

## Dívida técnica consciente

Coisas que estão assim de propósito, com o momento certo de resolver.

| Item | Situação hoje | Quando resolver |
|---|---|---|
| **API sem autenticação** | Não há `spring-boot-starter-security` no pom, então o bloco `spring.security.oauth2` do `application.yaml` é inerte e o Keycloak sobe sem ser usado. Qualquer um na rede acessa a API | Decisão do dono: uso local não precisa. **Obrigatório antes de qualquer deploy** (Railway/Render) |
| **`ddl-auto: update`** | O Hibernate cria e altera tabelas sozinho. Ele **adiciona** colunas mas nunca **remove** — foi exatamente isso que causou o `null value in column "education" violates not-null` quando o `Profile` foi reestruturado | Trocar por Flyway antes do primeiro deploy, ou assim que der preguiça de dropar o schema à mão |
| **Sem testes automatizados** | Tudo verificado via `curl`. O pom já tem Testcontainers + JUnit configurados, só falta escrever | Antes da Fase 4 — a partir da geração por IA, um bug fica caro (chamada paga à API) |
| **`.env` esteve versionado** | Corrigido: `.env` saiu do índice do git, entrou no `.gitignore`, e existe um `.env.example` de molde. **O histórico ainda contém os valores antigos** | Se o repositório for público algum dia, trocar as senhas (elas continuam legíveis em commits anteriores) |
| **Coleta síncrona** | `POST /collect` segura a requisição até acabar (~3s pra 621 vagas). Aceitável hoje | Se passar de ~10 boards, virar `@Async` e devolver 202 |

### Observações de escopo
- Seção "Voluntary self-identification" (EEOC) do aiApply **não entra** por padrão — específica de formulário americano, só se algum form real pedir
- Modo de aplicação fixo em "Review" (sempre com prévia) — não precisa ser configurável como no aiApply, já é regra de negócio fechada
