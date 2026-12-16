package br.com.sistemaavaliacao.usuario.interno;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso ao banco para {@link Usuario}.
 *
 * <p><b>Conceito — Spring Data:</b> basta declarar a interface. O Spring cria a implementação
 * em tempo de execução, já com {@code save}, {@code findById}, {@code count} etc.
 * Métodos como {@code findByEmail} viram SQL a partir do próprio nome do método.
 *
 * <p><b>Conceito — Optional:</b> deixa explícito que o resultado pode não existir,
 * evitando o famoso {@code NullPointerException}.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
}
