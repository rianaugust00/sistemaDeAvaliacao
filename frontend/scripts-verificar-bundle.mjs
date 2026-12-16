// Verifica o critério de aceite da T-03: o bundle do totem não inclui o admin.
// Uso: npm run build && npm run verifica:bundle
// Percorre os imports estáticos a partir de PaginaTotem-*.js e falha se algum
// arquivo alcançado for do admin.
import { readdirSync, readFileSync } from 'node:fs'

const pasta = 'dist/assets'
const arquivos = readdirSync(pasta).filter((f) => f.endsWith('.js'))
const entrada = arquivos.find((f) => f.startsWith('PaginaTotem-'))
if (!entrada) throw new Error('Chunk do totem não encontrado em dist/assets')

const visitados = new Set()
const fila = [entrada]
while (fila.length) {
  const atual = fila.pop()
  if (visitados.has(atual)) continue
  visitados.add(atual)
  const codigo = readFileSync(`${pasta}/${atual}`, 'utf8')
  // Imports estáticos (from"./x.js"); os dinâmicos (import("./x.js")) não são carregados junto.
  for (const m of codigo.matchAll(/from\s*["']\.\/([^"']+\.js)["']/g)) fila.push(m[1])
}

const intrusos = [...visitados].filter((f) =>
  /^(Pagina(Painel|Avaliacoes|Questionario|Quartos|Recompensa|Usuarios|Login)|LayoutAdmin)-/.test(
    f,
  ),
)
console.log('Chunks carregados pelo totem:', [...visitados].join(', '))
if (intrusos.length) {
  console.error('FALHA: código do admin no bundle do totem:', intrusos.join(', '))
  process.exit(1)
}
console.log('OK: o totem não carrega código do admin.')
