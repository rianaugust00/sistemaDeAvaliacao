import { Button } from '@/componentes/ui/button'
import { cn } from '@/lib/utils'
import { NavLink, Outlet } from 'react-router'

const itensMenu = [
  { para: '/admin', rotulo: 'Painel', fim: true },
  { para: '/admin/avaliacoes', rotulo: 'Avaliações' },
  { para: '/admin/questionario', rotulo: 'Questionário' },
  { para: '/admin/quartos', rotulo: 'Quartos' },
  { para: '/admin/recompensa', rotulo: 'Recompensa' },
  { para: '/admin/usuarios', rotulo: 'Usuários' },
]

export function LayoutAdmin() {
  return (
    <div className="flex min-h-dvh">
      <aside className="flex w-60 shrink-0 flex-col gap-1 border-r bg-sidebar p-4">
        <p className="mb-4 text-lg font-semibold">Sistema de Avaliação</p>
        <nav aria-label="Menu principal" className="flex flex-1 flex-col gap-1">
          {itensMenu.map((item) => (
            <NavLink
              key={item.para}
              to={item.para}
              end={item.fim}
              // NavLink informa se o link está ativo, para destacarmos o item atual.
              className={({ isActive }) =>
                cn(
                  'rounded-lg px-3 py-2 text-sm hover:bg-muted',
                  isActive && 'bg-muted font-medium',
                )
              }
            >
              {item.rotulo}
            </NavLink>
          ))}
        </nav>
        {/* Logout real (e guarda de rotas) entram na T-30. */}
        <Button variant="outline" disabled>
          Sair
        </Button>
      </aside>
      <main className="flex-1 p-8">
        {/* Outlet = "buraco" onde a página da rota filha é renderizada. */}
        <Outlet />
      </main>
    </div>
  )
}
