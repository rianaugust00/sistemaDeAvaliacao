/**
 * Módulo <b>painel</b> — Consultas agregadas do dashboard (somente leitura) e exportação XLSX/PDF.
 *
 * <p>Implementado em: T-40 e T-42 (docs/roadmap.md).
 * <br>Pode depender de: compartilhado, avaliacao, questionario, quarto (docs/arquitetura.md, seção 2).
 *
 * <p><b>Conceito — API pública x interno:</b> classes no pacote raiz do módulo
 * (ex.: um {@code *Service}) podem ser usadas por outros módulos. Classes em
 * {@code painel.interno} são privadas do módulo: se outro módulo usá-las, o teste
 * {@code ModularityTests} falha.
 */
package br.com.sistemaavaliacao.painel;
