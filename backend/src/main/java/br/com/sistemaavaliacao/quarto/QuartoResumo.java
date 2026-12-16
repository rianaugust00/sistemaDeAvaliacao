package br.com.sistemaavaliacao.quarto;

/**
 * Visão de um quarto para os outros módulos (API pública do módulo {@code quarto}).
 * Contém só o necessário: quem responde a avaliação não precisa saber o token, por exemplo.
 */
public record QuartoResumo(Long id, String numero) {
}
