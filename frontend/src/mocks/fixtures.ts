/**
 * Dados falsos (fixtures) do totem, espelhando `docs/api.md` (seção 1) e o
 * seed da migração V2 (`docs/modelo-dados.md`, seção 5): 4 seções, 17 perguntas.
 *
 * TODO(T-23): estes objetos são tipados de forma leve, só para os mocks.
 * Quando `npm run gen:api` gerar `src/api/schema.d.ts`, trocar os tipos abaixo
 * pelos tipos gerados (components['schemas'][...]). Não escreva tipos de API
 * à mão em `src/api` (regra do AGENTS.md).
 */

// Tipos locais e mínimos, usados SÓ dentro de src/mocks.
type TipoPergunta =
  | 'ESCALA_5'
  | 'ESCOLHA_UNICA'
  | 'ESCOLHA_COM_OUTRO'
  | 'NPS'
  | 'TEXTO_LIVRE'
  | 'NOME'
  | 'EMAIL'
  | 'CONSENTIMENTO'

interface OpcaoMock {
  id: number
  rotulo: string
  abreTexto: boolean
  ordem: number
}

interface PerguntaMock {
  id: number
  codigo: string
  texto: string
  tipo: TipoPergunta
  obrigatoria: boolean
  permiteNaoUtilizei: boolean
  ordem: number
  opcoes: OpcaoMock[]
}

interface SecaoMock {
  id: number
  titulo: string
  descricao: string | null
  ordem: number
  perguntas: PerguntaMock[]
}

/** Id da versão publicada no mock; o POST com outro valor devolve 409. */
export const VERSAO_ID_MOCK = 3

export const RECOMPENSA_MOCK = {
  modalidade: 'CUPOM',
  descricao: '10% de desconto na próxima visita',
} as const

// Funções pequenas para não repetir os mesmos campos em 17 perguntas.
function pergunta(
  id: number,
  ordem: number,
  codigo: string,
  texto: string,
  tipo: TipoPergunta,
  extras: Partial<PerguntaMock> = {},
): PerguntaMock {
  return {
    id,
    codigo,
    texto,
    tipo,
    obrigatoria: false,
    permiteNaoUtilizei: false,
    ordem,
    opcoes: [],
    ...extras,
  }
}

/** Cria opções com ids sequenciais a partir de `idInicial`. */
function opcoes(idInicial: number, rotulos: string[], idxAbreTexto = -1): OpcaoMock[] {
  return rotulos.map((rotulo, i) => ({
    id: idInicial + i,
    rotulo,
    abreTexto: i === idxAbreTexto,
    ordem: i + 1,
  }))
}

const FAIXAS = ['18–24', '25–30', '31–40', '41–60', '61+']

const secoes: SecaoMock[] = [
  {
    id: 10,
    titulo: 'Avalie nossos serviços',
    descricao: null,
    ordem: 1,
    perguntas: [
      pergunta(101, 1, 'ATENDIMENTO', 'Atendimento', 'ESCALA_5'),
      pergunta(102, 2, 'LIMPEZA', 'Limpeza', 'ESCALA_5'),
      pergunta(103, 3, 'INSTALACOES', 'Instalações', 'ESCALA_5'),
      pergunta(104, 4, 'AR', 'Ar-condicionado', 'ESCALA_5'),
      pergunta(105, 5, 'TV', 'TV', 'ESCALA_5', { permiteNaoUtilizei: true }),
      pergunta(106, 6, 'HIDRO', 'Hidro', 'ESCALA_5', { permiteNaoUtilizei: true }),
      pergunta(107, 7, 'REFEICOES', 'Refeições', 'ESCALA_5', {
        permiteNaoUtilizei: true,
      }),
    ],
  },
  {
    id: 11,
    titulo: 'Gostaríamos de conhecer um pouco mais sobre você',
    descricao: null,
    ordem: 2,
    perguntas: [
      pergunta(108, 1, 'FREQUENCIA', 'Com que frequência você vai a motéis?', 'ESCOLHA_UNICA', {
        opcoes: opcoes(500, [
          'Primeira vez',
          'Algumas vezes por ano',
          '1–3x por mês',
          '1x por semana ou mais',
        ]),
      }),
      pergunta(109, 2, 'FIDELIDADE', 'Frequenta sempre o Recanto Motel?', 'ESCOLHA_COM_OUTRO', {
        opcoes: opcoes(501, ['Sim', 'Não', 'Outros motéis — quais?'], 2),
      }),
      pergunta(110, 3, 'FAIXA_ETARIA_1', 'Faixa etária — parceiro(a) 1', 'ESCOLHA_UNICA', {
        opcoes: opcoes(510, FAIXAS),
      }),
      pergunta(111, 4, 'FAIXA_ETARIA_2', 'Faixa etária — parceiro(a) 2', 'ESCOLHA_UNICA', {
        opcoes: opcoes(520, FAIXAS),
      }),
      pergunta(112, 5, 'RELACIONAMENTO', 'Tipo de relacionamento', 'ESCOLHA_UNICA', {
        opcoes: opcoes(530, ['Namorados', 'Noivos', 'Casados', 'Amantes', 'Solteiros']),
      }),
    ],
  },
  {
    id: 12,
    titulo: 'Sua opinião',
    descricao: null,
    ordem: 3,
    perguntas: [
      // O NPS é a única pergunta obrigatória do seed.
      pergunta(113, 1, 'NPS', 'De 0 a 10, quanto você recomendaria o motel a um amigo?', 'NPS', {
        obrigatoria: true,
      }),
      pergunta(114, 2, 'SUGESTAO', 'Sugestões', 'TEXTO_LIVRE'),
    ],
  },
  {
    id: 13,
    titulo: 'Identificação (opcional)',
    descricao: null,
    ordem: 4,
    perguntas: [
      pergunta(115, 1, 'NOME', 'Nome', 'NOME'),
      pergunta(116, 2, 'EMAIL', 'E-mail', 'EMAIL'),
      pergunta(
        117,
        3,
        'CONSENTIMENTO',
        'Autorizo o uso do meu nome e e-mail para contato do motel.',
        'CONSENTIMENTO',
      ),
    ],
  },
]

/** Corpo do `GET /api/totem/{token}/questionario`. */
export function criarQuestionarioMock() {
  return {
    quarto: { numero: '12' },
    versaoId: VERSAO_ID_MOCK,
    secoes,
    recompensa: RECOMPENSA_MOCK,
  }
}

/** Corpo do `201` do `POST /api/totem/{token}/avaliacoes`. */
export function criarRespostaEnvioMock() {
  return {
    avaliacaoId: 845,
    recompensa: {
      ...RECOMPENSA_MOCK,
      codigo: 'K7P-2QX-9MD',
      validaAte: '2027-01-08T02:59:59Z',
    },
  }
}
