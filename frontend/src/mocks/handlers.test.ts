// @vitest-environment node
// (usamos o ambiente Node para o fetch real do Node; o setup do MSW é local a este arquivo)
import { afterAll, afterEach, beforeAll, describe, expect, it } from 'vitest'
import { VERSAO_ID_MOCK } from './fixtures'
import { servidor } from './servidor'

// Ciclo de vida padrão do MSW nos testes: liga antes de todos, limpa
// overrides entre testes e desliga no fim.
beforeAll(() => servidor.listen({ onUnhandledFrame: 'error' }))
afterEach(() => servidor.resetHandlers())
afterAll(() => servidor.close())

// Em Node o fetch exige URL absoluta; o MSW casa "/api/..." com qualquer origem.
const BASE = 'http://localhost'

function enviar(token: string, corpo: unknown) {
  return fetch(`${BASE}/api/totem/${token}/avaliacoes`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(corpo),
  })
}

describe('mocks do totem', () => {
  it('devolve o questionário completo do seed (17 perguntas)', async () => {
    const res = await fetch(`${BASE}/api/totem/abc123/questionario`)
    expect(res.status).toBe(200)
    const dados = await res.json()

    expect(dados.versaoId).toBe(VERSAO_ID_MOCK)
    expect(dados.quarto.numero).toBe('12')
    expect(dados.secoes).toHaveLength(4)

    const perguntas = dados.secoes.flatMap(
      (s: { perguntas: { tipo: string; codigo: string }[] }) => s.perguntas,
    )
    expect(perguntas).toHaveLength(17)
    expect(perguntas.filter((p: { tipo: string }) => p.tipo === 'ESCALA_5')).toHaveLength(7)
    expect(perguntas.map((p: { codigo: string }) => p.codigo)).toContain('NPS')

    const fidelidade = perguntas.find((p: { codigo: string }) => p.codigo === 'FIDELIDADE')
    expect(fidelidade.tipo).toBe('ESCOLHA_COM_OUTRO')
    expect(fidelidade.opcoes[2].abreTexto).toBe(true)
    expect(dados.recompensa.modalidade).toBe('CUPOM')
  })

  it.each(['invalido', 'inativo'])('token "%s" dá 404 Problem Details', async (token) => {
    const res = await fetch(`${BASE}/api/totem/${token}/questionario`)
    expect(res.status).toBe(404)
    expect(res.headers.get('content-type')).toContain('application/problem+json')
    expect((await res.json()).status).toBe(404)
  })

  it('POST com versão publicada responde 201 com recompensa', async () => {
    const res = await enviar('abc123', {
      versaoId: VERSAO_ID_MOCK,
      origem: 'TABLET',
      respostas: [{ perguntaId: 113, valorNumerico: 9 }],
    })
    expect(res.status).toBe(201)
    const dados = await res.json()
    expect(dados.avaliacaoId).toBe(845)
    expect(dados.recompensa.codigo).toBe('K7P-2QX-9MD')
  })

  it('POST com versaoId diferente dá 409', async () => {
    const res = await enviar('abc123', {
      versaoId: 999,
      origem: 'QRCODE',
      respostas: [],
    })
    expect(res.status).toBe(409)
    expect((await res.json()).status).toBe(409)
  })

  it('POST com token "offline-teste" simula erro de rede', async () => {
    await expect(
      enviar('offline-teste', { versaoId: VERSAO_ID_MOCK, respostas: [] }),
    ).rejects.toThrow()
  })
})
