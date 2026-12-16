package br.com.sistemaavaliacao.quarto.interno;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QuartoRepository extends JpaRepository<Quarto, Long> {

    Optional<Quarto> findByTokenAcessoAndAtivoTrue(UUID tokenAcesso);

    boolean existsByNumero(String numero);

    /** Mesmo número em OUTRO quarto (usado ao editar). */
    boolean existsByNumeroAndIdNot(String numero, Long id);

    List<Quarto> findAllByOrderByNumeroAsc();
}
