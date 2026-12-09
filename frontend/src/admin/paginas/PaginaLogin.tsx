export function PaginaLogin() {
  return (
    // data-tema="admin": tema claro creme. O cartão usa os tokens bg-card/border,
    // então acompanha qualquer ajuste de paleta feito em src/index.css.
    <main
      data-tema="admin"
      className="flex min-h-dvh flex-col items-center justify-center gap-6 bg-background p-8 text-foreground"
    >
      <img
        src="/logo.webp"
        alt="Recanto Motel"
        width={112}
        height={112}
        className="size-28 rounded-full"
      />
      <section className="w-full max-w-sm rounded-xl border bg-card p-6 text-card-foreground shadow-sm">
        <h1 className="text-2xl font-semibold text-primary">Entrar</h1>
        <p className="mt-2 text-muted-foreground">
          Formulário de login em construção (tarefa T-30).
        </p>
      </section>
    </main>
  )
}
