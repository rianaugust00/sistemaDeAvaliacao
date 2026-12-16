package br.com.sistemaavaliacao.compartilhado.erro;

/**
 * Lance esta exceção quando a operação conflita com o estado atual
 * (ex.: número de quarto repetido, cupom já resgatado). Vira HTTP 409.
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
