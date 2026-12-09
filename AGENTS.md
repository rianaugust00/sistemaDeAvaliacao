# AGENTS.md — Sistema de Avaliação

> Leia este arquivo inteiro antes de qualquer tarefa. Ele vale para **todo agente** (Claude Code, Codex ou outro) que trabalhar neste repositório.

## 1. O que é o projeto

Sistema web que substitui a pesquisa de satisfação em papel de um motel (uma unidade).

- **Totem** — o hóspede responde ao questionário no tablet fixado na parede do quarto ou pelo QR code do quarto. Sem login.
- **Admin** — a gestão do motel, no computador e com login, analisa os dados, edita o questionário, gerencia quartos e configura a recompensa.

Decisões de produto: `docs/decisoes.html`. **Não reabra decisões já tomadas**; se algo parecer errado, registre a dúvida no resumo da tarefa.

## 2. Mapa da documentação

| Arquivo | Quando ler |
|---|---|
| `docs/arquitetura.md` | Sempre: estrutura de pastas, módulos, fluxos e telas |
| `docs/modelo-dados.md` | Tarefas de banco, entidades, consultas do painel |
| `docs/api.md` | **Contrato** entre backend e frontend. Fonte da verdade dos endpoints |
| `docs/infra.md` | Docker, variáveis de ambiente, deploy |
| `docs/roadmap.md` | Lista de tarefas (IDs `T-xx`), dependências e critérios de aceite |
| `docs/agentes.md` | Como as tarefas são distribuídas entre agentes |

## 3. Stack

| Camada | Tecnologia |
|---|---|
| Backend | Java 25 (LTS), Spring Boot 4.x, Spring Modulith, Spring Data JPA, Spring Security, Flyway, Maven |
| Banco | PostgreSQL 17 |
| Frontend | React 19 + TypeScript (Vite), React Router, TanStack Query, React Hook Form + Zod, Tailwind CSS + shadcn/ui, Recharts |
| Contrato | springdoc-openapi (backend gera o OpenAPI) → `openapi-typescript` (frontend gera os tipos) |
| Testes | JUnit 5 + Testcontainers (backend), Vitest + Testing Library (frontend), Playwright (ponta a ponta) |
| Infra | Docker Compose, Caddy (HTTPS), GitHub Actions |

Use sempre a **última versão estável** de cada dependência no momento de criar o projeto (tarefa T-01) e fixe as versões. Não invente APIs: se não tiver certeza de que um método/anotação existe na versão usada, consulte a documentação oficial.

## 4. Estrutura do repositório

```
/
├─ AGENTS.md · CLAUDE.md · README.md
├─ docker-compose.yml          # postgres + backend + frontend (dev)
├─ backend/                    # Spring Boot (Maven)
├─ frontend/                   # React + Vite (uma app: rotas /t, /q e /admin)
└─ docs/
```

Detalhes de pacotes e pastas: `docs/arquitetura.md`.

## 5. Comandos

```bash
docker compose up -d postgres                 # só o banco
cd backend && ./mvnw spring-boot:run          # API em http://localhost:8080
cd backend && ./mvnw verify                   # testes + verificação de módulos
cd frontend && npm run dev                    # app em http://localhost:5173
cd frontend && npm run test                   # testes unitários
cd frontend && npm run gen:api                # regenera tipos a partir do OpenAPI
docker compose up --build                     # tudo junto
```

## 6. Convenções

### Idioma e nomes
- **Domínio em português, sem acentos** nos identificadores: `Avaliacao`, `Quarto`, `notaNps`.
- Termos técnicos do framework continuam em inglês: `Controller`, `Service`, `Repository`, `Dto`.
- Banco em `snake_case`; Java/TS em `camelCase`; classes e componentes em `PascalCase`.
- Textos da interface em português do Brasil, com acentos.

### Backend
- Um pacote por módulo (`questionario`, `quarto`, `avaliacao`, `recompensa`, `painel`, `usuario`, `compartilhado`). Um módulo só usa outro pela **API pública** dele (classes no pacote raiz do módulo). Subpacotes `interno` são privados — o Spring Modulith quebra o build se forem acessados de fora.
- Controllers recebem/retornam **DTOs** (`record`), nunca entidades JPA.
- Validação com Bean Validation (`@Valid`, `@NotNull`…) nos DTOs; regras de negócio no `Service`.
- Erros no formato **Problem Details (RFC 9457)**, via `@RestControllerAdvice` em `compartilhado`.
- Alteração de banco **somente por migração Flyway** nova (`V{n}__descricao.sql`). Nunca edite uma migração já commitada.
- Datas em `TIMESTAMPTZ` / `Instant`; relatórios agrupam no fuso `America/Sao_Paulo`.

### Frontend
- Tipos da API vêm **somente** de `src/api/schema.d.ts` (gerado). Não escreva tipos de API à mão.
- Chamadas HTTP via TanStack Query em `src/api/`. Componentes não chamam `fetch` direto.
- Formulários com React Hook Form + Zod.
- Totem: botões grandes (mín. 56 px de altura), fonte legível a 1 m, funciona em retrato e paisagem.

### Contrato da API
- `docs/api.md` é a fonte da verdade. **Agentes de backend ou frontend não mudam o contrato sozinhos**: se precisar mudar, pare e descreva a mudança no resumo; o orquestrador atualiza `docs/api.md` primeiro.

### Git
- Branch por tarefa: `feat/T-xx-descricao-curta` (ou `fix/…`, `docs/…`).
- Commits no padrão Conventional Commits, em português: `feat(avaliacao): registra resposta do totem`.
- Nunca commitar `.env`, senhas ou tokens. Use `.env.example`.

## 7. Privacidade (LGPD)

- Nome e e-mail são **opcionais** e só são gravados se o hóspede marcar o consentimento.
- Dados pessoais ficam **somente** na tabela `avaliacao_contato`, separados das respostas.
- Nunca registre nome, e-mail ou token de quarto em logs.
- O admin pode apagar os dados de contato de uma avaliação sem apagar as respostas.

## 8. Código didático (obrigatório)

O dono do projeto está **aprendendo** Java, Spring Boot e TypeScript. Portanto:

1. Comente o **porquê** e o **conceito**, não o óbvio. Ex.: explique o que `@Transactional` garante na primeira vez que aparece num arquivo; não comente `i++`.
2. Na primeira ocorrência de um conceito importante (injeção de dependência, DTO, migração, hook do React, query cache), escreva um comentário curto explicando-o.
3. Prefira código claro a código esperto.
4. **Toda tarefa termina com um resumo** neste formato:

```markdown
## Resumo da tarefa T-xx
**O que foi feito:** …
**Arquivos principais:** …
**Conceitos aprendidos:** (2 a 4 conceitos, explicados em linguagem simples)
**Como testar:** (comandos ou passos)
**Pendências/dúvidas:** …
```

## 9. Definição de pronto

Uma tarefa só está pronta quando:
- [ ] Atende aos critérios de aceite em `docs/roadmap.md`.
- [ ] Testes novos escritos e `./mvnw verify` / `npm run test` passando.
- [ ] Sem violação de módulos nem mudança de contrato não combinada.
- [ ] Comentários didáticos e resumo da tarefa entregues.
