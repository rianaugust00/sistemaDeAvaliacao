import type { RouteObject } from 'react-router'
import { Navigate } from 'react-router'

/**
 * Mapa de rotas (docs/arquitetura.md, seção 3).
 *
 * CODE SPLITTING: cada rota usa `lazy: () => import(...)`. O `import()` dinâmico
 * faz o Vite gerar um arquivo JS separado por área; o navegador só baixa o que
 * a rota visitada precisa. Por isso o tablet do totem NÃO baixa o código do admin.
 * Regra: nunca importe `admin/*` de dentro de `totem/*` (nem o contrário).
 */
export const rotas: RouteObject[] = [
  { path: '/', element: <Navigate to="/admin" replace /> },

  // --- Totem (público) ---
  {
    path: '/t/:token',
    lazy: async () => ({ Component: (await import('./totem/PaginaTotem')).PaginaTotemTablet }),
  },
  {
    path: '/q/:token',
    lazy: async () => ({ Component: (await import('./totem/PaginaTotem')).PaginaTotemQrCode }),
  },

  // --- Admin ---
  {
    path: '/admin/login',
    lazy: async () => ({ Component: (await import('./admin/paginas/PaginaLogin')).PaginaLogin }),
  },
  {
    path: '/admin',
    lazy: async () => ({ Component: (await import('./admin/LayoutAdmin')).LayoutAdmin }),
    children: [
      {
        index: true,
        lazy: async () => ({
          Component: (await import('./admin/paginas/PaginaPainel')).PaginaPainel,
        }),
      },
      {
        path: 'avaliacoes',
        lazy: async () => ({
          Component: (await import('./admin/paginas/PaginaAvaliacoes')).PaginaAvaliacoes,
        }),
      },
      {
        path: 'questionario',
        lazy: async () => ({
          Component: (await import('./admin/paginas/PaginaQuestionario')).PaginaQuestionario,
        }),
      },
      {
        path: 'quartos',
        lazy: async () => ({
          Component: (await import('./admin/paginas/PaginaQuartos')).PaginaQuartos,
        }),
      },
      {
        path: 'recompensa',
        lazy: async () => ({
          Component: (await import('./admin/paginas/PaginaRecompensa')).PaginaRecompensa,
        }),
      },
      {
        path: 'usuarios',
        lazy: async () => ({
          Component: (await import('./admin/paginas/PaginaUsuarios')).PaginaUsuarios,
        }),
      },
    ],
  },

  { path: '*', element: <p className="p-8">Página não encontrada.</p> },
]
