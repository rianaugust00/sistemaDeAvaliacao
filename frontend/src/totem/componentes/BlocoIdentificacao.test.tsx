import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { BlocoIdentificacao } from './BlocoIdentificacao'

describe('BlocoIdentificacao', () => {
  it('começa sem consentimento e sem campos de nome/e-mail', () => {
    render(<BlocoIdentificacao aoMudar={() => {}} />)
    expect(screen.getByRole('checkbox')).not.toBeChecked()
    expect(screen.queryByLabelText(/Nome/)).toBeNull()
    expect(screen.queryByLabelText(/E-mail/)).toBeNull()
  })

  it('o texto do consentimento é claro e cita LGPD', () => {
    render(<BlocoIdentificacao aoMudar={() => {}} />)
    expect(
      screen.getByLabelText(/Autorizo o motel a guardar meu nome e e-mail/),
    ).toBeInTheDocument()
  })

  it('com consentimento, devolve nome e e-mail', async () => {
    const aoMudar = vi.fn()
    render(<BlocoIdentificacao aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('checkbox'))
    await userEvent.type(screen.getByLabelText(/Nome/), 'Maria')
    await userEvent.type(screen.getByLabelText(/E-mail/), 'maria@exemplo.com')
    expect(aoMudar).toHaveBeenLastCalledWith(
      { consentimento: true, nome: 'Maria', email: 'maria@exemplo.com' },
      true,
    )
  })

  it('e-mail vazio é válido; e-mail preenchido errado mostra erro e valido=false', async () => {
    const aoMudar = vi.fn()
    render(<BlocoIdentificacao aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('checkbox'))
    expect(aoMudar).toHaveBeenLastCalledWith({ consentimento: true, nome: '', email: '' }, true)
    await userEvent.type(screen.getByLabelText(/E-mail/), 'maria@')
    expect(await screen.findByRole('alert')).toHaveTextContent('Informe um e-mail válido.')
    expect(aoMudar).toHaveBeenLastCalledWith(expect.objectContaining({ email: 'maria@' }), false)
  })

  it('sem consentimento, descarta nome e e-mail digitados antes', async () => {
    const aoMudar = vi.fn()
    render(<BlocoIdentificacao aoMudar={aoMudar} />)
    await userEvent.click(screen.getByRole('checkbox'))
    await userEvent.type(screen.getByLabelText(/Nome/), 'Maria')
    await userEvent.click(screen.getByRole('checkbox'))
    expect(aoMudar).toHaveBeenLastCalledWith({ consentimento: false, nome: '', email: '' }, true)
  })
})
