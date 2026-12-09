import { afterEach, describe, expect, it, vi } from 'vitest'
import { ErroApi, requisicao } from './cliente'

// `vi.stubGlobal` troca o fetch real por um falso: o teste não depende de rede.
function simularFetch(resposta: Response) {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(resposta))
}

describe('requisicao', () => {
  afterEach(() => vi.unstubAllGlobals())

  it('devolve o JSON quando a resposta é 200', async () => {
    simularFetch(Response.json({ ok: true }))
    await expect(requisicao('/api/teste')).resolves.toEqual({ ok: true })
  })

  it('devolve undefined em 204 (sem corpo)', async () => {
    simularFetch(new Response(null, { status: 204 }))
    await expect(requisicao('/api/teste')).resolves.toBeUndefined()
  })

  it('lança ErroApi com o Problem Details do backend', async () => {
    simularFetch(
      Response.json(
        { title: 'Dados inválidos', status: 400, detail: 'Algo está errado' },
        { status: 400 },
      ),
    )
    const erro = await requisicao('/api/teste').catch((e: unknown) => e)
    expect(erro).toBeInstanceOf(ErroApi)
    expect((erro as ErroApi).status).toBe(400)
    expect((erro as ErroApi).message).toBe('Algo está errado')
  })

  it('lança ErroApi mesmo quando o corpo do erro não é JSON', async () => {
    simularFetch(new Response('Bad Gateway', { status: 502 }))
    const erro = await requisicao('/api/teste').catch((e: unknown) => e)
    expect((erro as ErroApi).status).toBe(502)
    expect((erro as ErroApi).problema).toBeNull()
  })
})
