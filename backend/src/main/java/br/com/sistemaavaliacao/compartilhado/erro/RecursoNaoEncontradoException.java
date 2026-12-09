package br.com.sistemaavaliacao.compartilhado.erro;

/**
 * Lance esta exceção quando algo pedido não existe (ex.: quarto com token inválido).
 * O {@link TratadorGlobalDeErros} a transforma em uma resposta HTTP 404.
 *
 * <p><b>Conceito — RuntimeException:</b> é uma exceção "não verificada": o compilador não
 * obriga a declarar {@code throws}. No Spring isso é o padrão para erros de negócio, porque
 * quem trata é o tratador global, não cada método.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
