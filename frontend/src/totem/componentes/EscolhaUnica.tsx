import { GrupoOpcoes } from './GrupoOpcoes'
import type { OpcaoPergunta, ValorEscolhaUnica } from './tipos'

interface Props {
  rotulo: string
  opcoes: OpcaoPergunta[]
  /** id da opção escolhida (componente controlado). */
  valor: ValorEscolhaUnica
  aoMudar: (opcaoId: number) => void
}

export function EscolhaUnica({ rotulo, opcoes, valor, aoMudar }: Props) {
  const ordenadas = [...opcoes].sort((a, b) => a.ordem - b.ordem)
  return (
    <GrupoOpcoes
      rotulo={rotulo}
      className="grid grid-cols-1 gap-3 sm:grid-cols-2"
      itens={ordenadas.map((o) => ({
        chave: o.id,
        conteudo: o.rotulo,
        selecionado: valor === o.id,
        aoSelecionar: () => aoMudar(o.id),
      }))}
    />
  )
}
