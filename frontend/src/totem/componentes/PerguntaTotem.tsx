import { Escala5 } from './Escala5'
import { EscolhaComOutro } from './EscolhaComOutro'
import { EscolhaUnica } from './EscolhaUnica'
import { Nps } from './Nps'
import { TextoLivre } from './TextoLivre'
import type {
  PerguntaUi,
  ValorEscala,
  ValorEscolhaComOutro,
  ValorEscolhaUnica,
  ValorNps,
  ValorResposta,
} from './tipos'

interface Props {
  pergunta: PerguntaUi
  /** null/undefined = ainda sem resposta. */
  valor: ValorResposta | undefined
  aoMudar: (valor: ValorResposta) => void
}

// Escolhe o componente certo conforme `pergunta.tipo`. O valor chega como união
// de tipos; o `tipo` garante qual formato é o correto, por isso os "as" abaixo.
export function PerguntaTotem({ pergunta, valor, aoMudar }: Props) {
  const v = valor ?? null
  return (
    <section className="space-y-5">
      <h2 className="text-2xl font-semibold">
        {pergunta.texto}
        {!pergunta.obrigatoria && <span className="sr-only"> (opcional)</span>}
      </h2>
      {renderizar(pergunta, v, aoMudar)}
    </section>
  )
}

function renderizar(p: PerguntaUi, v: ValorResposta, aoMudar: Props['aoMudar']) {
  switch (p.tipo) {
    case 'ESCALA_5':
      return (
        <Escala5
          rotulo={p.texto}
          valor={v as ValorEscala}
          aoMudar={aoMudar}
          permiteNaoUtilizei={p.permiteNaoUtilizei}
        />
      )
    case 'ESCOLHA_UNICA':
      return (
        <EscolhaUnica
          rotulo={p.texto}
          opcoes={p.opcoes}
          valor={v as ValorEscolhaUnica}
          aoMudar={aoMudar}
        />
      )
    case 'ESCOLHA_COM_OUTRO':
      return (
        <EscolhaComOutro
          rotulo={p.texto}
          opcoes={p.opcoes}
          valor={v as ValorEscolhaComOutro}
          aoMudar={aoMudar}
        />
      )
    case 'NPS':
      return <Nps rotulo={p.texto} valor={v as ValorNps} aoMudar={aoMudar} />
    case 'TEXTO_LIVRE':
      return (
        <TextoLivre rotulo={p.texto} valor={typeof v === 'string' ? v : ''} aoMudar={aoMudar} />
      )
  }
}
