package br.com.sistemaavaliacao.compartilhado.seguranca;

import java.time.Duration;
import java.time.Instant;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Monta o cookie que carrega o token de sessão do admin.
 *
 * <p>Por que cookie e não localStorage? Com {@code HttpOnly}, o JavaScript da página não
 * consegue ler o token. Se um dia entrar um script malicioso (XSS), ele não rouba a sessão.
 * <ul>
 *   <li>{@code Secure}: só trafega por HTTPS (desligado em dev, que usa http);</li>
 *   <li>{@code SameSite=Strict}: o navegador não envia o cookie em requisições vindas de
 *       outros sites — principal defesa contra CSRF;</li>
 *   <li>{@code Path=/api/admin}: o cookie só vai para as rotas do admin, nunca para o totem.</li>
 * </ul>
 */
@Component
public class CookieDeSessao {

    public static final String NOME = "sessao";
    static final String CAMINHO = "/api/admin";

    private final PropriedadesSeguranca propriedades;

    public CookieDeSessao(PropriedadesSeguranca propriedades) {
        this.propriedades = propriedades;
    }

    public ResponseCookie criar(ServicoDeToken.TokenEmitido token) {
        Duration validade = Duration.between(Instant.now(), token.expiraEm());
        return base(token.valor()).maxAge(validade).build();
    }

    /** Cookie vazio com validade zero: faz o navegador apagar a sessão (logout). */
    public ResponseCookie apagar() {
        return base("").maxAge(Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String valor) {
        return ResponseCookie.from(NOME, valor)
                .httpOnly(true)
                .secure(propriedades.cookieSeguro())
                .sameSite("Strict")
                .path(CAMINHO);
    }
}
