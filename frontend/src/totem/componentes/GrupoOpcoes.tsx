import { useRef, type KeyboardEvent, type ReactNode } from 'react'
import { Button } from '@/componentes/ui/button'
import { cn } from '@/lib/utils'

export interface ItemOpcao {
  chave: string | number
  conteudo: ReactNode
  /** Nome lido por leitores de tela, quando o conteúdo visual não basta. */
  nomeAcessivel?: string
  selecionado: boolean
  aoSelecionar: () => void
  className?: string
}

interface Props {
  /** Texto da pergunta: vira o nome acessível do grupo. */
  rotulo: string
  itens: ItemOpcao[]
  className?: string
}

// Grupo de botões que se comporta como um "radio group" (padrão WAI-ARIA):
//  - o contêiner tem role="radiogroup" e cada botão role="radio" + aria-checked;
//  - só UM botão entra na ordem do Tab (o selecionado, ou o primeiro se nenhum);
//  - as setas movem o foco E a seleção, como em radio nativo.
// Assim o teclado e leitores de tela entendem que é "uma escolha entre várias".
export function GrupoOpcoes({ rotulo, itens, className }: Props) {
  const grupoRef = useRef<HTMLDivElement>(null)
  const indiceSelecionado = itens.findIndex((i) => i.selecionado)
  const indiceTab = indiceSelecionado >= 0 ? indiceSelecionado : 0

  function aoTeclar(e: KeyboardEvent<HTMLDivElement>) {
    const avanca = e.key === 'ArrowRight' || e.key === 'ArrowDown'
    const volta = e.key === 'ArrowLeft' || e.key === 'ArrowUp'
    if (!avanca && !volta) return
    e.preventDefault()
    const atual = itens.findIndex(
      (_, i) => grupoRef.current?.querySelectorAll('[role="radio"]')[i] === document.activeElement,
    )
    const base = atual >= 0 ? atual : indiceTab
    const proximo = (base + (avanca ? 1 : -1) + itens.length) % itens.length
    grupoRef.current?.querySelectorAll<HTMLElement>('[role="radio"]')[proximo]?.focus()
    itens[proximo].aoSelecionar()
  }

  return (
    <div
      ref={grupoRef}
      role="radiogroup"
      aria-label={rotulo}
      onKeyDown={aoTeclar}
      className={className}
    >
      {itens.map((item, i) => (
        <Button
          key={item.chave}
          type="button"
          size="totem"
          role="radio"
          aria-checked={item.selecionado}
          aria-label={item.nomeAcessivel}
          tabIndex={i === indiceTab ? 0 : -1}
          variant={item.selecionado ? 'default' : 'outline'}
          onClick={item.aoSelecionar}
          // whitespace-normal: rótulos longos quebram de linha em vez de estourar a tela.
          className={cn('h-auto min-h-14 py-3 text-xl whitespace-normal', item.className)}
        >
          {item.conteudo}
        </Button>
      ))}
    </div>
  )
}
