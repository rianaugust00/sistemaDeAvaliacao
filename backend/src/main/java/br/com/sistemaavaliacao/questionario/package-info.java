/**
 * Módulo <b>questionario</b> — Questionário editável e versionado: versões, seções, perguntas e opções.
 *
 * <p>Implementado em: T-13 e T-16 (docs/roadmap.md).
 * <br>Pode depender de: compartilhado, quarto (docs/arquitetura.md, seção 2).
 *
 * <p><b>Conceito — API pública x interno:</b> classes no pacote raiz do módulo
 * (ex.: um {@code *Service}) podem ser usadas por outros módulos. Classes em
 * {@code questionario.interno} são privadas do módulo: se outro módulo usá-las, o teste
 * {@code ModularityTests} falha.
 */
package br.com.sistemaavaliacao.questionario;
