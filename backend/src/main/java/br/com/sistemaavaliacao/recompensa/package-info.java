/**
 * Módulo <b>recompensa</b> — Configuração da recompensa (nenhuma, cupom ou sorteio), emissão e resgate de códigos.
 *
 * <p>Implementado em: T-14 (docs/roadmap.md).
 * <br>Pode depender de: compartilhado (docs/arquitetura.md, seção 2).
 *
 * <p><b>Conceito — API pública x interno:</b> classes no pacote raiz do módulo
 * (ex.: um {@code *Service}) podem ser usadas por outros módulos. Classes em
 * {@code recompensa.interno} são privadas do módulo: se outro módulo usá-las, o teste
 * {@code ModularityTests} falha.
 */
package br.com.sistemaavaliacao.recompensa;
