// Executado antes de cada arquivo de teste: adiciona matchers como
// `toBeInTheDocument()` e limpa o DOM entre os testes.
import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

afterEach(() => {
  cleanup()
})
