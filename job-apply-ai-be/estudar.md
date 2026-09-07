# O que estudar — guia baseado no código deste projeto

Cada item aponta pro arquivo onde ele aparece de verdade aqui. Ler o conceito e depois
abrir o arquivo funciona melhor do que tutorial genérico, porque você já sabe qual problema
aquilo resolveu.

A ordem importa: o **Nível 1** é o que já está te mordendo. O **Nível 4** só faz sentido
depois do resto.

---

## Nível 1 — Já apareceu como bug no projeto

Estes cinco causaram erro real aqui. Se ficar só um, que seja este bloco.

### 1.1 Ciclo de vida de uma entidade JPA (transient → managed → detached)

**Onde:** `profile/services/ProfileService.java:43`

Uma entidade carregada dentro de `@Transactional` fica **managed**: o Hibernate observa as
mudanças e gera o `UPDATE` sozinho no fim. Você não chama `save()` — chamar é redundante.
Fora da transação ela vira **detached** e mudanças não são gravadas.

Isso explica dois bugs que aconteceram:

- **`createdAt` vinha `null` no POST.** `@CreationTimestamp` só é preenchido quando o
  `INSERT` acontece de fato — e o Hibernate adia isso até o commit. Como o mapper convertia
  pra DTO *antes* do commit, lia um campo ainda vazio. `saveAndFlush()` força o `INSERT`
  na hora.
- **`updatedAt` não mudava no PUT do perfil.** Não era bug: só as tabelas filhas mudaram,
  a linha `profile` em si não teve `UPDATE`, então `@UpdateTimestamp` corretamente não
  disparou.

**Estude:** persistence context, `flush()`, dirty checking, `save` vs `saveAndFlush`.

### 1.2 `orphanRemoval` e por que coleção se limpa, não se troca

**Onde:** `profile/services/ProfileService.java:64-71`

```java
existing.getSkills().clear();
existing.getSkills().addAll(incoming.getSkills());   // ✅
// existing.setSkills(incoming.getSkills());          // ❌ estoura no flush
```

Com `orphanRemoval = true` o Hibernate embrulha a lista numa `PersistentBag` própria pra
rastrear o que saiu. Trocar a instância joga esse rastreador fora e ele lança
*"A collection with cascade=all-delete-orphan was no longer referenced"*.

### 1.3 Query methods do Spring Data são contrato de nome

**Onde:** `job/repositories/JobRepository.java`

`findAllByOrderByCreatedAtDesc()` funciona porque existe um campo `createdAt` na entidade.
Quando o campo se chamava `collectedAt` e foi renomeado, o método virou
`PropertyReferenceException` **no startup** — a aplicação nem subia, e o erro não apontava
pro método.

**Regra prática:** renomeou campo de entidade? Procure o nome antigo em `repositories/`,
em `@Index(columnList=...)` e em `@OrderBy`.

### 1.4 Bean Validation tem que espelhar o schema

**Onde:** `job/dto/JobRequestDTO.java` vs `job/entities/Job.java`

Todo `nullable = false` na entidade precisa de um `@NotNull`/`@NotBlank` no DTO. Sem isso o
`null` atravessa a validação e explode no `INSERT` — o cliente recebe **500** (erro nosso)
em vez de **400** (erro dele).

**Estude:** `@Valid` em cascata (é o que faz a validação entrar nas listas aninhadas de
`ProfileRequestDTO`), e `@RestControllerAdvice` (`common/exceptions/GlobalExceptionHandler`).

### 1.5 Request DTO ≠ Response DTO

**Onde:** `job/dto/` e `job/mapper/IJobMapper.java`

Não são "quase a mesma classe". São contratos opostos:

| | Request | Response |
|---|---|---|
| direção | cliente → API | API → cliente |
| tem `id`, `createdAt` | não | sim |
| tem validação | sim | não |
| campos internos (`matchScore`, `saved`) | **não** | sim |

Se `matchScore` estivesse no request, um cliente mandaria `"matchScore": 99.9` e
envenenaria o ranking. Por isso o mapper tem `@Mapping(target = "matchScore", ignore = true)`.

---

## Nível 2 — O que você usa todo dia sem ter estudado a fundo

### 2.1 Injeção de dependência: por que interface + implementação

**Onde:** `job/services/impl/IJobImpl.java` (contrato) e `job/services/JobService.java`

O `JobController` depende de `IJobImpl`, não de `JobService`. Na prática isso te dá:
trocar a implementação sem tocar no controller, e testar o controller com um mock.

**O truque mais forte do projeto:** `JobCollectorService` recebe
`List<JobBoardClient> clients` — o Spring injeta **todos** os beans que implementam a
interface. Criar um `WellfoundClient` novo faz ele entrar na coleta automaticamente, sem
editar o collector. Isso é o padrão *Strategy* + DI.

**Estude:** injeção por construtor (o que `@RequiredArgsConstructor` gera), por que
`@Autowired` em campo é desencorajado, `@Qualifier`, injeção de coleções.

### 2.2 `@Transactional` — onde começa e onde termina

**Onde:** `job/services/JobCollectorService.java:56` (repare que ele **não** tem a anotação)

Três coisas que quebram e não são óbvias:

1. **`LazyInitializationException`** — acessar `profile.getExperiences()` fora da transação
   falha, porque a sessão já fechou. É por isso que a conversão pra DTO acontece *dentro*
   do service, não no controller.
2. **Auto-invocação não funciona.** `this.metodoTransacional()` dentro da mesma classe
   ignora a anotação — o Spring intercepta via proxy, e chamada interna não passa pelo proxy.
3. **Não abrace I/O de rede numa transação.** O `collect()` faz HTTP que pode levar 30s;
   se ele fosse `@Transactional`, seguraria uma conexão do pool esperando a internet.

**Estude:** proxies do Spring (CGLIB), `propagation`, `readOnly = true`, e por que
`SimpleJpaRepository` já é transacional por dentro.

### 2.3 N+1 queries

**Onde:** `job/repositories/JobRepository.java` (`findAllUrls`) e `@BatchSize` em `Profile`

O coletor traz 621 vagas. Chamar `existsByUrl()` pra cada uma = 621 `SELECT`s. Uma consulta
só trazendo a coluna `url` pra um `Set` resolve tudo em memória.

O mesmo problema do outro lado: listar 10 perfis e acessar `getExperiences()` de cada um
dispara 1 + 10 queries. `@BatchSize(size = 20)` agrupa; `JOIN FETCH` / `@EntityGraph`
resolve de vez.

**Estude:** `FetchType.LAZY` vs `EAGER`, `@EntityGraph`, `JOIN FETCH`, e ligar
`spring.jpa.properties.hibernate.generate_statistics` pra contar queries.

### 2.4 `@ConfigurationProperties` em vez de `@Value`

**Onde:** `common/scraping/CollectorProperties.java`

Dá tipagem (`boolean`, `int`, `List<String>`), agrupa a configuração num lugar só e
permite validar. `@Value("${...}")` espalhado por dez classes é como isso costuma começar
e ninguém mais sabe o que é configurável.

Ligado a isso: **`@ConditionalOnProperty`** no `JobCollectionScheduler`. Diferente de um
`if (enabled) return` dentro do método — o bean nem é criado, então não sobra tarefa
agendada fantasma.

---

## Nível 3 — Necessário pras próximas fases do roadmap

### 3.1 Testes (Fase 3 em diante)

O `pom.xml` já tem tudo configurado e **zero testes escritos**. Ordem sugerida:

1. `@DataJpaTest` + Testcontainers — testa repositório contra um Postgres real em container
2. `@WebMvcTest` + `MockMvc` — testa controller com o service mockado
3. JUnit puro + Mockito — testa a regra de negócio do service

Comece pelo `JobCollectorService`: mocke o `JobBoardClient`, devolva `RawJob` de mentira e
verifique que a deduplicação funciona. É teste rápido, sem rede, sem banco.

### 3.2 Migrations com Flyway

`ddl-auto: update` adiciona coluna mas nunca remove. Foi assim que uma coluna `education`
antiga, `NOT NULL`, sobreviveu à reestruturação do `Profile` e derrubou todo `POST`.

**Estude:** `V1__baseline.sql`, versionamento incremental, e como gerar o baseline a partir
de um schema que já existe.

### 3.3 Chamar a API da Anthropic (Fase 4)

- Chave de API em variável de ambiente, **nunca** no `application.yaml` versionado
- Timeout e retry com *backoff* — chamada de LLM é lenta e falha às vezes
- Custo por token: cachear resultado por vaga, não regenerar à toa
- *Structured output* (pedir JSON) pra validar o checklist de ATS programaticamente

### 3.4 Paginação

`GET /api/v1/job` hoje devolve 621 objetos com descrições de até 12 mil caracteres num
único JSON. Funciona, mas não escala.

**Estude:** `Pageable`, `Page<T>`, e **projeções** — a listagem não precisa da descrição
inteira, só de título/empresa/score. Uma interface de projeção faz o Hibernate selecionar
só essas colunas.

---

## Nível 4 — Aprofundamento

- **Índices no Postgres** — `job` tem quatro. Rode `EXPLAIN ANALYZE` numa query e veja se
  o índice é usado de verdade. Índice que ninguém usa só custa escrita.
- **`equals`/`hashCode` em entidade JPA** — o projeto usa
  `@EqualsAndHashCode(onlyExplicitlyIncluded = true)` só com o `id`. Entenda por que incluir
  todos os campos quebra quando a entidade entra num `Set` antes de ter id.
- **Records vs classes** — `RawJob` é record (imutável, dado de passagem), `Job` é classe
  (mutável, gerenciada pelo JPA). JPA exige construtor sem argumentos, então entidade não
  pode ser record.
- **Cron do Spring** — 6 campos, não 5 como o cron do Unix. O primeiro é **segundo**.
  `"0 0 7 * * *"` = 07:00. `"0 0 7 * * ?"` (sintaxe Quartz) **não** funciona no `@Scheduled`.

---

## Ordem sugerida de estudo

| Semana | Foco | Entregável concreto |
|---|---|---|
| 1 | 1.1 a 1.5 — releia os arquivos citados | explicar em voz alta por que `saveAndFlush` foi necessário |
| 2 | 2.1 e 2.2 | escrever o `MatchService` da Fase 3 sozinho |
| 3 | 3.1 | primeiro teste do `JobCollectorService` |
| 4 | 2.3 e 3.4 | paginar `GET /api/v1/job` |

---

## Coisas específicas do Spring Boot 4 que os tutoriais ainda não cobrem

O Boot 4.1 é recente e a maioria do conteúdo online é Boot 3. Já bateu aqui:

- **Jackson 3** (`tools.jackson.*`, não `com.fasterxml.jackson.databind`).
  `SORT_PROPERTIES_ALPHABETICALLY` virou `true` por padrão — foi o que jogou o JSON em
  ordem alfabética. Desligado em `common/config/JacksonConfig`. As *anotações*
  (`@JsonProperty`) seguem em `com.fasterxml.jackson.annotation`.
- **Clients HTTP em starters separados.** `RestClient.Builder` não existe sem
  `spring-boot-starter-restclient`; a aplicação falhava no startup com
  *"No qualifying bean of type RestClient$Builder"*.
- **`JsonMapperBuilderCustomizer`** substituiu o `Jackson2ObjectMapperBuilderCustomizer`.

**Se um tutorial não compilar, o problema costuma ser este.** Confira a versão do Boot antes
de suspeitar do seu código.
