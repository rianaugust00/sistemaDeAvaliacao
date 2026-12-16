import { useId } from 'react'
import { GrupoOpcoes } from './GrupoOpcoes'
import { classeCampo } from './estilos'
import type { OpcaoPergunta, ValorEscolhaComOutro } from './tipos'

interface Props {
  rotulo: string
  opcoes: OpcaoPergunta[]
  valor: ValorEscolhaComOutro
  aoMudar: (valor: ValorEscolhaComOutro) => void
}

const LIMITE_TEXTO = 200

export function EscolhaComOutro({ rotulo, opcoes, valor, aoMudar }: Props) {
  const idCampo = useId()
  const ordenadas = [...opcoes].sort((a, b) => a.ordem - b.ordem)
  const escolhida = ordenadas.find((o) => o.id === valor?.opcaoId)

  return (
    <div className="space-y-4">
      <GrupoOpcoes
        rotulo={rotulo}
        className="grid grid-cols-1 gap-3 sm:grid-cols-2"
        itens={ordenadas.map((o) => ({
          chave: o.id,
          conteudo: o.rotulo,
          selecionado: valor?.opcaoId === o.id,
          // Trocar de opção zera o texto: ele só vale para a opção "outro".
          aoSelecionar: () =>
            aoMudar({ opcaoId: o.id, texto: o.id === valor?.opcaoId ? valor.texto : '' }),
        }))}
      />
      {escolhida?.abreTexto && (
        <div className="space-y-2">
          <label htmlFor={idCampo} className="block text-xl font-medium">
            Quais?
          </label>
          <input
            id={idCampo}
            type="text"
            autoFocus
            maxLength={LIMITE_TEXTO}
            value={valor?.texto ?? ''}
            onChange={(e) => aoMudar({ opcaoId: escolhida.id, texto: e.target.value })}
            className={classeCampo}
          />
        </div>
      )}
    </div>
  )
}
