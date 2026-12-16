import { Star } from 'lucide-react'
import { GrupoOpcoes, type ItemOpcao } from './GrupoOpcoes'
import { NAO_UTILIZEI, type ValorEscala } from './tipos'

const ROTULOS = ['Péssimo', 'Ruim', 'Indiferente', 'Bom', 'Excelente']

interface Props {
  /** Texto da pergunta (nome acessível do grupo). */
  rotulo: string
  /** Componente CONTROLADO: o pai guarda o valor e este componente só o exibe. */
  valor: ValorEscala
  aoMudar: (valor: ValorEscala) => void
  permiteNaoUtilizei?: boolean
}

export function Escala5({ rotulo, valor, aoMudar, permiteNaoUtilizei = false }: Props) {
  const itens: ItemOpcao[] = ROTULOS.map((nome, i) => {
    const nota = i + 1
    return {
      chave: nota,
      selecionado: valor === nota,
      aoSelecionar: () => aoMudar(nota),
      nomeAcessivel: `${nota} - ${nome}`,
      // No celular os botões ficam em lista (linha); no tablet, em 5 colunas.
      className: 'justify-start sm:min-h-28 sm:flex-col sm:justify-center',
      conteudo: (
        <>
          <span className="flex items-center gap-1" aria-hidden="true">
            <Star className="size-6 fill-current" />
            <span className="font-semibold">{nota}</span>
          </span>
          <span aria-hidden="true">{nome}</span>
        </>
      ),
    }
  })

  if (permiteNaoUtilizei) {
    itens.push({
      chave: NAO_UTILIZEI,
      selecionado: valor === NAO_UTILIZEI,
      aoSelecionar: () => aoMudar(NAO_UTILIZEI),
      conteudo: 'Não utilizei',
      className: 'col-span-full',
    })
  }

  return (
    <GrupoOpcoes rotulo={rotulo} itens={itens} className="grid grid-cols-1 gap-3 sm:grid-cols-5" />
  )
}
