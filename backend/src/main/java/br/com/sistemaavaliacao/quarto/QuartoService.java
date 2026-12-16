package br.com.sistemaavaliacao.quarto;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sistemaavaliacao.quarto.interno.QuartoRepository;

/**
 * API pública do módulo {@code quarto}, usada por {@code questionario} e {@code avaliacao}
 * para descobrir de qual quarto veio uma requisição do totem.
 *
 * <p>Os módulos de fora só enxergam esta classe e {@link QuartoResumo}; a entidade e o
 * repositório ficam em {@code interno}.
 */
@Service
public class QuartoService {

    private final QuartoRepository quartos;

    public QuartoService(QuartoRepository quartos) {
        this.quartos = quartos;
    }

    /** Quarto ativo dono do token, ou vazio se o token não existe ou o quarto foi desativado. */
    @Transactional(readOnly = true)
    public Optional<QuartoResumo> buscarAtivoPorToken(UUID token) {
        return quartos.findByTokenAcessoAndAtivoTrue(token)
                .map(quarto -> new QuartoResumo(quarto.getId(), quarto.getNumero()));
    }
}
