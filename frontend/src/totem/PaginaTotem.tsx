import { Button } from '@/componentes/ui/button'
import { useParams } from 'react-router'

// Origem da resposta, definida pela ROTA (docs/api.md): /t = tablet, /q = QR code.
export type Origem = 'TABLET' | 'QRCODE'

function Totem({ origem }: { origem: Origem }) {
  // useParams lê os parâmetros dinâmicos da URL (o ":token" da rota).
  // O token identifica o quarto e nunca deve ir para logs (LGPD).
  const { token } = useParams()

  return (
    <main
      data-origem={origem}
      data-token-presente={token ? 'sim' : 'nao'}
      className="flex min-h-dvh flex-col items-center justify-center gap-8 bg-background p-8 text-center"
    >
      <h1 className="text-4xl font-semibold">Avalie sua estadia</h1>
      <p className="max-w-prose text-xl text-muted-foreground">
        Tela de boas-vindas do totem (esqueleto). O fluxo completo vem na tarefa T-21.
      </p>
      <Button size="totem">Começar</Button>
    </main>
  )
}

// Dois componentes finos, um por rota, só para fixar a origem.
export function PaginaTotemTablet() {
  return <Totem origem="TABLET" />
}

export function PaginaTotemQrCode() {
  return <Totem origem="QRCODE" />
}
