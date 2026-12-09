import { queryClient } from '@/api/queryClient'
import { QueryClientProvider } from '@tanstack/react-query'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { createBrowserRouter } from 'react-router'
import { RouterProvider } from 'react-router/dom'
import './index.css'
import { rotas } from './rotas'

const router = createBrowserRouter(rotas)

// Ativa os mocks (MSW) só em desenvolvimento e só se VITE_USAR_MOCKS=true.
// O `import()` dinâmico faz o Vite separar o código dos mocks do bundle principal;
// com a condição `import.meta.env.DEV` ele nem entra no build de produção.
async function iniciarMocks() {
  if (import.meta.env.DEV && import.meta.env.VITE_USAR_MOCKS === 'true') {
    const { worker } = await import('./mocks/navegador')
    await worker.start({ onUnhandledFrame: 'bypass' })
  }
}

await iniciarMocks()

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    {/* O Provider disponibiliza o cache do TanStack Query para toda a árvore. */}
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>
  </StrictMode>,
)
