import { render, screen } from '@testing-library/react'
import { createMemoryRouter } from 'react-router'
import { RouterProvider } from 'react-router/dom'
import { describe, expect, it } from 'vitest'
import { rotas } from './rotas'

// createMemoryRouter guarda a "URL" na memória: serve para testar rotas sem navegador.
function renderizarEm(caminho: string) {
  const router = createMemoryRouter(rotas, { initialEntries: [caminho] })
  return render(<RouterProvider router={router} />)
}

describe('rotas', () => {
  it('/t/:token abre o totem com origem TABLET', async () => {
    renderizarEm('/t/abc')
    expect(await screen.findByRole('heading', { name: 'Avalie sua estadia' })).toBeInTheDocument()
    expect(document.querySelector('[data-origem="TABLET"]')).not.toBeNull()
  })

  it('/q/:token abre o totem com origem QRCODE', async () => {
    renderizarEm('/q/abc')
    await screen.findByRole('heading', { name: 'Avalie sua estadia' })
    expect(document.querySelector('[data-origem="QRCODE"]')).not.toBeNull()
  })

  it('/admin mostra o layout com menu e o painel', async () => {
    renderizarEm('/admin')
    expect(await screen.findByRole('navigation', { name: 'Menu principal' })).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: 'Painel' })).toBeInTheDocument()
  })

  it('/admin/quartos mostra a página de quartos dentro do layout', async () => {
    renderizarEm('/admin/quartos')
    expect(await screen.findByRole('heading', { name: 'Quartos' })).toBeInTheDocument()
    expect(screen.getByRole('navigation', { name: 'Menu principal' })).toBeInTheDocument()
  })

  it('/admin/login mostra a tela de login sem o menu', async () => {
    renderizarEm('/admin/login')
    expect(await screen.findByRole('heading', { name: 'Entrar' })).toBeInTheDocument()
    expect(screen.queryByRole('navigation')).toBeNull()
  })
})
