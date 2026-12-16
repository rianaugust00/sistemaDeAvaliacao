import { QueryClient } from '@tanstack/react-query'

// O QueryClient guarda o "cache de consultas": se duas telas pedem o mesmo dado,
// só uma requisição é feita e o resultado é reaproveitado.
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000, // por 30 s o dado em cache é considerado "fresco"
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
})
