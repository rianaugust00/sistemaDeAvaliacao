import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { PerguntaTotem } from './PerguntaTotem'
import type { PerguntaUi } from './tipos'

function pergunta(extra: Partial<PerguntaUi>): PerguntaUi {
  return {
    id: 1,
    codigo: 'X',
    texto: 'Pergunta de teste',
    tipo: 'ESCALA_5',
    obrigatoria: false,
    permiteNaoUtilizei: false,
    opcoes: [],
    ...extra,
  }
}

describe('PerguntaTotem', () => {
  it('mostra o texto da pergunta como título', () => {
    render(<PerguntaTotem pergunta={pergunta({})} valor={null} aoMudar={() => {}} />)
    expect(screen.getByRole('heading', { name: /Pergunta de teste/ })).toBeInTheDocument()
  })

  it('ESCALA_5 com "Não utilizei"', async () => {
    const aoMudar = vi.fn()
    render(
      <PerguntaTotem
        pergunta={pergunta({ permiteNaoUtilizei: true })}
        valor={null}
        aoMudar={aoMudar}
      />,
    )
    expect(screen.getAllByRole('radio')).toHaveLength(6)
    await userEvent.click(screen.getByRole('radio', { name: '5 - Excelente' }))
    expect(aoMudar).toHaveBeenCalledWith(5)
  })

  it('ESCOLHA_UNICA', async () => {
    const aoMudar = vi.fn()
    const opcoes = [{ id: 7, rotulo: 'Casal', abreTexto: false, ordem: 1 }]
    render(
      <PerguntaTotem
        pergunta={pergunta({ tipo: 'ESCOLHA_UNICA', opcoes })}
        valor={null}
        aoMudar={aoMudar}
      />,
    )
    await userEvent.click(screen.getByRole('radio', { name: 'Casal' }))
    expect(aoMudar).toHaveBeenCalledWith(7)
  })

  it('ESCOLHA_COM_OUTRO mostra o campo de texto', () => {
    const opcoes = [{ id: 9, rotulo: 'Outros — quais?', abreTexto: true, ordem: 1 }]
    render(
      <PerguntaTotem
        pergunta={pergunta({ tipo: 'ESCOLHA_COM_OUTRO', opcoes })}
        valor={{ opcaoId: 9, texto: '' }}
        aoMudar={() => {}}
      />,
    )
    expect(screen.getByLabelText('Quais?')).toBeInTheDocument()
  })

  it('NPS tem 11 notas', () => {
    render(<PerguntaTotem pergunta={pergunta({ tipo: 'NPS' })} valor={null} aoMudar={() => {}} />)
    expect(screen.getAllByRole('radio')).toHaveLength(11)
  })

  it('TEXTO_LIVRE', async () => {
    const aoMudar = vi.fn()
    render(
      <PerguntaTotem pergunta={pergunta({ tipo: 'TEXTO_LIVRE' })} valor="" aoMudar={aoMudar} />,
    )
    await userEvent.type(screen.getByRole('textbox'), 'a')
    expect(aoMudar).toHaveBeenCalledWith('a')
  })
})
