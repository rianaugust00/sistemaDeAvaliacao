package br.com.sistemaavaliacao.compartilhado.erro;

import java.util.List;

/**
 * Lance esta exceção quando os dados estão bem formados, mas violam uma regra de negócio
 * que só o serviço consegue checar (ex.: nota 7 numa pergunta ESCALA_5). Vira HTTP 400,
 * no mesmo formato dos erros de validação.
 *
 * @param erros lista de campos com problema (pode ser vazia)
 */
public class RegraDeNegocioException extends RuntimeException {

    private final List<ErroDeCampo> erros;

    public RegraDeNegocioException(String mensagem, List<ErroDeCampo> erros) {
        super(mensagem);
        this.erros = List.copyOf(erros);
    }

    public RegraDeNegocioException(String mensagem) {
        this(mensagem, List.of());
    }

    public List<ErroDeCampo> getErros() {
        return erros;
    }
}
