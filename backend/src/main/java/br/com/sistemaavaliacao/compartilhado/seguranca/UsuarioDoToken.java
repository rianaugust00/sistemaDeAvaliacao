package br.com.sistemaavaliacao.compartilhado.seguranca;

/**
 * Dados do usuário gravados dentro do token de sessão.
 *
 * <p>Fica em {@code compartilhado} (e não em {@code usuario}) porque a segurança é usada por
 * todos os módulos e não pode depender de um módulo de negócio.
 *
 * @param papel "ADMIN" ou "GERENTE"
 */
public record UsuarioDoToken(Long id, String nome, String email, String papel) {
}
