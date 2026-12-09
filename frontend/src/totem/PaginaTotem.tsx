import { Button } from '@/componentes/ui/button'
import { useParams } from 'react-router'

// Origem da resposta, definida pela ROTA (docs/api.md): /t = tablet, /q = QR code.
export type Origem = 'TABLET' | 'QRCODE'

function Totem({ origem }: { origem: Origem }) {
  // useParams lê os parâmetros dinâmicos da URL (o ":token" da rota).
  // O token identifica o quarto e nunca deve ir para logs (LGPD).
  const { token } = useParams()

  return (
    // data-tema="totem" ativa o conjunto de tokens ESCURO de src/index.css: todas as
    // cores abaixo (bg-background, text-primary…) vêm dele, nenhuma é fixa aqui.
    <main
      data-tema="totem"
      data-origem={origem}
      data-token-presente={token ? 'sim' : 'nao'}
      className="flex min-h-dvh flex-col items-center justify-center gap-8 bg-background p-8 text-center text-foreground"
    >
      {/* O logo do motel já é um círculo com fundo preto, por isso se mistura ao tema. */}
      <img
        src="/logo.webp"
        alt="Recanto Motel"
        width={160}
        height={160}
        className="size-40 rounded-full"
      />
      <p className="text-sm tracking-[0.3em] text-primary uppercase">
        Onde cada detalhe se transforma em memória
      </p>
      <h1 className="text-4xl font-semibold text-primary md:text-5xl">Avalie sua estadia</h1>
      <p className="max-w-prose text-xl leading-relaxed text-muted-foreground">
        Foi um prazer receber você. Conte-nos como foi a sua experiência: leva só um minutinho e nos
        ajuda a cuidar ainda melhor de cada detalhe.
      </p>
      <Button size="totem" className="w-full max-w-sm">
        Começar
      </Button>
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
