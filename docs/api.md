# Contrato da API

> **Fonte da verdade** entre backend e frontend. Mudanças aqui passam pelo orquestrador **antes** do código (ver `AGENTS.md`).
> O backend publica o OpenAPI em `/v3/api-docs` (Swagger UI em `/swagger-ui.html`, só em dev); o frontend gera os tipos com `npm run gen:api`.

## Convenções

- Base: `/api`. JSON em `camelCase`. Datas em ISO-8601 UTC (`2026-12-09T22:15:00Z`).
- Filtros de período: `de` e `ate` em `YYYY-MM-DD`, interpretados no fuso `America/Sao_Paulo`; `ate` é **inclusivo** (o backend converte para `< ate + 1 dia`). Padrão: últimos 30 dias.
- Paginação: `?pagina=0&tamanho=20` → resposta:
  ```json
  { "itens": [], "pagina": 0, "tamanho": 20, "totalItens": 134, "totalPaginas": 7 }
  ```
- Erros: **Problem Details (RFC 9457)**, `Content-Type: application/problem+json`:
  ```json
  {
    "type": "about:blank",
    "title": "Dados inválidos",
    "status": 400,
    "detail": "Uma ou mais respostas são inválidas.",
    "erros": [ { "campo": "respostas[3].valorNumerico", "mensagem": "deve estar entre 1 e 5" } ]
  }
  ```

| Status | Uso |
|---|---|
| 200 / 201 / 204 | Sucesso / criado / sem corpo |
| 400 | Validação |
| 401 | Não autenticado |
| 403 | Sem permissão (papel) |
| 404 | Não encontrado (inclui token de quarto inválido ou quarto inativo) |
| 409 | Conflito (ex.: número de quarto repetido, rascunho já existe, cupom já resgatado) |

---

## 1. Totem (público)

### `GET /api/totem/{token}/questionario`
Retorna o quarto e a versão publicada do questionário.

```json
{
  "quarto": { "numero": "12" },
  "versaoId": 3,
  "secoes": [
    {
      "id": 10, "titulo": "Avalie nossos serviços", "descricao": null, "ordem": 1,
      "perguntas": [
        { "id": 101, "codigo": "TV", "texto": "TV", "tipo": "ESCALA_5",
          "obrigatoria": false, "permiteNaoUtilizei": true, "ordem": 5, "opcoes": [] }
      ]
    },
    {
      "id": 11, "titulo": "Gostaríamos de conhecer um pouco mais sobre você", "ordem": 2,
      "perguntas": [
        { "id": 109, "codigo": "FIDELIDADE", "texto": "Frequenta sempre o Recanto Motel?",
          "tipo": "ESCOLHA_COM_OUTRO", "obrigatoria": false, "permiteNaoUtilizei": false, "ordem": 2,
          "opcoes": [
            { "id": 501, "rotulo": "Sim", "abreTexto": false, "ordem": 1 },
            { "id": 502, "rotulo": "Não", "abreTexto": false, "ordem": 2 },
            { "id": 503, "rotulo": "Outros motéis — quais?", "abreTexto": true, "ordem": 3 }
          ] }
      ]
    }
  ],
  "recompensa": { "modalidade": "CUPOM", "descricao": "10% de desconto na próxima visita" }
}
```
`recompensa` é `null` quando a modalidade é `NENHUMA` (a tela de boas-vindas pode anunciar a recompensa).

### `POST /api/totem/{token}/avaliacoes`

```json
{
  "versaoId": 3,
  "origem": "TABLET",
  "respostas": [
    { "perguntaId": 101, "naoUtilizado": true },
    { "perguntaId": 102, "valorNumerico": 5 },
    { "perguntaId": 109, "opcaoId": 503, "texto": "Motel X" },
    { "perguntaId": 113, "valorNumerico": 9 },
    { "perguntaId": 114, "texto": "Poderia ter mais opções de bebida." }
  ],
  "contato": { "nome": "Ana", "email": "ana@exemplo.com", "consentimento": true }
}
```

- `origem`: `TABLET` | `QRCODE`.
- `contato` é opcional; se enviado com `consentimento: false`, é ignorado.
- `versaoId` diferente da publicada → `409` (o questionário mudou; o totem recarrega).

**201**
```json
{
  "avaliacaoId": 845,
  "recompensa": {
    "modalidade": "CUPOM",
    "codigo": "K7P-2QX-9MD",
    "descricao": "10% de desconto na próxima visita",
    "validaAte": "2027-01-08T02:59:59Z"
  }
}
```
`recompensa` é `null` quando a modalidade é `NENHUMA`.

---

## 2. Autenticação (admin)

| Método | Rota | Corpo / resposta |
|---|---|---|
| `POST` | `/api/admin/auth/login` | `{ "email", "senha" }` → `200` + cookie `sessao` (HttpOnly) + `Usuario` |
| `POST` | `/api/admin/auth/logout` | `204`, apaga o cookie |
| `GET` | `/api/admin/auth/me` | `200 Usuario` ou `401` |

`Usuario`: `{ "id", "nome", "email", "papel": "ADMIN" | "GERENTE" }`

O cookie `sessao` tem `HttpOnly`, `SameSite=Strict` e `Path=/api/admin` (o totem nunca o recebe); em produção também `Secure`. O login e o logout ignoram um cookie vencido.
Em desenvolvimento, o frontend chama a API pelo **proxy do Vite** (`/api` → `http://localhost:8080`), ficando na mesma origem; assim não é preciso CORS.

Todas as rotas abaixo exigem o cookie. Requisições que alteram dados exigem o header `X-Requested-With: XMLHttpRequest` (proteção simples contra CSRF junto com `SameSite=Strict`).

---

## 3. Quartos

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/admin/quartos` | Lista todos (`Quarto[]`) |
| `POST` | `/api/admin/quartos` | `{ "numero", "descricao" }` → `201 Quarto` |
| `PUT` | `/api/admin/quartos/{id}` | `{ "numero", "descricao", "ativo" }` → `200 Quarto` |
| `POST` | `/api/admin/quartos/{id}/novo-token` | Gera novo token (invalida QR antigo) → `200 Quarto` |
| `GET` | `/api/admin/quartos/{id}/qrcode?formato=png\|svg` | Imagem do QR de `/q/{token}` |

`Quarto`: `{ "id", "numero", "descricao", "ativo", "token", "urlTablet", "urlQrcode" }`

---

## 4. Questionário

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/admin/questionario/versoes` | `[{ "id", "numero", "status", "publicadaEm", "totalAvaliacoes" }]` |
| `GET` | `/api/admin/questionario/versoes/{id}` | Versão completa (mesmo formato de `secoes` do totem) |
| `POST` | `/api/admin/questionario/rascunho` | Cria rascunho copiando a publicada → `201 Versao`; `409` se já existir |
| `PUT` | `/api/admin/questionario/rascunho` | Substitui o conteúdo do rascunho (corpo = `{ "secoes": [...] }`, ids de perguntas/opções omitidos para novos itens) → `200 Versao` |
| `DELETE` | `/api/admin/questionario/rascunho` | Descarta o rascunho → `204` |
| `POST` | `/api/admin/questionario/rascunho/publicar` | Publica; a anterior vira `ARQUIVADA` → `200 Versao` |

Regras: `codigo` é obrigatório, em maiúsculas (`[A-Z0-9_]+`), único na versão; ao manter o mesmo `codigo` o painel trata como a mesma pergunta ao longo do tempo. O backend sugere `codigo` a partir do texto para perguntas novas.

---

## 5. Avaliações

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/admin/avaliacoes` | Lista paginada. Filtros: `de`, `ate`, `quartoId`, `apenasAlertas`, `comSugestao`, `origem` |
| `GET` | `/api/admin/avaliacoes/{id}` | Detalhe com todas as respostas e contato (se houver) |
| `DELETE` | `/api/admin/avaliacoes/{id}/contato` | Apaga nome/e-mail (LGPD) → `204` |

Item da lista:
```json
{ "id": 845, "quarto": "12", "respondidaEm": "2026-12-09T22:15:00Z", "origem": "TABLET",
  "notaNps": 9, "mediaItens": 4.6, "alerta": false, "temSugestao": true, "temContato": true }
```

Detalhe:
```json
{
  "id": 845, "quarto": "12", "respondidaEm": "…", "origem": "TABLET", "versao": 3,
  "notaNps": 9, "alerta": false,
  "respostas": [
    { "codigo": "LIMPEZA", "pergunta": "Limpeza", "tipo": "ESCALA_5", "valor": "Excelente", "valorNumerico": 5 },
    { "codigo": "TV", "pergunta": "TV", "tipo": "ESCALA_5", "valor": "Não utilizei", "valorNumerico": null },
    { "codigo": "FIDELIDADE", "pergunta": "Frequenta sempre…?", "tipo": "ESCOLHA_COM_OUTRO", "valor": "Outros motéis — quais?", "texto": "Motel X" }
  ],
  "contato": { "nome": "Ana", "email": "ana@exemplo.com", "consentidoEm": "…" },
  "recompensa": { "codigo": "K7P-2QX-9MD", "resgatadaEm": null }
}
```

---

## 6. Painel

Todas aceitam `de`, `ate` e, quando fizer sentido, `quartoId`.

| Rota | Resposta |
|---|---|
| `GET /api/admin/painel/resumo` | `{ "totalAvaliacoes", "nps", "promotores", "neutros", "detratores", "mediaGeral", "totalAlertas", "comparativoPeriodoAnterior": { "totalAvaliacoes", "nps", "mediaGeral" } }` |
| `GET /api/admin/painel/tendencia?granularidade=DIA\|SEMANA\|MES` | `[{ "periodo": "2026-12-01", "total", "nps", "mediaGeral" }]` |
| `GET /api/admin/painel/itens` | `[{ "codigo", "texto", "media", "percentualExcelenteBom", "totalRespostas", "naoUtilizou", "distribuicao": { "5": 40, "4": 12, "3": 3, "2": 1, "1": 0 } }]` ordenado da pior para a melhor média |
| `GET /api/admin/painel/mapa-quartos` | `{ "itens": ["ATENDIMENTO", …], "quartos": [{ "numero": "12", "totalAvaliacoes", "medias": { "AR": 2.1, … } }] }` |
| `GET /api/admin/painel/dias-semana` | `[{ "diaSemana": 1, "turno": "MADRUGADA\|MANHA\|TARDE\|NOITE", "total", "mediaGeral", "nps" }]` |
| `GET /api/admin/painel/perfil` | `[{ "codigo", "texto", "opcoes": [{ "rotulo", "total", "percentual" }] }]` para todas as perguntas `ESCOLHA_*` |
| `GET /api/admin/painel/concorrentes` | `[{ "nome": "Motel X", "mencoes": 7 }]` (textos de opções "outro", normalizados: minúsculas, sem acentos e espaços extras) |
| `GET /api/admin/painel/satisfacao-por-perfil?codigo=RELACIONAMENTO` | `[{ "rotulo": "Casados", "total", "nps", "mediaGeral" }]` |
| `GET /api/admin/painel/sugestoes` | Paginada: `{ "avaliacaoId", "quarto", "respondidaEm", "texto", "notaNps", "alerta" }` |
| `GET /api/admin/painel/volume` | `[{ "quarto": "12", "total" }]` |

Turnos: madrugada 0–6h, manhã 6–12h, tarde 12–18h, noite 18–24h (horário de Brasília).

### Exportação
`GET /api/admin/exportacao?formato=XLSX|PDF&de&ate&quartoId`
- **XLSX** (Apache POI): aba "Avaliações" (uma linha por avaliação, uma coluna por `codigo`) e aba "Resumo" (indicadores). Contato só é exportado para o papel `ADMIN`.
- **PDF** (OpenPDF): relatório com resumo, itens, NPS e sugestões do período.

---

## 7. Recompensa

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/admin/recompensa/config` | `{ "modalidade", "descricao", "validadeDias", "regulamento", "atualizadoEm" }` |
| `PUT` | `/api/admin/recompensa/config` | Mesmo corpo. `SORTEIO` exige `regulamento`; `CUPOM` exige `descricao` e `validadeDias` |
| `GET` | `/api/admin/recompensas` | Paginada; filtros `de`, `ate`, `modalidade`, `resgatada` |
| `GET` | `/api/admin/recompensas/{codigo}` | Consulta um código (para conferir na recepção) |
| `POST` | `/api/admin/recompensas/{codigo}/resgatar` | Marca como resgatada → `200`; `409` se já resgatada ou vencida |

Código: 9 caracteres alfanuméricos sem ambíguos (sem `0 O 1 I L`), exibido como `XXX-XXX-XXX`, gerado com `SecureRandom`.

---

## 8. Usuários (somente `ADMIN`)

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/admin/usuarios` | Lista |
| `POST` | `/api/admin/usuarios` | `{ "nome", "email", "senha", "papel" }` → `201` |
| `PUT` | `/api/admin/usuarios/{id}` | `{ "nome", "papel", "ativo" }` |
| `PUT` | `/api/admin/usuarios/{id}/senha` | `{ "senha" }` → `204` |

Senha: mínimo 10 caracteres. Um admin não pode desativar a si mesmo.
