# Roadmap e tarefas

Cada tarefa tem um **ID** (`T-xx`), um **agente** responsável, **dependências** e **critérios de aceite**. Tarefas sem dependência entre si podem rodar em paralelo (ver `docs/agentes.md`).

Agentes: **BE** = backend · **FE** = frontend · **QA** = testes e revisão · **ORQ** = orquestrador.

## Status

Mantido pelo orquestrador. Estados: Pendente · Em andamento · Em revisão · Concluída.

| Fase | Tarefas | Status |
|---|---|---|
| F0 | T-01 a T-04 | T-01 e T-02 em revisão (aguardando Docker para validar) · T-03 em andamento (T3) |
| F1 | T-10 a T-17 | T-10, T-11 e T-12 em revisão (aguardando Docker para validar) |
| F2 | T-20 a T-23 | Pendente |
| F3 | T-30 a T-35 | Pendente |
| F4 | T-40 a T-42 | Pendente |
| F5 | T-50 a T-53 | Pendente |

## Visão geral

```mermaid
flowchart LR
    F0[F0 Fundação] --> F1[F1 Backend núcleo]
    F0 --> F2[F2 Totem]
    F1 --> F3[F3 Admin]
    F2 --> F3
    F3 --> F4[F4 Painel]
    F4 --> F5[F5 Produção]
```

F1 e F2 rodam **em paralelo**: o frontend do totem usa mocks (MSW) baseados em `docs/api.md` até o backend ficar pronto.

---

## F0 — Fundação (sequencial)

### T-01 · Estrutura do repositório · ORQ
- `git init`, `.gitignore`, `.editorconfig`, `README.md`, `.env.example`, `docker-compose.yml` (postgres).
- **Aceite:** `docker compose up -d postgres` sobe o banco; README explica como rodar.

### T-02 · Esqueleto do backend · BE · depende de T-01
- Spring Boot 4 + Java 25 (Maven Wrapper), dependências: Web, Validation, Data JPA, Security, Flyway, PostgreSQL, Actuator, Spring Modulith, springdoc-openapi, Testcontainers.
- Pacotes dos módulos vazios (`docs/arquitetura.md`), `@RestControllerAdvice` com Problem Details, perfil `dev`.
- Teste `ModularityTests` com `ApplicationModules.of(...).verify()`.
- **Aceite:** `./mvnw verify` passa; `/actuator/health` = UP; Swagger UI abre em dev.

### T-03 · Esqueleto do frontend · FE · depende de T-01
- Vite + React 19 + TS, Tailwind + shadcn/ui, React Router, TanStack Query, React Hook Form + Zod, Vitest, ESLint/Prettier, MSW.
- Rotas vazias de `docs/arquitetura.md`, layout do admin e do totem, *code splitting* por área.
- Script `gen:api` (openapi-typescript apontando para `http://localhost:8080/v3/api-docs`).
- **Aceite:** `npm run dev`, `npm run test`, `npm run build` funcionam; o bundle do totem não inclui código do admin.

### T-04 · CI · QA · depende de T-02, T-03
- GitHub Actions rodando testes e build de backend e frontend.
- **Aceite:** workflow verde num PR de teste.

---

## F1 — Backend núcleo

### T-10 · Migrações V1 e V2 · BE · depende de T-02
- DDL e seed exatamente como em `docs/modelo-dados.md`.
- **Aceite:** Flyway aplica do zero num Testcontainers; seed cria 1 versão publicada com 17 perguntas.

### T-11 · Módulo `usuario` + segurança · BE · depende de T-10
- Entidade, login/logout/me, JWT em cookie HttpOnly, papéis, BCrypt, criação do primeiro admin via env.
- **Aceite:** testes de login válido/inválido, rota protegida retorna 401 sem cookie e 403 para papel errado.

### T-12 · Módulo `quarto` · BE · depende de T-11
- CRUD, novo token, QR code PNG/SVG (biblioteca ZXing).
- **Aceite:** endpoints da seção 3 de `docs/api.md` com testes; número duplicado → 409.

### T-13 · Módulo `questionario` (leitura + totem) · BE · depende de T-10
- Entidades, `GET /api/totem/{token}/questionario` (usa `QuartoService` para validar o token).
- **Aceite:** token inválido/inativo → 404; retorna seções e perguntas ordenadas.

### T-14 · Módulo `recompensa` · BE · depende de T-10
- Config (GET/PUT), `RecompensaService.emitir(avaliacao)`, geração de código, listagem, consulta e resgate.
- **Aceite:** testes para as 3 modalidades, validações de config, resgate duplicado/vencido → 409.

### T-15 · Módulo `avaliacao` (envio) · BE · depende de T-12, T-13, T-14
- `POST /api/totem/{token}/avaliacoes` com todas as regras da seção 4 de `docs/modelo-dados.md`, cálculo de `nota_nps` e `alerta`, contato só com consentimento, transação única.
- **Aceite:** testes cobrindo cada tipo de pergunta, versão desatualizada → 409, nenhum dado pessoal em log.

### T-16 · Editor do questionário (backend) · BE · depende de T-13
- Rascunho (criar/editar/descartar), publicar com troca de status em transação, validação de `codigo`.
- **Aceite:** publicar mantém avaliações antigas ligadas à versão antiga; só 1 rascunho e 1 publicada.

### T-17 · Consulta de avaliações · BE · depende de T-15
- Lista paginada com filtros, detalhe, exclusão de contato.
- **Aceite:** endpoints da seção 5 de `docs/api.md` com testes.

---

## F2 — Totem (em paralelo com F1)

### T-20 · Mocks da API do totem · FE · depende de T-03
- Handlers MSW com os exemplos de `docs/api.md` (questionário do seed completo).

### T-21 · Fluxo do totem · FE · depende de T-20
- Boas-vindas → seções → identificação → obrigado/recompensa, barra de progresso, voltar, `origem` pela rota (`/t` ou `/q`).
- Componentes por tipo: `Escala5` (com "Não utilizei"), `EscolhaUnica`, `EscolhaComOutro`, `Nps`, `TextoLivre`, bloco de identificação com consentimento.
- **Aceite:** testes de componente para cada tipo; funciona em 1280×800 e 390×844.

### T-22 · Comportamento de quiosque · FE · depende de T-21
- Inatividade de 2 min limpa tudo; volta à tela inicial 30 s após o envio; tratamento de offline (mensagem e nova tentativa); 409 de versão → recarrega o questionário.
- **Aceite:** testes com timers falsos do Vitest.

### T-23 · Integração real do totem · FE · depende de T-15, T-22
- Trocar mocks pela API real (`gen:api`), manter MSW só nos testes.
- **Aceite:** envio ponta a ponta grava no banco local.

---

## F3 — Admin

### T-30 · Login e layout · FE · depende de T-11, T-03
- Tela de login, guarda de rotas, menu lateral, logout, tratamento global de 401.

### T-31 · Quartos · FE · depende de T-12, T-30
- Lista, criar/editar, ativar/desativar, novo token com confirmação, baixar/imprimir QR.

### T-32 · Editor do questionário · FE · depende de T-16, T-30
- Ver versão publicada, criar rascunho, editar seções/perguntas/opções, reordenar (arrastar), pré-visualização no formato do totem, publicar com confirmação, histórico de versões.

### T-33 · Recompensa · FE · depende de T-14, T-30
- Configuração com aviso legal ao escolher Sorteio; tela de resgate por código; lista de recompensas.

### T-34 · Avaliações · FE · depende de T-17, T-30
- Tabela com filtros e paginação, detalhe, apagar contato (com confirmação).

### T-35 · Usuários · FE + BE · depende de T-11, T-30
- CRUD de usuários (somente `ADMIN`), troca de senha.

---

## F4 — Painel

### T-40 · Consultas do painel · BE · depende de T-15
- Todos os endpoints da seção 6 de `docs/api.md`, baseados nas consultas de `docs/modelo-dados.md`.
- **Aceite:** testes com dados conhecidos (seed de teste) conferindo NPS, médias e agrupamentos por fuso.

### T-41 · Tela do painel · FE · depende de T-40, T-30
- Filtros de período/quarto; cartões de resumo; gráficos: tendência (linha), itens (barras horizontais), mapa quarto × item (grade de calor), dias/turnos, perfil (barras), concorrentes (lista), satisfação por perfil, sugestões e alertas, volume por quarto.

### T-42 · Exportação · BE + FE · depende de T-40
- XLSX e PDF conforme `docs/api.md`; botão "Exportar" no painel e na lista de avaliações.

---

## F5 — Produção

### T-50 · Revisão de segurança · QA · depende de F3, F4
- Revisão com `/security-review` e checklist: autenticação, CSRF, CORS, cabeçalhos, dados pessoais em logs, dependências vulneráveis.

### T-51 · Testes ponta a ponta · QA · depende de F3, F4
- Playwright: responder pelo totem → ver no painel → resgatar cupom → editar e publicar questionário.

### T-52 · Deploy · ORQ · depende de T-50, T-51
- Dockerfiles, `docker-compose.prod.yml`, Caddyfile, backup, workflow de deploy, `docs/manual-tablet.md`.
- **Aceite:** sistema no ar com HTTPS, backup restaurado com sucesso uma vez.

### T-53 · Piloto · ORQ
- 1 a 2 quartos por 2 semanas, coleta de feedback do motel, ajustes, depois todos os quartos.

---

## Backlog (futuro)
- Controle por estadia (token por estadia / integração com o sistema de gestão do motel).
- Envio do cupom por e-mail.
- Cardápio e pedidos na conta do quarto.
- Integração de iluminação e ar-condicionado.
