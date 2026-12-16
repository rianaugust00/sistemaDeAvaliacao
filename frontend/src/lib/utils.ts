import { clsx, type ClassValue } from 'clsx'
import { twMerge } from 'tailwind-merge'

// `cn` junta classes CSS condicionais (clsx) e resolve conflitos do Tailwind
// (twMerge): cn('px-2', 'px-4') resulta em apenas 'px-4'.
export function cn(...entradas: ClassValue[]) {
  return twMerge(clsx(entradas))
}
