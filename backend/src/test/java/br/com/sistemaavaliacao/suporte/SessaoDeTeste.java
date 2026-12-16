package br.com.sistemaavaliacao.suporte;

import br.com.sistemaavaliacao.compartilhado.seguranca.CookieDeSessao;
import br.com.sistemaavaliacao.compartilhado.seguranca.ServicoDeToken;
import br.com.sistemaavaliacao.compartilhado.seguranca.UsuarioDoToken;
import jakarta.servlet.http.Cookie;

/**
 * Ajuda os testes de controller a simular um admin logado: gera um token real e o
 * coloca no cookie "sessao", exatamente como o navegador faria.
 */
public final class SessaoDeTeste {

    /** Cabeçalho exigido em requisições que alteram dados (FiltroCabecalhoAjax). */
    public static final String AJAX = "X-Requested-With";
    public static final String AJAX_VALOR = "XMLHttpRequest";

    private SessaoDeTeste() {
    }

    public static Cookie admin(ServicoDeToken servicoDeToken) {
        return comPapel(servicoDeToken, "ADMIN");
    }

    public static Cookie gerente(ServicoDeToken servicoDeToken) {
        return comPapel(servicoDeToken, "GERENTE");
    }

    private static Cookie comPapel(ServicoDeToken servicoDeToken, String papel) {
        String token = servicoDeToken.gerar(new UsuarioDoToken(99L, "Teste", "teste@motel.com", papel)).valor();
        return new Cookie(CookieDeSessao.NOME, token);
    }
}
