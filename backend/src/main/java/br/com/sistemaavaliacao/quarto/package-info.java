/**
 * Módulo <b>quarto</b> — Quartos do motel, token de acesso do tablet/QR code e geração do QR code.
 *
 * <p>Implementado em: T-12 (docs/roadmap.md).
 * <br>Pode depender de: compartilhado (docs/arquitetura.md, seção 2).
 *
 * <p><b>Conceito — API pública x interno:</b> classes no pacote raiz do módulo
 * (ex.: um {@code *Service}) podem ser usadas por outros módulos. Classes em
 * {@code quarto.interno} são privadas do módulo: se outro módulo usá-las, o teste
 * {@code ModularityTests} falha.
 */
package br.com.sistemaavaliacao.quarto;
