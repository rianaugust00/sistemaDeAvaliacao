# Arquitetura

## 1. Visão geral

**Monólito modular**: uma aplicação Spring Boot com módulos isolados (verificados pelo Spring Modulith) e uma aplicação React com duas áreas. Em produção, o Caddy serve o frontend estático e encaminha `/api` para o backend.

```mermaid
flowchart LR
    T[Tablet do quarto<br/>app de quiosque] -->|HTTPS| C
    Q[Celular do hóspede<br/>QR code] -->|HTTPS| C
    A[Computador<br/>admin] -->|HTTPS| C
    C[Caddy<br/>HTTPS + arquivos estáticos] -->|/api| B[Backend<br/>Spring Boot]
    C -->|/| F[Frontend<br/>build do React]
    B --> D[(PostgreSQL)]
```

## 2. Backend

### Pacotes

```
backend/src/main/java/br/com/sistemaavaliacao/
├─ SistemaAvaliacaoApplication.java
├─ compartilhado/        # config, tratamento de erros, segurança, utilitários
├─ usuario/              # usuários admin, login
├─ quarto/               # quartos, token de acesso, QR code
├─ questionario/         # questionário, versões, seções, perguntas, opções
├─ avaliacao/            # recebe e consulta respostas; dados de contato
├─ recompensa/           # configuração e emissão de cupom/participação
└─ painel/               # consultas agregadas do dashboard e exportação
```

Cada módulo segue o mesmo formato:

```
avaliacao/
├─ AvaliacaoService.java        # API pública do módulo (usada por outros módulos)
├─ AvaliacaoRegistrada.java     # evento público (quando houver)
├─ web/                         # controllers e DTOs (records)
└─ interno/                     # entidades JPA, repositórios, lógica privada
```

### Dependências permitidas entre módulos

```mermaid
flowchart TD
    avaliacao --> questionario
    avaliacao --> quarto
    avaliacao --> recompensa
    questionario --> quarto
    painel --> avaliacao
    painel --> questionario
    painel --> quarto
    todos[todos os módulos] --> compartilhado
```

Sem ciclos. `painel` só lê dados; para desempenho, ele pode usar consultas SQL nativas sobre as tabelas de `avaliacao` (exceção documentada, apenas leitura).

### Segurança
- `/api/totem/**`: público. O quarto é identificado pelo `token_acesso` (UUID) na URL.
- `/api/admin/**`: exige login. Spring Security com **JWT em cookie `HttpOnly` + `Secure` + `SameSite=Strict`** (o JavaScript não lê o token → protege contra XSS roubar a sessão).
- Papéis: `ADMIN` (tudo, inclusive usuários) e `GERENTE` (tudo menos gestão de usuários).
- Senhas com BCrypt. O primeiro admin é criado no startup a partir de `ADMIN_EMAIL`/`ADMIN_SENHA` se não houver nenhum usuário.
- CORS liberado apenas para a origem do frontend em desenvolvimento.

## 3. Frontend

Uma única aplicação Vite. As áreas são separadas por rota e por *code splitting* (o tablet não baixa o código do admin).

```
frontend/src/
├─ api/            # schema.d.ts (gerado), cliente HTTP, hooks do TanStack Query
├─ componentes/    # componentes compartilhados (shadcn/ui)
├─ totem/          # telas do hóspede
├─ admin/          # telas do admin
├─ lib/            # utilitários
└─ main.tsx        # rotas
```

### Rotas

| Rota | Área | Descrição |
|---|---|---|
| `/t/:token` | Totem | Entrada pelo tablet (`origem=TABLET`) |
| `/q/:token` | Totem | Entrada pelo QR code (`origem=QRCODE`) |
| `/admin/login` | Admin | Login |
| `/admin` | Admin | Painel (dashboard) |
| `/admin/avaliacoes` | Admin | Lista e detalhe das avaliações, sugestões e alertas |
| `/admin/questionario` | Admin | Editor do questionário e versões |
| `/admin/quartos` | Admin | Quartos e QR codes |
| `/admin/recompensa` | Admin | Configuração e resgate de recompensas |
| `/admin/usuarios` | Admin | Usuários (somente `ADMIN`) |

### Telas do Totem (fluxo)

```mermaid
flowchart LR
    B[Boas-vindas<br/>"Avalie sua estadia"] --> S1[Bloco 1<br/>Serviços]
    S1 --> S2[Bloco 2<br/>Perfil]
    S2 --> S3[Bloco 3<br/>Recomendação + sugestão]
    S3 --> S4[Bloco 4<br/>Identificação opcional]
    S4 --> F[Obrigado<br/>+ recompensa]
    F -->|30 s| B
```

- Uma seção por tela, com barra de progresso e botão voltar.
- **Inatividade**: sem toque por 2 minutos, descarta as respostas e volta às boas-vindas (privacidade do próximo hóspede).
- Tela final mostra o código do cupom/participação, quando a recompensa estiver ativa.
- No modo tablet, a tela de boas-vindas fica sempre visível (o app de quiosque mantém a tela ligada).

### Telas do Admin
- **Painel**: filtros de período (e quarto) no topo; cartões de NPS, total de avaliações e média geral; gráficos de cada indicador de `docs/decisoes.html` (seção 6).
- **Avaliações**: tabela paginada com filtros (período, quarto, só alertas, com sugestão); detalhe mostra todas as respostas.
- **Questionário**: edita um **rascunho** (seções, perguntas, opções, ordem por arrastar); botão **Publicar** cria a nova versão ativa.
- **Quartos**: CRUD, botão para gerar novo token e baixar/imprimir o QR code.
- **Recompensa**: escolha da modalidade; ao selecionar **Sorteio** exibe o aviso legal; tela para resgatar um código.

## 4. Fluxos principais

### Responder avaliação

```mermaid
sequenceDiagram
    participant H as Hóspede (Totem)
    participant API as Backend
    participant DB as PostgreSQL
    H->>API: GET /api/totem/{token}/questionario
    API->>DB: busca quarto ativo + versão publicada
    API-->>H: quarto + seções + perguntas
    H->>API: POST /api/totem/{token}/avaliacoes
    API->>API: valida respostas contra a versão
    API->>DB: grava avaliacao + respostas (+ contato se consentiu)
    API->>API: RecompensaService.emitir(avaliacao)
    API-->>H: 201 + recompensa (se houver)
```

Tudo dentro de **uma transação**: se algo falhar, nada é gravado.

### Publicar nova versão do questionário
1. Admin cria rascunho → backend copia a versão publicada (seções, perguntas, opções) para uma nova versão `RASCUNHO`.
2. Admin edita o rascunho livremente.
3. Publicar → a versão anterior vira `ARQUIVADA` e o rascunho vira `PUBLICADA` (transação única). Avaliações antigas continuam ligadas à versão em que foram respondidas.
4. Perguntas equivalentes entre versões compartilham o mesmo `codigo` — é por ele que o painel compara períodos.

## 5. Preparado para o futuro

| Futuro | Como entra |
|---|---|
| Controle por estadia | Novo módulo `estadia`; `avaliacao` passa a referenciar `estadia_id` (coluna nova, opcional) |
| Cardápio e pedidos | Novos módulos `cardapio` e `pedido`; o Totem ganha uma aba |
| Iluminação / ar | Novo módulo `automacao` falando com Home Assistant ou MQTT |
| Envio de cupom por e-mail | Listener do evento `AvaliacaoRegistrada` no módulo `recompensa` |
