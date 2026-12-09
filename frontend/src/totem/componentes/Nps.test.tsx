import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { Nps } from './Nps'

describe('Nps', () => {
  it('mostra notas de 0 a 10 e os rótulos das pontas', () => {
    render(<Nps rotulo="Recomendaria?" valor={null} aoMudar={() => {}} />)
    const radios = screen.getAllByRole('radio')
    expect(radios).toHaveLength(11)
    expect(radios[0]).toHaveTextContent('0')
    expect(radios[10]).toHaveTextContent('10')
    expect(screen.getByText('Nada provável')).toBeInTheDocument()
    expect(screen.getByText('Muito provável')).toBeInTheDocument()
  })

  it('aceita o 0 como nota válida (não confunde com "sem resposta")', async () => {
    const aoMudar = vi.fn()
    render(<Nps rotulo="Recomendaria?" valor={null} aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('radio', { name: '0' }))
    expect(aoMudar).toHaveBeenCalledWith(0)
    await userEvent.click(screen.getByRole('radio', { name: '10' }))
    expect(aoMudar).toHaveBeenCalledWith(10)
  })

  it('marca a nota recebida, inclusive o 0', () => {
    render(<Nps rotulo="Recomendaria?" valor={0} aoMudar={() => {}} />)
    expect(screen.getByRole('radio', { name: '0' })).toHaveAttribute('aria-checked', 'true')
  })
})
