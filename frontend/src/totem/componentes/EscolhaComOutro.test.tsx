import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import { EscolhaComOutro } from './EscolhaComOutro'
import type { ValorEscolhaComOutro } from './tipos'

const opcoes = [
  { id: 501, rotulo: 'Sim', abreTexto: false, ordem: 1 },
  { id: 503, rotulo: 'Outros motéis — quais?', abreTexto: true, ordem: 2 },
]

function Pai({ aoMudar }: { aoMudar: (v: ValorEscolhaComOutro) => void }) {
  const [valor, setValor] = useState<ValorEscolhaComOutro>(null)
  return (
    <EscolhaComOutro
      rotulo="Frequenta?"
      opcoes={opcoes}
      valor={valor}
      aoMudar={(v) => {
        setValor(v)
        aoMudar(v)
      }}
    />
  )
}

describe('EscolhaComOutro', () => {
  it('não mostra o campo de texto para opções comuns', async () => {
    const aoMudar = vi.fn()
    render(<Pai aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('radio', { name: 'Sim' }))
    expect(aoMudar).toHaveBeenCalledWith({ opcaoId: 501, texto: '' })
    expect(screen.queryByLabelText('Quais?')).toBeNull()
  })

  it('mostra o campo ao escolher "Outros" e devolve {opcaoId, texto}', async () => {
    const aoMudar = vi.fn()
    render(<Pai aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('radio', { name: 'Outros motéis — quais?' }))
    await userEvent.type(screen.getByLabelText('Quais?'), 'Motel X')
    expect(aoMudar).toHaveBeenLastCalledWith({ opcaoId: 503, texto: 'Motel X' })
  })

  it('esconde e zera o texto ao trocar de opção', async () => {
    const aoMudar = vi.fn()
    render(<Pai aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('radio', { name: 'Outros motéis — quais?' }))
    await userEvent.type(screen.getByLabelText('Quais?'), 'abc')
    await userEvent.click(screen.getByRole('radio', { name: 'Sim' }))
    expect(aoMudar).toHaveBeenLastCalledWith({ opcaoId: 501, texto: '' })
    expect(screen.queryByLabelText('Quais?')).toBeNull()
  })
})
