import { GrupoOpcoes } from './GrupoOpcoes'
import type { ValorNps } from './tipos'

const NOTAS = Array.from({ length: 11 }, (_, i) => i) // 0..10

interface Props {
  rotulo: string
  valor: ValorNps
  aoMudar: (nota: number) => void
}

export function Nps({ rotulo, valor, aoMudar }: Props) {
  return (
    <div className="space-y-3">
      {/* 6 colunas no celular (0–5 e 6–10 em duas linhas); 11 no tablet. */}
      <GrupoOpcoes
        rotulo={rotulo}
        className="grid grid-cols-6 gap-2 sm:grid-cols-11"
        itens={NOTAS.map((nota) => ({
          chave: nota,
          conteudo: nota,
          selecionado: valor === nota,
          aoSelecionar: () => aoMudar(nota),
          className: 'px-0 font-semibold',
        }))}
      />
      <div className="flex justify-between gap-4 text-lg text-muted-foreground" aria-hidden="true">
        <span>Nada provável</span>
        <span>Muito provável</span>
      </div>
    </div>
  )
}
