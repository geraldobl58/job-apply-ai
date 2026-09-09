# SPEC 10 — Export do currículo e da carta em `.docx`

> **Status:** Implementado
> **Depends on:** SPEC 06, SPEC 07, SPEC 09
> **Date:** 2026-09-09
> **Objective:** Gerar e disponibilizar pra download um arquivo `.docx` do currículo e outro da carta de apresentação de cada `Candidatura`, seguindo o checklist de ATS renderizável do roadmap (coluna única, sem tabelas/imagens, nome de arquivo padronizado).

## Scope

**In:**

- Dependência nova no `pom.xml`: `org.apache.poi:poi-ooxml`.
- `GET /api/v1/application/{jobId}/resume.docx` — gera e devolve o `.docx` do currículo a partir do `resumeContent` salvo.
- `GET /api/v1/application/{jobId}/cover-letter.docx` — gera e devolve o `.docx` da carta a partir do `coverLetterContent` salvo. `404` se a carta ainda não foi gerada.
- Nome do arquivo padronizado: `Nome_Sobrenome_Cargo.docx` pro currículo (ex.: `Geraldo_Luiz_Software_Engineer_Intern.docx`), `Nome_Sobrenome_Cargo_Carta.docx` pra carta — sanitizado (sem acento, sem espaço, sem caractere especial).
- Layout do `.docx` seguindo o checklist de ATS renderizável: coluna única, sem tabelas, sem imagens/ícones, sem conteúdo em header/footer, cabeçalhos de seção padrão (`Experience`, `Education`, `Skills`), bullets simples.
- Download liberado em **qualquer status** da `Candidatura` — serve de preview pra decidir a aprovação, não só depois de `APROVADA`.
- `.docx` gerado sob demanda a cada request (não fica cacheado/persistido no banco).

**Out of scope (para futuras specs):**

- Endpoint único que devolve os dois arquivos compactados num `.zip` — dois downloads separados é suficiente e mais simples.
- Cache/persistência do binário gerado (ex.: coluna `bytea`) — gerar sob demanda é barato o bastante (conteúdo já está salvo como JSON).
- Edição manual do currículo/carta antes de exportar — já é fora de escopo desde a SPEC 09.
- Itens do checklist de ATS que não são sobre o arquivo renderizado (abreviações por extenso, keywords naturais) — já cobertos na validação de texto da SPEC 06.
- Qualquer envio automatizado do arquivo gerado (e-mail, upload pro ATS) — Fase 6, spec própria.

## Data model

Esta spec não introduz entidade nova, só um DTO de transporte interno (não é resposta JSON — o controller devolve o binário direto):

```java
// application/dto/DocxFileDTO.java
record DocxFileDTO(String filename, byte[] content) {}
```

Convenções:

- `Nome_Sobrenome` = primeiro + último token de `Profile.name` (não o nome completo — `"Geraldo Barbosa Luiz"` vira `Geraldo_Luiz`), leitura literal do padrão `Nome_Sobrenome_Cargo` do roadmap.
- Sanitização do nome de arquivo: normaliza acentos (Unicode NFD, remove os diacríticos, mantém a letra base — `"ã"` → `"a"`), troca qualquer caractere que não seja `[A-Za-z0-9]` por `_`, colapsa `_` repetido, corta o trecho do `Cargo` se o nome final passar de ~150 caracteres.
- Bullets no `.docx` são texto prefixado com `"• "`, não lista numerada nativa do Word (evita a complexidade do XML de numeração do POI só pra atender um requisito que já fica visualmente satisfeito).

## Implementation plan

1. Adicionar `org.apache.poi:poi-ooxml` (versão estável mais recente disponível) no `pom.xml`.
2. Criar `application/dto/DocxFileDTO.java`.
3. Criar `application/services/impl/IResumeDocxImpl.java` — `byte[] render(ResumeContentDTO content, Profile profile, Job job)`.
4. Criar `application/services/ResumeDocxService.java` implementando a interface: monta o `.docx` via `XWPFDocument` — headline (destaque), summary, seção `Skills` (lista separada por vírgula ou uma por linha), seção `Experience` (cargo/empresa/período em negrito + bullets do cargo prefixados com `"• "`), seção `Education` (grau, instituição, período). Sem tabela, sem imagem, sem header/footer.
5. Criar `application/services/impl/ICoverLetterDocxImpl.java` + `application/services/CoverLetterDocxService.java` — mesmo padrão de `XWPFDocument`, um parágrafo por item de `paragraphs()`, sem cabeçalhos de seção (é uma carta corrida).
6. Criar `application/services/FilenameSanitizer.java` — método estático que recebe `Profile` + `Job` (+ sufixo opcional tipo `"Carta"`) e devolve o nome de arquivo já sanitizado, conforme a convenção acima.
7. Adicionar `resumeDocx(UUID jobId)` e `coverLetterDocx(UUID jobId)` em `IApplicationImpl`, retornando `DocxFileDTO`.
8. Implementar os dois em `CandidaturaService`: busca `Candidatura` (404 via `findCandidaturaOrThrow`), busca `Profile` (404), deserializa `resumeContent`/`coverLetterContent` (404 específico — `"Cover letter for job '{id}' not found — gere a carta antes de exportar"` — se `coverLetterContent` for `null`), chama o renderer correspondente, monta o `filename` via `FilenameSanitizer`.
9. Adicionar os endpoints em `ApplicationController`: `GET /{jobId}/resume.docx` e `GET /{jobId}/cover-letter.docx`, devolvendo `ResponseEntity<byte[]>` com `Content-Type: application/vnd.openxmlformats-officedocument.wordprocessingml.document` e `Content-Disposition: attachment; filename="..."`.

## Acceptance criteria

- [x] `GET /{jobId}/resume.docx` numa `Candidatura` existente devolve um arquivo `.docx` válido (abre normalmente no Word/LibreOffice/Google Docs) com headline, summary, skills, experiences (com bullets) e educations.
- [x] O nome do arquivo do currículo segue `Nome_Sobrenome_Cargo.docx`, sem acento/espaço/caractere especial.
- [x] `GET /{jobId}/cover-letter.docx` numa `Candidatura` com carta já gerada devolve `.docx` com os parágrafos da carta.
- [x] `GET /{jobId}/cover-letter.docx` numa `Candidatura` **sem** carta gerada ainda devolve `404`.
- [x] Os dois endpoints devolvem `404` pra uma vaga sem `Candidatura`.
- [x] O `.docx` gerado não contém tabelas, imagens nem conteúdo em header/footer.
- [x] Download funciona em qualquer status da `Candidatura` (`GERADA`, `AGUARDANDO_APROVACAO`, `APROVADA`, etc.), sem exigir aprovação prévia.

## Decisions

- **Yes:** exportar currículo **e** carta nesta spec — o setup da biblioteca é o mesmo, o esforço extra é só o conteúdo (recomendação aceita pelo usuário).
- **Yes:** download liberado em qualquer status — é o próprio preview que ajuda a decidir a aprovação; travar em `APROVADA` inverteria a ordem lógica (recomendação aceita pelo usuário).
- **Yes:** Apache POI (`poi-ooxml`) — padrão de mercado pra `.docx` em Java, ativamente mantida, sem custo (recomendação aceita pelo usuário).
- **No:** `docx4j` ou outra biblioteca — POI é mais usada e mais documentada pro caso de uso (documento simples, sem template complexo).
- **Yes:** bullets como texto prefixado `"• "` em vez de lista numerada nativa do Word — evita a complexidade do XML de numeração do POI (`numbering.xml`) só pra atender um requisito ("bullets simples") que já fica satisfeito visualmente com o prefixo.
- **Yes:** `Nome_Sobrenome` = primeiro + último token de `Profile.name`, não o nome completo — leitura literal do padrão `Nome_Sobrenome_Cargo` do roadmap (recomendação aceita pelo usuário).
- **Yes:** sufixo `_Carta` no nome do arquivo da carta — evita colisão de nome com o do currículo quando os dois são baixados na mesma pasta.
- **No:** endpoint único devolvendo um `.zip` com os dois arquivos — o roadmap não pede isso; dois downloads separados é mais simples e suficiente.
- **No:** cachear/persistir o binário gerado no banco (`bytea`) — gerar sob demanda é barato (conteúdo já está salvo como JSON) e evita ter dois formatos pra manter sincronizados.

## Risks

| Risk | Mitigation |
|---|---|
| Apache POI adiciona um jar relativamente grande (~10MB) às dependências do projeto | Aceitável — é uma única dependência bem estabelecida, sem transitivas problemáticas conhecidas |
| Sanitização de nome de arquivo agressiva demais pode deixar nomes estranhos com acentos/caracteres especiais no `Profile.name` ou `Job.title` | Normalização Unicode NFD remove só o diacrítico, mantém a letra base (`"ã"` → `"a"`, não `""`), evitando perda de legibilidade |
| `Job.title` muito longo deixa o nome de arquivo gigante | Corte no comprimento total (~150 caracteres) já previsto na convenção de sanitização |

## What is **not** in this spec

- `.zip` com os dois arquivos num único download.
- Cache/persistência do binário gerado.
- Edição manual do conteúdo antes de exportar.
- Envio automatizado do arquivo (Fase 6).

Cada um desses, se for implementado, entra em spec própria.
