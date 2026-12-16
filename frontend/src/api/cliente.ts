/**
 * Cliente HTTP mínimo. Os componentes NÃO chamam `fetch` direto: usam hooks do
 * TanStack Query (nesta pasta) que, por baixo, chamam `requisicao`.
 */

// Formato de erro do backend: Problem Details (RFC 9457), ver docs/api.md.
export interface ProblemDetails {
  type?: string
  title?: string
  status?: number
  detail?: string
  erros?: { campo: string; mensagem: string }[]
}

// Erro com o status HTTP e o corpo do problema, para a tela decidir o que mostrar.
export class ErroApi extends Error {
  readonly status: number
  readonly problema: ProblemDetails | null

  constructor(status: number, problema: ProblemDetails | null) {
    super(problema?.detail ?? problema?.title ?? `Erro ${status}`)
    this.name = 'ErroApi'
    this.status = status
    this.problema = problema
  }
}

export async function requisicao<T>(
  caminho: string,
  opcoes: { metodo?: string; corpo?: unknown; sinal?: AbortSignal } = {},
): Promise<T> {
  const resposta = await fetch(caminho, {
    method: opcoes.metodo ?? 'GET',
    headers: opcoes.corpo !== undefined ? { 'Content-Type': 'application/json' } : undefined,
    body: opcoes.corpo !== undefined ? JSON.stringify(opcoes.corpo) : undefined,
    // Envia o cookie HttpOnly com o JWT do admin (docs/arquitetura.md, Segurança).
    credentials: 'include',
    signal: opcoes.sinal,
  })

  if (!resposta.ok) {
    // O corpo pode não ser JSON (ex.: erro de proxy); nesse caso fica sem detalhes.
    const problema = (await resposta.json().catch(() => null)) as ProblemDetails | null
    throw new ErroApi(resposta.status, problema)
  }

  if (resposta.status === 204) return undefined as T
  return (await resposta.json()) as T
}
