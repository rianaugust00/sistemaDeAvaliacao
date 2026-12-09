import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import { Escala5 } from './Escala5'
import { NAO_UTILIZEI, type ValorEscala } from './tipos'

// Como o componente é controlado, o teste usa um pai simples que guarda o valor.
function Pai({
  inicial = null,
  naoUtilizei = false,
  aoMudar = () => {},
}: {
  inicial?: ValorEscala
  naoUtilizei?: boolean
  aoMudar?: (v: ValorEscala) => void
}) {
  const [valor, setValor] = useState<ValorEscala>(inicial)
  return (
    <Escala5
      rotulo="TV"
      valor={valor}
      permiteNaoUtilizei={naoUtilizei}
      aoMudar={(v) => {
        setValor(v)
        aoMudar(v)
      }}
    />
  )
}

describe('Escala5', () => {
  it('mostra 5 opções num radiogroup e marca a escolhida', async () => {
    const aoMudar = vi.fn()
    render(<Pai aoMudar={aoMudar} />)
    expect(screen.getByRole('radiogroup', { name: 'TV' })).toBeInTheDocument()
    expect(screen.getAllByRole('radio')).toHaveLength(5)
    await userEvent.click(screen.getByRole('radio', { name: '4 - Bom' }))
    expect(aoMudar).toHaveBeenCalledWith(4)
    expect(screen.getByRole('radio', { name: '4 - Bom' })).toHaveAttribute('aria-checked', 'true')
    expect(screen.getByRole('radio', { name: '5 - Excelente' })).toHaveAttribute(
      'aria-checked',
      'false',
    )
  })

  it('só mostra "Não utilizei" quando permitido', async () => {
    const aoMudar = vi.fn()
    const { rerender } = render(<Pai />)
    expect(screen.queryByRole('radio', { name: 'Não utilizei' })).toBeNull()
    rerender(<Pai naoUtilizei aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('radio', { name: 'Não utilizei' }))
    expect(aoMudar).toHaveBeenCalledWith(NAO_UTILIZEI)
  })

  it('funciona pelo teclado com as setas', async () => {
    const aoMudar = vi.fn()
    render(<Pai inicial={2} aoMudar={aoMudar} />)
    await userEvent.tab()
    expect(screen.getByRole('radio', { name: '2 - Ruim' })).toHaveFocus()
    await userEvent.keyboard('{ArrowRight}')
    expect(aoMudar).toHaveBeenLastCalledWith(3)
    expect(screen.getByRole('radio', { name: '3 - Indiferente' })).toHaveFocus()
  })

  it('botões têm altura mínima de 56 px (classe min-h-14)', () => {
    render(<Pai />)
    screen.getAllByRole('radio').forEach((b) => expect(b.className).toContain('min-h-14'))
  })
})
