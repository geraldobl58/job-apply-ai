# Job Apply AI

Ferramenta pessoal de automação de candidaturas: coleta vagas de ATS com API aberta (Greenhouse, Lever), calcula quanto cada vaga combina com o seu perfil e, futuramente, gera currículo/carta sob medida via API da Claude.

Uso pessoal, single-user, sem multi-tenant. Não é um produto comercial.

## Onde estamos

| Fase | Status |
|---|---|
| 0 — Setup | ✅ |
| 1 — Perfil mestre | ✅ |
| 2 — Vaga + Coleta | ✅ |
| 3 — Matching/Score | ✅ |
| 4+ — Geração de conteúdo, fila de aprovação, tracking... | ver [`job-apply-ai-be/roadmap-job-apply-ai.md`](job-apply-ai-be/roadmap-job-apply-ai.md) |

Detalhamento de cada fase (escopo, modelo de dados, decisões) vive em [`specs/`](specs), seguindo o método spec-driven (`/spec` e `/spec-impl`).

## Como rodar

```bash
# 1. Banco (Postgres)
cd job-apply-ai-be
cp .env.example .env   # só na primeira vez
docker compose up -d

# 2. API (porta 8081)
./mvnw spring-boot:run

# 3. Frontend (porta 3000)
cd ../job-apply-ai-fe
npm run dev
```

Com a API no ar, a documentação interativa dos endpoints fica em **http://localhost:8081/swagger-ui/index.html**.

## Como funciona hoje

O fluxo completo é: **cadastrar o perfil → coletar vagas → ver o quanto cada uma combina com você**. Não tem tela de busca no frontend ainda — tudo abaixo é feito direto pela API (Swagger ou `curl`).

### 1. Cadastrar o perfil mestre

Sem um `Profile` cadastrado, nenhuma vaga recebe `matchScore`.

```bash
curl -X POST http://localhost:8081/api/v1/profile \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Seu Nome",
    "email": "voce@example.com",
    "description": "Resumo profissional.",
    "skills": ["Java", "Spring Boot", "React"],
    "experiences": [{
      "title": "Software Engineer",
      "company": "Empresa X",
      "startDate": "2023-01-01",
      "responsibilities": ["O que você fez"]
    }],
    "educations": [{
      "institution": "Faculdade Y",
      "degree": "Bacharelado"
    }]
  }'
```

`skills` é a lista que entra na comparação com a descrição de cada vaga — quanto mais específica, melhor o `matchScore`.

### 2. Configurar quais empresas coletar

Edite o bloco `collector` em `job-apply-ai-be/src/main/resources/application.yaml` com os boards que te interessam (o board é o identificador da empresa na URL pública de vagas dela):

```yaml
collector:
  enabled: true
  cron: "0 0 7 * * *"   # coleta automática todo dia às 07:00
  greenhouse:
    boards: [stripe, netflix]   # boards.greenhouse.io/<board>
  lever:
    boards: [leverdemo]          # jobs.lever.co/<board>
```

### 3. Coletar vagas

```bash
# dispara a coleta na hora, sem esperar o cron
curl -X POST http://localhost:8081/api/v1/job/collect
# -> {"fetched":621,"created":58,"duplicates":563}
```

Cada vaga nova já sai com o `matchScore` calculado contra o `Profile` atual.

### 4. Procurar vagas (com matching)

```bash
# só as que batem com o limiar atual (padrão 50%)
curl http://localhost:8081/api/v1/job

# todas, sem filtro nenhum
curl "http://localhost:8081/api/v1/job?minScore=0"

# só as com pelo menos 70% de match
curl "http://localhost:8081/api/v1/job?minScore=70"

# só as que você marcou como salva
curl http://localhost:8081/api/v1/job/saved
```

Uma vaga abaixo do limiar **não é deletada** — ela só some da listagem padrão. `?minScore=0` sempre mostra tudo que já foi coletado.

### 5. Ajustar o limiar de match

```bash
curl http://localhost:8081/api/v1/match-rule
curl -X PUT http://localhost:8081/api/v1/match-rule \
  -H "Content-Type: application/json" \
  -d '{"thresholdPercentage": 60}'
```

### 6. Recalcular o match depois de editar o perfil

Atualizar o `Profile` **não** recalcula sozinho o `matchScore` das vagas já coletadas — é sempre sob demanda:

```bash
curl -X PUT http://localhost:8081/api/v1/profile/{id} -d '{ ... }'
curl -X POST http://localhost:8081/api/v1/job/match
# -> {"updated":621}
```

### 7. Cadastrar uma vaga manualmente

Pra uma vaga fora do Greenhouse/Lever (ex.: achou no LinkedIn e quer acompanhar aqui mesmo):

```bash
curl -X POST http://localhost:8081/api/v1/job \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Backend Engineer",
    "company": "Acme Corp",
    "description": "Descrição completa da vaga...",
    "url": "https://exemplo.com/vaga",
    "source": "MANUAL"
  }'
```

Também recebe `matchScore` na hora.

## Documentação

- [`job-apply-ai-be/roadmap-job-apply-ai.md`](job-apply-ai-be/roadmap-job-apply-ai.md) — regras de negócio, stack e roadmap completo.
- [`specs/`](specs) — spec de cada fase (escopo, modelo de dados, decisões).
- [`CLAUDE.md`](CLAUDE.md) — arquitetura e convenções de código de cada app (backend e frontend).
- Swagger: http://localhost:8081/swagger-ui/index.html (com a API rodando).
