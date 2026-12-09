// ATENÇÃO: estes tipos são TEMPORÁRIOS. Descrevem só o que os componentes de
// pergunta precisam, no formato de docs/api.md (seção 1). Na T-23, quando
// `src/api/schema.d.ts` for gerado a partir do OpenAPI, eles serão trocados por
// tipos derivados dele (regra do projeto: tipos de API não são escritos à mão).

/** Tipos de pergunta que o totem sabe desenhar. */
export type TipoPergunta =
  'ESCALA_5' | 'ESCOLHA_UNICA' | 'ESCOLHA_COM_OUTRO' | 'NPS' | 'TEXTO_LIVRE'

export interface OpcaoPergunta {
  id: number
  rotulo: string
  /** Quando true, escolher esta opção mostra o campo "Outros — quais?". */
  abreTexto: boolean
  ordem: number
}

export interface PerguntaUi {
  id: number
  codigo: string
  texto: string
  tipo: TipoPergunta
  obrigatoria: boolean
  permiteNaoUtilizei: boolean
  opcoes: OpcaoPergunta[]
}

/** Marcador de "Não utilizei" em perguntas de escala (vira `naoUtilizado: true` no envio). */
export const NAO_UTILIZEI = 'NAO_UTILIZEI' as const

/** Escala 1–5, "Não utilizei" ou nada respondido (null). */
export type ValorEscala = number | typeof NAO_UTILIZEI | null
/** id da opção escolhida, ou null. */
export type ValorEscolhaUnica = number | null
/** Opção escolhida + texto do campo "Outros — quais?" (vazio nas demais). */
export type ValorEscolhaComOutro = { opcaoId: number; texto: string } | null
/** Nota 0–10, ou null. */
export type ValorNps = number | null
export type ValorTexto = string

export type ValorResposta =
  ValorEscala | ValorEscolhaUnica | ValorEscolhaComOutro | ValorNps | ValorTexto
