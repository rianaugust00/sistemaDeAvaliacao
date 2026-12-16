/**
 * Módulo <b>avaliacao</b> — Recebe as respostas do totem, aplica as regras de validação e guarda os dados de contato (LGPD).
 *
 * <p>Implementado em: T-15 e T-17 (docs/roadmap.md).
 * <br>Pode depender de: compartilhado, questionario, quarto, recompensa (docs/arquitetura.md, seção 2).
 *
 * <p><b>Conceito — API pública x interno:</b> classes no pacote raiz do módulo
 * (ex.: um {@code *Service}) podem ser usadas por outros módulos. Classes em
 * {@code avaliacao.interno} são privadas do módulo: se outro módulo usá-las, o teste
 * {@code ModularityTests} falha.
 */
package br.com.sistemaavaliacao.avaliacao;
