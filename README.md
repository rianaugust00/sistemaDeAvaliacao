# Sistema de Avaliação

Pesquisa de satisfação digital para motel: o hóspede responde no **tablet do quarto** ou por **QR code**, e a gestão analisa os resultados em um **painel administrativo**.

> Status: **F0 — Fundação**. Acompanhe em [`docs/roadmap.md`](docs/roadmap.md).

## Documentação

| Documento | Conteúdo |
|---|---|
| [`AGENTS.md`](AGENTS.md) | Regras do projeto (leitura obrigatória para pessoas e agentes) |
| [`docs/decisoes.html`](docs/decisoes.html) | Decisões de produto (abrir no navegador) |
| [`docs/arquitetura.md`](docs/arquitetura.md) | Módulos, telas e fluxos |
| [`docs/modelo-dados.md`](docs/modelo-dados.md) | Banco de dados |
| [`docs/api.md`](docs/api.md) | Contrato da API |
| [`docs/infra.md`](docs/infra.md) | Docker, ambientes e deploy |
| [`docs/roadmap.md`](docs/roadmap.md) | Tarefas e status |
| [`docs/agentes.md`](docs/agentes.md) | Desenvolvimento com agentes em paralelo (T3 Code) |

## Pré-requisitos

| Ferramenta | Versão | Para quê |
|---|---|---|
| Git | 2.40+ | Versionamento e worktrees dos agentes |
| Docker + Docker Compose | recente | Banco de dados local |
| Java (JDK) | 25 | Backend (a partir da T-02) |
| Node.js | 22 LTS ou mais novo | Frontend (a partir da T-03) |

## Como rodar

```bash
# 1. Configurar variáveis de ambiente
cp .env.example .env          # edite as senhas

# 2. Subir o banco
docker compose up -d postgres
docker compose ps             # STATUS deve mostrar "healthy"

# 3. Backend (após T-02)
cd backend && ./mvnw spring-boot:run      # http://localhost:8080

# 4. Frontend (após T-03)
cd frontend && npm install && npm run dev # http://localhost:5173
```

Parar o banco: `docker compose down` (os dados ficam no volume `postgres-dados`).
Apagar também os dados: `docker compose down -v`.

## Estrutura

```
├─ AGENTS.md · CLAUDE.md · README.md
├─ docker-compose.yml   # banco local
├─ .env.example         # modelo de variáveis de ambiente
├─ backend/             # Spring Boot (T-02)
├─ frontend/            # React + Vite (T-03)
└─ docs/
```
