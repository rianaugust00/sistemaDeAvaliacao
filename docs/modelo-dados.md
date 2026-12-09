# Modelo de dados

Banco: **PostgreSQL 17**. Migrações: **Flyway** (`backend/src/main/resources/db/migration`).

## 1. Diagrama

```mermaid
erDiagram
    QUESTIONARIO ||--o{ QUESTIONARIO_VERSAO : tem
    QUESTIONARIO_VERSAO ||--o{ SECAO : tem
    SECAO ||--o{ PERGUNTA : tem
    PERGUNTA ||--o{ OPCAO : tem
    QUARTO ||--o{ AVALIACAO : recebe
    QUESTIONARIO_VERSAO ||--o{ AVALIACAO : "respondida em"
    AVALIACAO ||--o{ RESPOSTA : contem
    PERGUNTA ||--o{ RESPOSTA : responde
    OPCAO |o--o{ RESPOSTA : escolhida
    AVALIACAO ||--o| AVALIACAO_CONTATO : "dados pessoais"
    AVALIACAO ||--o| RECOMPENSA_EMITIDA : gera
    USUARIO_ADMIN ||--o{ QUESTIONARIO_VERSAO : cria
```

## 2. Decisões de modelagem

| Decisão | Motivo |
|---|---|
| Questionário **versionado** (`questionario_versao`) | O admin edita as perguntas sem corromper o histórico: cada avaliação aponta para a versão respondida. |
| `pergunta.codigo` estável entre versões | O painel compara períodos mesmo que o texto da pergunta mude (ex.: `LIMPEZA`). |
| `ESCALA_5` e `NPS` gravados em `resposta.valor_numerico` | Médias e NPS saem de um `AVG`/`COUNT` simples, sem join com opções. |
| `ESCOLHA_*` gravadas em `resposta.opcao_id` | Contagens do perfil por opção; o texto "outro" vai em `resposta.texto`. |
| `avaliacao.nota_nps` e `avaliacao.alerta` (desnormalizados) | O painel e a lista de alertas não precisam varrer `resposta`. Preenchidos no momento do envio. |
| Dados pessoais em `avaliacao_contato` | Isolamento LGPD: dá para apagar/restringir acesso sem tocar nas respostas. Tipos `NOME`, `EMAIL` e `CONSENTIMENTO` **não** geram linhas em `resposta`. |
| IDs `BIGSERIAL` / `BIGINT` | Mapeiam direto para `Long` no JPA; padrão único no projeto. |
| Enums como `VARCHAR` + `CHECK` | Simples de migrar e legível no banco; no Java viram `enum` com `@Enumerated(STRING)`. |

## 3. DDL — migração `V1__estrutura_inicial.sql`

```sql
CREATE TABLE usuario_admin (
  id           BIGSERIAL PRIMARY KEY,
  nome         VARCHAR(120) NOT NULL,
  email        VARCHAR(160) NOT NULL UNIQUE,
  senha_hash   VARCHAR(100) NOT NULL,
  papel        VARCHAR(20)  NOT NULL CHECK (papel IN ('ADMIN','GERENTE')),
  ativo        BOOLEAN      NOT NULL DEFAULT TRUE,
  criado_em    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE quarto (
  id            BIGSERIAL PRIMARY KEY,
  numero        VARCHAR(10)  NOT NULL UNIQUE,
  descricao     VARCHAR(120),
  token_acesso  UUID         NOT NULL UNIQUE,
  ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
  criado_em     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE questionario (
  id         BIGSERIAL PRIMARY KEY,
  nome       VARCHAR(120) NOT NULL,
  criado_em  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE questionario_versao (
  id               BIGSERIAL PRIMARY KEY,
  questionario_id  BIGINT      NOT NULL REFERENCES questionario(id),
  numero           INTEGER     NOT NULL,
  status           VARCHAR(20) NOT NULL CHECK (status IN ('RASCUNHO','PUBLICADA','ARQUIVADA')),
  publicada_em     TIMESTAMPTZ,
  criado_por_id    BIGINT      REFERENCES usuario_admin(id),
  criado_em        TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (questionario_id, numero)
);
-- No máximo uma versão publicada e um rascunho por questionário
CREATE UNIQUE INDEX ux_versao_publicada ON questionario_versao(questionario_id) WHERE status = 'PUBLICADA';
CREATE UNIQUE INDEX ux_versao_rascunho  ON questionario_versao(questionario_id) WHERE status = 'RASCUNHO';

CREATE TABLE secao (
  id         BIGSERIAL PRIMARY KEY,
  versao_id  BIGINT       NOT NULL REFERENCES questionario_versao(id) ON DELETE CASCADE,
  titulo     VARCHAR(160) NOT NULL,
  descricao  VARCHAR(300),
  ordem      INTEGER      NOT NULL,
  UNIQUE (versao_id, ordem)
);

CREATE TABLE pergunta (
  id                    BIGSERIAL PRIMARY KEY,
  secao_id              BIGINT       NOT NULL REFERENCES secao(id) ON DELETE CASCADE,
  codigo                VARCHAR(40)  NOT NULL,
  texto                 VARCHAR(300) NOT NULL,
  tipo                  VARCHAR(30)  NOT NULL CHECK (tipo IN
                          ('ESCALA_5','ESCOLHA_UNICA','ESCOLHA_COM_OUTRO','NPS',
                           'TEXTO_LIVRE','NOME','EMAIL','CONSENTIMENTO')),
  obrigatoria           BOOLEAN      NOT NULL DEFAULT FALSE,
  permite_nao_utilizei  BOOLEAN      NOT NULL DEFAULT FALSE,
  ordem                 INTEGER      NOT NULL,
  UNIQUE (secao_id, ordem)
);
CREATE INDEX ix_pergunta_codigo ON pergunta(codigo);

CREATE TABLE opcao (
  id           BIGSERIAL PRIMARY KEY,
  pergunta_id  BIGINT       NOT NULL REFERENCES pergunta(id) ON DELETE CASCADE,
  rotulo       VARCHAR(120) NOT NULL,
  abre_texto   BOOLEAN      NOT NULL DEFAULT FALSE,  -- opção "Outros — quais?"
  ordem        INTEGER      NOT NULL,
  UNIQUE (pergunta_id, ordem)
);

CREATE TABLE avaliacao (
  id             BIGSERIAL PRIMARY KEY,
  quarto_id      BIGINT      NOT NULL REFERENCES quarto(id),
  versao_id      BIGINT      NOT NULL REFERENCES questionario_versao(id),
  origem         VARCHAR(10) NOT NULL CHECK (origem IN ('TABLET','QRCODE')),
  nota_nps       SMALLINT    CHECK (nota_nps BETWEEN 0 AND 10),
  alerta         BOOLEAN     NOT NULL DEFAULT FALSE,  -- algum item Ruim/Péssimo ou NPS <= 6
  respondida_em  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_avaliacao_respondida_em ON avaliacao(respondida_em);
CREATE INDEX ix_avaliacao_quarto_data   ON avaliacao(quarto_id, respondida_em);
CREATE INDEX ix_avaliacao_versao        ON avaliacao(versao_id);
CREATE INDEX ix_avaliacao_alerta        ON avaliacao(respondida_em) WHERE alerta;

CREATE TABLE avaliacao_contato (
  avaliacao_id   BIGINT       PRIMARY KEY REFERENCES avaliacao(id) ON DELETE CASCADE,
  nome           VARCHAR(120),
  email          VARCHAR(160),
  consentido_em  TIMESTAMPTZ  NOT NULL
);

CREATE TABLE resposta (
  id              BIGSERIAL PRIMARY KEY,
  avaliacao_id    BIGINT        NOT NULL REFERENCES avaliacao(id) ON DELETE CASCADE,
  pergunta_id     BIGINT        NOT NULL REFERENCES pergunta(id),
  opcao_id        BIGINT        REFERENCES opcao(id),
  valor_numerico  SMALLINT,     -- ESCALA_5: 1..5 | NPS: 0..10
  texto           VARCHAR(2000),-- TEXTO_LIVRE ou complemento de opção "outro"
  nao_utilizado   BOOLEAN       NOT NULL DEFAULT FALSE,
  UNIQUE (avaliacao_id, pergunta_id),
  CHECK (NOT nao_utilizado OR valor_numerico IS NULL)
);
CREATE INDEX ix_resposta_pergunta ON resposta(pergunta_id) INCLUDE (valor_numerico, opcao_id, nao_utilizado);
CREATE INDEX ix_resposta_opcao    ON resposta(opcao_id) WHERE opcao_id IS NOT NULL;

CREATE TABLE config_recompensa (
  id                 BIGSERIAL PRIMARY KEY,
  modalidade         VARCHAR(20)   NOT NULL CHECK (modalidade IN ('NENHUMA','CUPOM','SORTEIO')),
  descricao          VARCHAR(300),   -- ex.: "10% de desconto na próxima visita"
  validade_dias      INTEGER CHECK (validade_dias > 0),
  regulamento        VARCHAR(2000),
  atualizado_por_id  BIGINT        REFERENCES usuario_admin(id),
  atualizado_em      TIMESTAMPTZ   NOT NULL DEFAULT now()
);
-- Linha única de configuração (id = 1), criada no seed.

CREATE TABLE recompensa_emitida (
  id                BIGSERIAL PRIMARY KEY,
  avaliacao_id      BIGINT      NOT NULL UNIQUE REFERENCES avaliacao(id),
  modalidade        VARCHAR(20) NOT NULL CHECK (modalidade IN ('CUPOM','SORTEIO')),
  codigo            VARCHAR(9)  NOT NULL UNIQUE,  -- gravado sem hífens; exibido como "K7P-2QX-9MD"
  emitida_em        TIMESTAMPTZ NOT NULL DEFAULT now(),
  valida_ate        TIMESTAMPTZ,
  resgatada_em      TIMESTAMPTZ,
  resgatada_por_id  BIGINT      REFERENCES usuario_admin(id)
);
CREATE INDEX ix_recompensa_emitida_em ON recompensa_emitida(emitida_em);
```

## 4. Regras validadas na aplicação

O banco não consegue checar regras que dependem do tipo da pergunta; o `AvaliacaoService` valida:

| Tipo | Campo preenchido em `resposta` | Regra |
|---|---|---|
| `ESCALA_5` | `valor_numerico` 1–5, ou `nao_utilizado = true` | `nao_utilizado` só se `pergunta.permite_nao_utilizei` |
| `NPS` | `valor_numerico` 0–10 | Também copiado para `avaliacao.nota_nps` |
| `ESCOLHA_UNICA` | `opcao_id` | A opção deve pertencer à pergunta |
| `ESCOLHA_COM_OUTRO` | `opcao_id` (+ `texto` se `opcao.abre_texto`) | Texto obrigatório quando a opção abre texto |
| `TEXTO_LIVRE` | `texto` | Máx. 2000 caracteres |
| `NOME`, `EMAIL`, `CONSENTIMENTO` | — (vão para `avaliacao_contato`) | Só grava contato se consentimento = true; e-mail válido |

Gerais: a pergunta deve pertencer à versão **publicada**; obrigatórias precisam de resposta; uma resposta por pergunta.

**Escala:** Excelente = 5 · Bom = 4 · Indiferente = 3 · Ruim = 2 · Péssimo = 1.
**Alerta:** `true` se algum `ESCALA_5` ≤ 2 ou `nota_nps` ≤ 6.

## 5. Seed — migração `V2__questionario_inicial.sql`

Cria o questionário "Pesquisa de satisfação", versão 1 `PUBLICADA`, a `config_recompensa` com `NENHUMA` e nenhum quarto (cadastrados pelo admin).

| Seção | Ordem | `codigo` | Texto | Tipo | Opções / observação |
|---|---|---|---|---|---|
| Avalie nossos serviços | 1 | `ATENDIMENTO` | Atendimento | `ESCALA_5` | |
| | 2 | `LIMPEZA` | Limpeza | `ESCALA_5` | |
| | 3 | `INSTALACOES` | Instalações | `ESCALA_5` | |
| | 4 | `AR` | Ar-condicionado | `ESCALA_5` | |
| | 5 | `TV` | TV | `ESCALA_5` | permite "Não utilizei" |
| | 6 | `HIDRO` | Hidro | `ESCALA_5` | permite "Não utilizei" |
| | 7 | `REFEICOES` | Refeições | `ESCALA_5` | permite "Não utilizei" |
| Gostaríamos de conhecer um pouco mais sobre você | 1 | `FREQUENCIA` | Com que frequência você vai a motéis? | `ESCOLHA_UNICA` | Primeira vez · Algumas vezes por ano · 1–3x por mês · 1x por semana ou mais |
| | 2 | `FIDELIDADE` | Frequenta sempre o Recanto Motel? | `ESCOLHA_COM_OUTRO` | Sim · Não · Outros motéis — quais? (abre texto) |
| | 3 | `FAIXA_ETARIA_1` | Faixa etária — parceiro(a) 1 | `ESCOLHA_UNICA` | 18–24 · 25–30 · 31–40 · 41–60 · 61+ |
| | 4 | `FAIXA_ETARIA_2` | Faixa etária — parceiro(a) 2 | `ESCOLHA_UNICA` | 18–24 · 25–30 · 31–40 · 41–60 · 61+ |
| | 5 | `RELACIONAMENTO` | Tipo de relacionamento | `ESCOLHA_UNICA` | Namorados · Noivos · Casados · Amantes · Solteiros |
| Sua opinião | 1 | `NPS` | De 0 a 10, quanto você recomendaria o motel a um amigo? | `NPS` | |
| | 2 | `SUGESTAO` | Sugestões | `TEXTO_LIVRE` | |
| Identificação (opcional) | 1 | `NOME` | Nome | `NOME` | |
| | 2 | `EMAIL` | E-mail | `EMAIL` | |
| | 3 | `CONSENTIMENTO` | Autorizo o uso do meu nome e e-mail para contato do motel. | `CONSENTIMENTO` | |

O Bloco 1 inteiro não é obrigatório pergunta a pergunta (o hóspede pode pular itens); o NPS é obrigatório.

## 6. Consultas do painel (referência)

Todas recebem `:de` e `:ate` (intervalo de `respondida_em`) e agrupam datas no fuso `America/Sao_Paulo`.

```sql
-- NPS do período
SELECT COUNT(*) FILTER (WHERE nota_nps >= 9) * 100.0 / NULLIF(COUNT(nota_nps),0)
     - COUNT(*) FILTER (WHERE nota_nps <= 6) * 100.0 / NULLIF(COUNT(nota_nps),0) AS nps
FROM avaliacao WHERE respondida_em >= :de AND respondida_em < :ate;

-- Média e % Excelente+Bom por item (agrupado pelo código estável)
SELECT p.codigo, MIN(p.texto) AS texto,
       AVG(r.valor_numerico)                                   AS media,
       COUNT(*) FILTER (WHERE r.valor_numerico >= 4) * 100.0
         / NULLIF(COUNT(r.valor_numerico),0)                   AS pct_top2,
       COUNT(*) FILTER (WHERE r.nao_utilizado)                 AS nao_utilizou
FROM resposta r
JOIN pergunta p  ON p.id = r.pergunta_id AND p.tipo = 'ESCALA_5'
JOIN avaliacao a ON a.id = r.avaliacao_id
WHERE a.respondida_em >= :de AND a.respondida_em < :ate
GROUP BY p.codigo ORDER BY media;

-- Mapa quarto × item
SELECT q.numero, p.codigo, AVG(r.valor_numerico) AS media, COUNT(r.valor_numerico) AS n
FROM resposta r
JOIN pergunta p  ON p.id = r.pergunta_id AND p.tipo = 'ESCALA_5'
JOIN avaliacao a ON a.id = r.avaliacao_id
JOIN quarto q    ON q.id = a.quarto_id
WHERE a.respondida_em >= :de AND a.respondida_em < :ate
GROUP BY q.numero, p.codigo;

-- Tendência (:granularidade = 'day' | 'week' | 'month')
SELECT date_trunc(:granularidade, a.respondida_em AT TIME ZONE 'America/Sao_Paulo') AS periodo,
       COUNT(*) AS total, AVG(a.nota_nps) AS media_nps
FROM avaliacao a
WHERE a.respondida_em >= :de AND a.respondida_em < :ate
GROUP BY 1 ORDER BY 1;

-- Perfil: distribuição de uma pergunta de escolha (por rótulo, entre versões)
SELECT o.rotulo, COUNT(*) AS total
FROM resposta r
JOIN pergunta p  ON p.id = r.pergunta_id AND p.codigo = :codigo
JOIN opcao o     ON o.id = r.opcao_id
JOIN avaliacao a ON a.id = r.avaliacao_id
WHERE a.respondida_em >= :de AND a.respondida_em < :ate
GROUP BY o.rotulo ORDER BY total DESC;
```

Com o volume esperado (dezenas a poucas centenas de avaliações por dia), essas consultas rodam direto nas tabelas com os índices acima. Se um dia ficarem lentas, a evolução natural é uma *materialized view* diária.
