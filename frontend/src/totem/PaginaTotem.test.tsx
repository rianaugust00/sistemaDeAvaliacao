import { render, screen } from '@testing-library/react'
import { createMemoryRouter } from 'react-router'
import { RouterProvider } from 'react-router/dom'
import { describe, expect, it } from 'vitest'
import { PaginaTotemTablet } from './PaginaTotem'

describe('PaginaTotem', () => {
  it('mostra o slogan e um botão com altura mínima de 56 px (h-14)', async () => {
    const router = createMemoryRouter([{ path: '/t/:token', element: <PaginaTotemTablet /> }], {
      initialEntries: ['/t/abc'],
    })
    render(<RouterProvider router={router} />)

    expect(
      await screen.findByText(/Onde cada detalhe se transforma em memória/),
    ).toBeInTheDocument()
    // h-14 = 3,5rem = 56 px no Tailwind. O jsdom não calcula CSS, então checamos a classe.
    const botao = screen.getByRole('button', { name: 'Começar' })
    expect(botao).toHaveClass('h-14')
    expect(botao).toHaveClass('min-h-14')
  })
})
