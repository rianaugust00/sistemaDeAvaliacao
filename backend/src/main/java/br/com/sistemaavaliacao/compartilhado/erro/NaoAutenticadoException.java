package br.com.sistemaavaliacao.compartilhado.erro;

/**
 * Credenciais inválidas ou sessão ausente/expirada. Vira HTTP 401.
 *
 * <p>No login usamos sempre a MESMA mensagem para "e-mail não existe" e "senha errada":
 * assim um atacante não consegue descobrir quais e-mails estão cadastrados.
 */
public class NaoAutenticadoException extends RuntimeException {

    public NaoAutenticadoException(String mensagem) {
        super(mensagem);
    }
}
