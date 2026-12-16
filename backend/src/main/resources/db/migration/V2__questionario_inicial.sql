-- =============================================================================
-- V2 — Dados iniciais (docs/modelo-dados.md, seção 5)
--
-- Cria o questionário que o motel aplica hoje em papel, como versão 1 PUBLICADA,
-- e a configuração de recompensa padrão (NENHUMA). Quartos e usuários não entram
-- aqui: são cadastrados pelo admin / criados no startup a partir do .env.
--
-- Técnica usada: INSERT ... SELECT com uma lista VALUES. Assim não precisamos saber
-- os ids gerados (BIGSERIAL): ligamos as linhas pela "ordem" da seção e pelo "codigo"
-- da pergunta.
-- =============================================================================

INSERT INTO questionario (nome) VALUES ('Pesquisa de satisfação');

INSERT INTO questionario_versao (questionario_id, numero, status, publicada_em)
SELECT id, 1, 'PUBLICADA', now()
FROM questionario;

-- ---------------------------------------------------------------------------
-- Seções
-- ---------------------------------------------------------------------------
INSERT INTO secao (versao_id, titulo, descricao, ordem)
SELECT v.id, s.titulo, s.descricao, s.ordem
FROM questionario_versao v
CROSS JOIN (VALUES
    ('Avalie nossos serviços',                           NULL, 1),
    ('Gostaríamos de conhecer um pouco mais sobre você', NULL, 2),
    ('Sua opinião',                                      NULL, 3),
    ('Identificação (opcional)',
     'Seus dados só serão gravados se você autorizar.',        4)
) AS s (titulo, descricao, ordem);

-- ---------------------------------------------------------------------------
-- Perguntas (17)
-- ---------------------------------------------------------------------------
INSERT INTO pergunta (secao_id, codigo, texto, tipo, obrigatoria, permite_nao_utilizei, ordem)
SELECT s.id, p.codigo, p.texto, p.tipo, p.obrigatoria, p.permite_nao_utilizei, p.ordem
FROM (VALUES
    -- Seção 1 — Avaliação dos serviços (Excelente … Péssimo)
    (1, 'ATENDIMENTO',    'Atendimento',     'ESCALA_5', FALSE, FALSE, 1),
    (1, 'LIMPEZA',        'Limpeza',         'ESCALA_5', FALSE, FALSE, 2),
    (1, 'INSTALACOES',    'Instalações',     'ESCALA_5', FALSE, FALSE, 3),
    (1, 'AR',             'Ar-condicionado', 'ESCALA_5', FALSE, FALSE, 4),
    (1, 'TV',             'TV',              'ESCALA_5', FALSE, TRUE,  5),
    (1, 'HIDRO',          'Hidro',           'ESCALA_5', FALSE, TRUE,  6),
    (1, 'REFEICOES',      'Refeições',       'ESCALA_5', FALSE, TRUE,  7),
    -- Seção 2 — Perfil
    (2, 'FREQUENCIA',     'Com que frequência você vai a motéis?', 'ESCOLHA_UNICA',     FALSE, FALSE, 1),
    (2, 'FIDELIDADE',     'Frequenta sempre o Recanto Motel?',     'ESCOLHA_COM_OUTRO', FALSE, FALSE, 2),
    (2, 'FAIXA_ETARIA_1', 'Faixa etária — parceiro(a) 1',          'ESCOLHA_UNICA',     FALSE, FALSE, 3),
    (2, 'FAIXA_ETARIA_2', 'Faixa etária — parceiro(a) 2',          'ESCOLHA_UNICA',     FALSE, FALSE, 4),
    (2, 'RELACIONAMENTO', 'Tipo de relacionamento',                'ESCOLHA_UNICA',     FALSE, FALSE, 5),
    -- Seção 3 — Recomendação e sugestões
    (3, 'NPS',            'De 0 a 10, quanto você recomendaria o motel a um amigo?', 'NPS', TRUE, FALSE, 1),
    (3, 'SUGESTAO',       'Sugestões',                                       'TEXTO_LIVRE', FALSE, FALSE, 2),
    -- Seção 4 — Identificação (opcional, LGPD)
    (4, 'NOME',           'Nome',   'NOME',  FALSE, FALSE, 1),
    (4, 'EMAIL',          'E-mail', 'EMAIL', FALSE, FALSE, 2),
    (4, 'CONSENTIMENTO',  'Autorizo o uso do meu nome e e-mail para contato do motel.', 'CONSENTIMENTO', FALSE, FALSE, 3)
) AS p (secao_ordem, codigo, texto, tipo, obrigatoria, permite_nao_utilizei, ordem)
JOIN secao s ON s.ordem = p.secao_ordem;

-- ---------------------------------------------------------------------------
-- Opções das perguntas de escolha
-- (ESCALA_5 e NPS não têm linhas aqui: os rótulos são fixos e o valor vai em
--  resposta.valor_numerico — ver docs/modelo-dados.md, seção 2)
-- ---------------------------------------------------------------------------
INSERT INTO opcao (pergunta_id, rotulo, abre_texto, ordem)
SELECT p.id, o.rotulo, o.abre_texto, o.ordem
FROM (VALUES
    ('FREQUENCIA',     'Primeira vez',             FALSE, 1),
    ('FREQUENCIA',     'Algumas vezes por ano',    FALSE, 2),
    ('FREQUENCIA',     '1–3x por mês',             FALSE, 3),
    ('FREQUENCIA',     '1x por semana ou mais',    FALSE, 4),

    ('FIDELIDADE',     'Sim',                      FALSE, 1),
    ('FIDELIDADE',     'Não',                      FALSE, 2),
    ('FIDELIDADE',     'Outros motéis — quais?',   TRUE,  3),

    ('FAIXA_ETARIA_1', '18–24', FALSE, 1),
    ('FAIXA_ETARIA_1', '25–30', FALSE, 2),
    ('FAIXA_ETARIA_1', '31–40', FALSE, 3),
    ('FAIXA_ETARIA_1', '41–60', FALSE, 4),
    ('FAIXA_ETARIA_1', '61+',   FALSE, 5),

    ('FAIXA_ETARIA_2', '18–24', FALSE, 1),
    ('FAIXA_ETARIA_2', '25–30', FALSE, 2),
    ('FAIXA_ETARIA_2', '31–40', FALSE, 3),
    ('FAIXA_ETARIA_2', '41–60', FALSE, 4),
    ('FAIXA_ETARIA_2', '61+',   FALSE, 5),

    ('RELACIONAMENTO', 'Namorados', FALSE, 1),
    ('RELACIONAMENTO', 'Noivos',    FALSE, 2),
    ('RELACIONAMENTO', 'Casados',   FALSE, 3),
    ('RELACIONAMENTO', 'Amantes',   FALSE, 4),
    ('RELACIONAMENTO', 'Solteiros', FALSE, 5)
) AS o (codigo, rotulo, abre_texto, ordem)
JOIN pergunta p ON p.codigo = o.codigo;

-- ---------------------------------------------------------------------------
-- Recompensa: começa desligada; o motel escolhe a modalidade no painel.
-- ---------------------------------------------------------------------------
INSERT INTO config_recompensa (modalidade) VALUES ('NENHUMA');
