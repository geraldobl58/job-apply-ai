# SPEC 02 — Perfil mestre

> **Status:** Implemented
> **Depends on:** SPEC 01
> **Date:** 2026-09-08
> **Objective:** Persistir o currículo mestre (`Profile` + `Experience` + `Education`) com validação em cascata e CRUD via API, servindo de base pro matching futuro.

Spec retroativo — escrito depois da implementação, pra registro histórico. Não muda comportamento.

## Scope

**In:**

- Entidade `Profile` (raiz), `email` UNIQUE, agregando `Experience` e `Education` via `@OneToMany` com `cascade + orphanRemoval`.
- `skills` como `@ElementCollection<String>` — lado do perfil no matching futuro.
- DTOs de request com validação em cascata (`@Valid` nas listas aninhadas).
- `ProfileController`: `POST`, `GET`, `PUT /api/v1/profile`.
- `IProfileMapper` (MapStruct) com `@AfterMapping` religando `Experience.profile` e `Education.profile`.

**Out of scope (para futuras specs):**

- `DELETE /api/v1/profile` — não existe endpoint de remoção.
- Autenticação/autorização.
- Matching de skills contra vagas (SPEC 04).

## Data model

```java
// profile/entities/Profile.java
@Entity
@Table(name = "profile", uniqueConstraints = @UniqueConstraint(name = "uk_profile_email", columnNames = "email"))
class Profile {
  UUID id;                    // @GeneratedValue(UUID)
  String name;
  String email;                // UNIQUE
  String headline;             // "Senior Software Architect | Full Stack Developer"
  String location;
  String phone;
  String linkedinUrl;
  String githubUrl;
  String portfolioUrl;
  String description;          // TEXT, professional summary
  List<String> skills;         // @ElementCollection, tabela profile_skill
  List<Experience> experiences; // @OneToMany cascade+orphanRemoval, @OrderBy("startDate DESC")
  List<Education> educations;   // @OneToMany cascade+orphanRemoval, @OrderBy("endDate DESC")
  LocalDateTime createdAt;
  LocalDateTime updatedAt;
}

// profile/entities/Experience.java
@Entity
class Experience {
  UUID id;
  Profile profile;             // @ManyToOne, obrigatório
  String title;
  String company;
  String location;
  WorkMode workMode;            // common/enums/WorkMode
  LocalDate startDate;
  LocalDate endDate;            // null = emprego atual
  List<String> responsibilities; // @ElementCollection ordenada, tabela experience_responsibility

  @Transient boolean isCurrent();   // endDate == null
  @Transient String getDuration();  // "Jan 2020 - Present"
}

// profile/entities/Education.java
@Entity
class Education {
  UUID id;
  Profile profile;             // @ManyToOne, obrigatório
  String institution;
  String degree;
  String fieldOfStudy;
  LocalDate startDate;
  LocalDate endDate;            // null enquanto em andamento
  boolean inProgress;
  String description;           // até 1000 chars
}
```

```java
// profile/dto/ProfileRequestDTO.java — validação em cascata
@NotBlank name, @NotBlank @Email email, @NotBlank description,
@NotEmpty skills (cada item @NotBlank),
@NotEmpty @Valid experiences (List<ExperienceRequestDTO>),
@NotEmpty @Valid educations (List<EducationRequestDTO>)

// ExperienceRequestDTO: @NotBlank title/company, @NotNull @PastOrPresent startDate,
//   @PastOrPresent endDate, @NotEmpty responsibilities
// EducationRequestDTO: @NotBlank institution/degree, demais campos opcionais
```

## Implementation plan

1. Criar entidades `Profile`, `Experience`, `Education` com os relacionamentos e constraints acima.
2. Criar `ProfileRequestDTO`/`ProfileResponseDTO`, `ExperienceRequestDTO`/`ExperienceResponseDTO`, `EducationRequestDTO`/`EducationResponseDTO` com validação em cascata.
3. Criar `IProfileMapper` (MapStruct) com `@AfterMapping linkChildren` religando `profile` em cada `Experience`/`Education` depois do `toEntity`.
4. Criar `ProfileRepository`, `IProfileImpl`/`ProfileService` (`create` lança `DuplicateResourceException` → 409 em email duplicado; `findAll`; `update` usando o padrão de dirty-checking do Hibernate: carrega dentro de `@Transactional`, muta a entidade gerenciada, `.clear()` + `.addAll()` nas listas `orphanRemoval`).
5. Criar `ProfileController` com `POST`, `GET`, `PUT /{id}` em `/api/v1/profile`.

## Acceptance criteria

- [x] `POST /api/v1/profile` com email já cadastrado retorna `409`.
- [x] `POST /api/v1/profile` com `experiences` ou `educations` vazio retorna `400` (validação em cascata via `@Valid`).
- [x] `GET /api/v1/profile` retorna todos os perfis cadastrados.
- [x] `PUT /api/v1/profile/{id}` substitui completamente `experiences`/`educations` sem deixar registros órfãos no banco (`orphanRemoval` funcionando).
- [x] Uma `Experience` com `endDate = null` tem `isCurrent() == true` e `getDuration()` retorna `"Mon yyyy - Present"`.

## Decisions

- **Yes:** `email` UNIQUE em `Profile` (`uk_profile_email`). Impede duplicar o dono do currículo — importante pro matching single-owner da SPEC 04.
- **Yes:** entidade JPA faz o papel de domínio direto, sem mapper entidade↔domínio separado. Decisão arquitetural do projeto (package-by-feature, não Clean Architecture) — mais simples pra um projeto pessoal single-user.
- **Yes:** `endDate == null` significa emprego atual, sem campo booleano redundante — `isCurrent()` é `@Transient`, derivado.
- **Yes:** `WorkMode` vive em `common/enums` (não duplicado em `profile`/`job`) — evita `REMOTE` de um lado divergir do outro no matching da SPEC 04.

## What is **not** in this spec

- `DELETE /api/v1/profile`.
- Autenticação/autorização.
- Matching de skills (SPEC 04).

Cada um desses, se for implementado, entra em spec própria.
