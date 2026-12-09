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
    // data-tema="admin": tokens de tema claro (creme) para a área de trabalho; só o
    // menu lateral usa os tokens --sidebar*, que são escuros (identidade da marca).
    <div data-tema="admin" className="flex min-h-dvh bg-background text-foreground">
      <aside className="flex w-60 shrink-0 flex-col gap-1 border-r border-sidebar-border bg-sidebar p-4 text-sidebar-foreground">
        <div className="mb-6 flex flex-col items-center gap-2 text-center">
          <img src="/logo.webp" alt="" width={80} height={80} className="size-20 rounded-full" />
          <p className="font-heading text-lg font-semibold text-sidebar-primary">Recanto Motel</p>
          <p className="text-xs text-sidebar-foreground/70">Sistema de Avaliação</p>
        </div>
        <nav aria-label="Menu principal" className="flex flex-1 flex-col gap-1">
          {itensMenu.map((item) => (
            <NavLink
              key={item.para}
              to={item.para}
              end={item.fim}
              // NavLink informa se o link está ativo, para destacarmos o item atual.
              className={({ isActive }) =>
                cn(
                  'rounded-lg px-3 py-2 text-sm hover:bg-sidebar-accent hover:text-sidebar-accent-foreground',
                  isActive && 'bg-sidebar-accent font-medium text-sidebar-accent-foreground',
                )
              }
            >
              {item.rotulo}
            </NavLink>
          ))}
        </nav>
        {/* Logout real (e guarda de rotas) entram na T-30. */}
        <Button
          variant="outline"
          disabled
          className="border-sidebar-border bg-transparent text-sidebar-foreground"
        >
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
