# Agentes e orquestração

Guia para rodar o desenvolvimento com vários agentes em paralelo no **T3 Code** (ou em qualquer cliente que rode Claude Code/Codex com uma *thread* por agente).

## 1. Como funciona

```mermaid
flowchart TD
    V[Você<br/>aprova e faz merge] --> O
    O[Thread ORQUESTRADOR<br/>main] -->|prompt T-xx| BE[Thread BACKEND<br/>worktree feat/T-xx]
    O -->|prompt T-yy| FE[Thread FRONTEND<br/>worktree feat/T-yy]
    BE -->|resumo + branch| O
    FE -->|resumo + branch| O
    O -->|pede revisão| QA[Thread QA<br/>worktree da branch]
    QA -->|aprovado / ajustes| O
```

- **Uma thread por agente e por tarefa**, cada uma em seu próprio **worktree** (pasta isolada do mesmo repositório, numa branch própria). Assim dois agentes nunca editam os mesmos arquivos ao mesmo tempo.
- Todos leem `AGENTS.md` automaticamente (Codex lê `AGENTS.md`; Claude Code lê `CLAUDE.md`, que importa `AGENTS.md`).
- O **orquestrador** trabalha na `main`: escolhe as próximas tarefas do `docs/roadmap.md`, gera os prompts, confere os resumos e mantém a documentação atualizada. Ele **não** escreve código de funcionalidade.
- **Você** decide o merge. Nada vai para a `main` sem sua aprovação.

## 2. Pré-requisitos

1. Repositório git inicializado com um primeiro commit (tarefa T-01). Worktrees só funcionam com git.
2. Projeto aberto no T3 Code apontando para a pasta `SistemaAvaliacao`.
3. Criar threads em **modo worktree** para BE/FE/QA e em modo local (na `main`) para o orquestrador.

## 3. Papéis

| Agente | Pode alterar | Não pode |
|---|---|---|
| **ORQ** (orquestrador) | `docs/**`, `AGENTS.md`, `README.md`, arquivos de raiz (compose, CI) | Código de funcionalidade em `backend/` e `frontend/` |
| **BE** (backend) | `backend/**` | `frontend/**`, contrato em `docs/api.md` |
| **FE** (frontend) | `frontend/**` | `backend/**`, contrato em `docs/api.md` |
| **QA** (testes e revisão) | Testes (`**/test/**`, `e2e/**`), relatório de revisão | Lógica de produção (só aponta problemas) |

## 4. Ondas de execução

Tarefas da mesma onda rodam ao mesmo tempo, cada uma numa thread.

| Onda | Tarefas em paralelo | Observação |
|---|---|---|
| 1 | T-01 | ORQ, sozinho |
| 2 | T-02 (BE) · T-03 (FE) | |
| 3 | T-04 (QA) · T-10 (BE) · T-20 (FE) | |
| 4 | T-11 (BE) · T-13 (BE) · T-14 (BE) · T-21 (FE) | 3 threads BE em módulos diferentes |
| 5 | T-12 (BE) · T-16 (BE) · T-22 (FE) | |
| 6 | T-15 (BE) · T-30 (FE) | |
| 7 | T-17 (BE) · T-40 (BE) · T-23 (FE) · T-31 (FE) · T-33 (FE) | |
| 8 | T-32 (FE) · T-34 (FE) · T-35 (FE+BE) · T-41 (FE) · T-42 (BE+FE) | |
| 9 | T-50 (QA) · T-51 (QA) | |
| 10 | T-52 · T-53 (ORQ) | |

Comece com **2 a 3 threads simultâneas**. É mais fácil acompanhar e aprender; aumente quando se sentir confortável.

## 5. Ciclo de uma tarefa

1. **ORQ** gera o prompt da tarefa (modelo abaixo).
2. Você abre uma thread em worktree e cola o prompt.
3. O agente implementa, roda os testes e entrega o **Resumo da tarefa** (formato em `AGENTS.md`).
4. **QA** revisa a branch (prompt de revisão abaixo).
5. Você lê o resumo, testa se quiser e faz o merge na `main`.
6. **ORQ** marca a tarefa como concluída no roadmap e libera as próximas.
7. Threads que dependem do merge fazem `git rebase main` antes de continuar.

## 6. Prompts

### 6.1 Orquestrador (thread fixa na `main`)

```text
Você é o ORQUESTRADOR do projeto. Leia AGENTS.md e todos os arquivos de docs/.
Seu trabalho:
1. Manter um quadro de status das tarefas de docs/roadmap.md (Pendente / Em andamento / Em revisão / Concluída) na seção "Status" do próprio roadmap.
2. Quando eu pedir "próxima onda", listar as tarefas liberadas (dependências concluídas) e gerar, para cada uma, um prompt pronto usando o modelo de docs/agentes.md, seção 6.2.
3. Quando eu colar um resumo de tarefa, conferir contra os critérios de aceite e dizer se está pronta para revisão.
4. Se um agente pedir mudança de contrato, propor a alteração em docs/api.md, esperar minha aprovação e só então atualizar.
Você não escreve código em backend/ nem frontend/.
```

### 6.2 Modelo de prompt de tarefa (BE ou FE)

```text
Você é o agente de {BACKEND|FRONTEND} deste projeto.
Leia AGENTS.md e, em docs/, os arquivos relevantes para a tarefa.

Tarefa: {T-xx — título}
Branch: feat/{T-xx}-{descricao-curta}
Descrição e critérios de aceite: docs/roadmap.md, seção {T-xx}.
Referências: {ex.: docs/api.md seção 1; docs/modelo-dados.md seção 4}

Regras:
- Altere somente {backend/** | frontend/**}.
- Não mude o contrato da API; se for necessário, pare e explique no resumo.
- Escreva testes e rode {./mvnw verify | npm run test && npm run build} antes de terminar.
- Código didático: comente os conceitos novos (estou aprendendo).
- Faça commits pequenos (Conventional Commits em português).
- Termine com o "Resumo da tarefa" no formato de AGENTS.md.
```

### 6.3 Revisão (QA)

```text
Você é o agente de QA. Leia AGENTS.md.
Revise a branch feat/{T-xx}-… comparando com a main.
Verifique:
1. Critérios de aceite de {T-xx} em docs/roadmap.md.
2. Aderência ao contrato docs/api.md e ao modelo docs/modelo-dados.md.
3. Fronteiras de módulos (Spring Modulith) e regras de AGENTS.md (DTOs, migrações, LGPD, logs).
4. Testes: cobrem os casos de erro? Rodam e passam?
5. Comentários didáticos presentes e corretos.
Não altere código de produção. Entregue: veredito (Aprovado / Ajustes necessários) e lista de problemas com arquivo:linha.
Se disponível, use /code-review na branch.
```

## 7. Habilidades (skills) úteis por papel

| Papel | Skills sugeridas |
|---|---|
| ORQ | `git-worktree-manager`, `grill-with-docs` (testar o plano contra a documentação), `human-gate` (aprovações) |
| BE | `database-designer` (migrações e índices), `api-design-reviewer` (endpoints), `zero-hallucination-coder` (auth, banco) |
| FE | `senior-frontend`, `dataviz` (gráficos do painel) |
| QA | `/code-review`, `/security-review`, `senior-security` |

## 8. Regras de convivência entre agentes

- **Migrações Flyway**: só uma thread BE cria migração por vez (a numeração `V{n}` não pode colidir). O ORQ indica o número a usar no prompt.
- **Arquivos compartilhados** (`pom.xml`, `package.json`): se duas threads adicionarem dependências, o conflito é resolvido no rebase — mantenha as alterações mínimas.
- **Tipos da API**: após o merge de uma tarefa BE que muda endpoints, a próxima tarefa FE começa rodando `npm run gen:api`.
- Em caso de dúvida de produto, o agente **pergunta** no resumo em vez de decidir sozinho.
