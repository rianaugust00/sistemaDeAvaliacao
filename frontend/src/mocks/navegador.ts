/**
 * MSW no navegador (desenvolvimento).
 *
 * Um Service Worker é um script que o navegador executa em segundo plano e que
 * consegue interceptar as requisições da página. O MSW registra o arquivo
 * `public/mockServiceWorker.js` (gerado por `npx msw init public/`) para isso.
 * Assim a aba "Rede" do DevTools mostra as chamadas normalmente.
 */
import { setupWorker } from 'msw/browser'
import { handlers } from './handlers'

export const worker = setupWorker(...handlers)
