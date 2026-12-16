import { useId } from 'react'
import { classeCampo } from './estilos'

interface Props {
  rotulo: string
  valor: string
  aoMudar: (texto: string) => void
  /** O backend aceita até 2000; 500 é suficiente para uma sugestão e cabe na tela. */
  limite?: number
}

export function TextoLivre({ rotulo, valor, aoMudar, limite = 500 }: Props) {
  const idContador = useId()
  return (
    <div className="space-y-2">
      <textarea
        aria-label={rotulo}
        aria-describedby={idContador}
        rows={5}
        // maxLength impede de digitar além do limite (inclusive ao colar).
        maxLength={limite}
        value={valor}
        onChange={(e) => aoMudar(e.target.value)}
        className={`${classeCampo} h-auto min-h-40 py-3`}
      />
      <p id={idContador} className="text-right text-lg text-muted-foreground">
        {valor.length}/{limite} caracteres
      </p>
    </div>
  )
}
