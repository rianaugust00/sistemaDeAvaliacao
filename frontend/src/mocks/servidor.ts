/**
 * MSW em Node (testes Vitest com jsdom).
 *
 * Em Node não existe Service Worker (isso é coisa de navegador). Aqui o MSW
 * intercepta o `fetch` diretamente dentro do processo de teste.
 * Uso típico: `servidor.listen()` no beforeAll e `servidor.close()` no afterAll.
 */
import { setupServer } from 'msw/node'
import { handlers } from './handlers'

export const servidor = setupServer(...handlers)
