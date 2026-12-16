import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it } from 'vitest'
import { TextoLivre } from './TextoLivre'

function Pai({ limite }: { limite?: number }) {
  const [texto, setTexto] = useState('')
  return <TextoLivre rotulo="Sugestões" valor={texto} aoMudar={setTexto} limite={limite} />
}

describe('TextoLivre', () => {
  it('atualiza o texto e o contador', async () => {
    render(<Pai limite={50} />)
    expect(screen.getByText('0/50 caracteres')).toBeInTheDocument()
    await userEvent.type(screen.getByLabelText('Sugestões'), 'Ótimo')
    expect(screen.getByLabelText('Sugestões')).toHaveValue('Ótimo')
    expect(screen.getByText('5/50 caracteres')).toBeInTheDocument()
  })

  it('não passa do limite', async () => {
    render(<Pai limite={5} />)
    await userEvent.type(screen.getByLabelText('Sugestões'), '1234567890')
    expect(screen.getByLabelText('Sugestões')).toHaveValue('12345')
    expect(screen.getByText('5/5 caracteres')).toBeInTheDocument()
  })
})
