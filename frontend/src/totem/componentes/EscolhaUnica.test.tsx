import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { EscolhaUnica } from './EscolhaUnica'

const opcoes = [
  { id: 2, rotulo: 'Não', abreTexto: false, ordem: 2 },
  { id: 1, rotulo: 'Sim', abreTexto: false, ordem: 1 },
]

describe('EscolhaUnica', () => {
  it('lista as opções em ordem e informa a escolha', async () => {
    const aoMudar = vi.fn()
    render(<EscolhaUnica rotulo="Voltaria?" opcoes={opcoes} valor={null} aoMudar={aoMudar} />)
    const radios = screen.getAllByRole('radio')
    expect(radios.map((r) => r.textContent)).toEqual(['Sim', 'Não'])
    await userEvent.click(screen.getByRole('radio', { name: 'Não' }))
    expect(aoMudar).toHaveBeenCalledWith(2)
  })

  it('marca a opção do valor recebido', () => {
    render(<EscolhaUnica rotulo="Voltaria?" opcoes={opcoes} valor={1} aoMudar={() => {}} />)
    expect(screen.getByRole('radio', { name: 'Sim' })).toHaveAttribute('aria-checked', 'true')
    expect(screen.getByRole('radio', { name: 'Não' })).toHaveAttribute('aria-checked', 'false')
  })
})
