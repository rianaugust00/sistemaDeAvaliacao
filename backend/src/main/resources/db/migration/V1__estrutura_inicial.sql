-- =============================================================================
-- V1 — Estrutura inicial do banco (docs/modelo-dados.md, seção 3)
--
-- Conceito — migração Flyway: cada arquivo V{n}__descricao.sql roda UMA vez, em ordem.
-- O Flyway registra o que já rodou na tabela flyway_schema_history.
-- REGRA: depois de commitado, este arquivo NUNCA mais é editado. Mudanças = nova migração.
-- =============================================================================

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
