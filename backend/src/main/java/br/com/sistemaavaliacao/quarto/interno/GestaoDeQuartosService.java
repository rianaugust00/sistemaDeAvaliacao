package br.com.sistemaavaliacao.quarto.interno;

import java.util.List;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sistemaavaliacao.compartilhado.erro.ConflitoException;
import br.com.sistemaavaliacao.compartilhado.erro.RecursoNaoEncontradoException;

/**
 * Cadastro de quartos pelo admin (docs/api.md, seção 3).
 *
 * <p><b>Conceito — @Transactional:</b> tudo dentro do método acontece numa única transação.
 * Se der erro no meio, nada é gravado. E, enquanto a transação está aberta, o Hibernate
 * percebe sozinho as mudanças feitas na entidade ("dirty checking") e as salva no final —
 * por isso {@link #atualizar} não precisa chamar {@code save}.
 */
@Service
@EnableConfigurationProperties(PropriedadesUrlPublica.class)
public class GestaoDeQuartosService {

    private final QuartoRepository quartos;

    public GestaoDeQuartosService(QuartoRepository quartos) {
        this.quartos = quartos;
    }

    @Transactional(readOnly = true)
    public List<Quarto> listar() {
        return quartos.findAllByOrderByNumeroAsc();
    }

    @Transactional(readOnly = true)
    public Quarto buscar(Long id) {
        return quartos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto não encontrado."));
    }

    @Transactional
    public Quarto criar(String numero, String descricao) {
        if (quartos.existsByNumero(numero.trim())) {
            throw new ConflitoException("Já existe um quarto com o número " + numero.trim() + ".");
        }
        return quartos.save(new Quarto(numero, descricao));
    }

    @Transactional
    public Quarto atualizar(Long id, String numero, String descricao, boolean ativo) {
        Quarto quarto = buscar(id);
        if (quartos.existsByNumeroAndIdNot(numero.trim(), id)) {
            throw new ConflitoException("Já existe um quarto com o número " + numero.trim() + ".");
        }
        quarto.atualizar(numero, descricao, ativo);
        return quarto;
    }

    @Transactional
    public Quarto gerarNovoToken(Long id) {
        Quarto quarto = buscar(id);
        quarto.gerarNovoToken();
        return quarto;
    }
}
