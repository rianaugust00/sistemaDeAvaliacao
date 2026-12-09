/**
 * Handlers do MSW (Mock Service Worker) para a API do totem.
 *
 * O que é o MSW? Uma biblioteca que INTERCEPTA requisições HTTP e responde com
 * dados falsos. O código do app continua chamando `fetch('/api/...')` normalmente;
 * ele nem sabe que não há backend. Isso permite desenvolver e testar o totem
 * enquanto o backend (F1) ainda está sendo feito, seguindo o contrato `docs/api.md`.
 *
 * Os mesmos handlers servem a dois ambientes (ver `navegador.ts` e `servidor.ts`).
 *
 * Tokens especiais para simular situações:
 *  - "invalido"       -> 404 (token que não existe)
 *  - "inativo"        -> 404 (quarto desativado; a API não diferencia os casos)
 *  - "offline-teste"  -> erro de rede no POST (como se o tablet estivesse sem internet)
 *  - qualquer outro   -> funciona
 */
import { http, HttpResponse } from 'msw'
import { VERSAO_ID_MOCK, criarQuestionarioMock, criarRespostaEnvioMock } from './fixtures'

const TOKENS_NAO_ENCONTRADOS = ['invalido', 'inativo']

// Erros seguem o formato Problem Details (RFC 9457), igual ao backend real.
function problema(status: number, title: string, detail: string) {
  return HttpResponse.json(
    { type: 'about:blank', title, status, detail },
    { status, headers: { 'Content-Type': 'application/problem+json' } },
  )
}

// O prefixo `*` faz o caminho casar com qualquer origem: no navegador a origem é
// o servidor do Vite; em testes (Node) é a URL absoluta usada no fetch.
export const handlers = [
  http.get('*/api/totem/:token/questionario', ({ params }) => {
    if (TOKENS_NAO_ENCONTRADOS.includes(String(params.token))) {
      return problema(404, 'Não encontrado', 'Quarto não encontrado ou inativo.')
    }
    return HttpResponse.json(criarQuestionarioMock())
  }),

  http.post('*/api/totem/:token/avaliacoes', async ({ params, request }) => {
    const token = String(params.token)

    if (token === 'offline-teste') {
      // Faz o fetch rejeitar com TypeError, como numa queda de rede.
      return HttpResponse.error()
    }
    if (TOKENS_NAO_ENCONTRADOS.includes(token)) {
      return problema(404, 'Não encontrado', 'Quarto não encontrado ou inativo.')
    }

    const corpo = (await request.json().catch(() => null)) as {
      versaoId?: number
      respostas?: unknown[]
    } | null

    if (!corpo || !Array.isArray(corpo.respostas)) {
      return problema(400, 'Requisição inválida', 'Corpo da avaliação inválido.')
    }
    if (corpo.versaoId !== VERSAO_ID_MOCK) {
      return problema(409, 'Conflito', 'O questionário mudou; recarregue para continuar.')
    }

    return HttpResponse.json(criarRespostaEnvioMock(), { status: 201 })
  }),
]
