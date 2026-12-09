package br.com.sistemaavaliacao.compartilhado.erro;

/**
 * Um erro de validação ligado a um campo do corpo da requisição.
 * Ex.: {@code new ErroDeCampo("respostas[3].valorNumerico", "deve estar entre 1 e 5")}.
 *
 * <p><b>Conceito — record:</b> um {@code record} é uma classe imutável só de dados.
 * O Java gera sozinho construtor, getters ({@code campo()}, {@code mensagem()}),
 * {@code equals}, {@code hashCode} e {@code toString}. É o formato ideal para DTOs.
 */
public record ErroDeCampo(String campo, String mensagem) {
}
