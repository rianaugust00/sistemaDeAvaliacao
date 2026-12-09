package br.com.sistemaavaliacao.usuario.web;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.sistemaavaliacao.compartilhado.seguranca.CookieDeSessao;
import br.com.sistemaavaliacao.usuario.interno.AutenticacaoService;
import jakarta.validation.Valid;

/**
 * Login, logout e "quem sou eu" do admin (docs/api.md, seção 2).
 *
 * <p><b>Conceito — @RestController:</b> cada método atende uma rota HTTP e o retorno vira
 * JSON automaticamente. O controller só traduz HTTP ↔ Java; a regra fica no service.
 */
@RestController
@RequestMapping("/api/admin/auth")
class AutenticacaoController {

    private final AutenticacaoService autenticacao;
    private final CookieDeSessao cookieDeSessao;

    AutenticacaoController(AutenticacaoService autenticacao, CookieDeSessao cookieDeSessao) {
        this.autenticacao = autenticacao;
        this.cookieDeSessao = cookieDeSessao;
    }

    /** {@code @Valid} aplica as validações do {@link LoginRequest}; se falhar, vira 400. */
    @PostMapping("/login")
    ResponseEntity<UsuarioResponse> entrar(@Valid @RequestBody LoginRequest pedido) {
        AutenticacaoService.LoginRealizado login = autenticacao.entrar(pedido.email(), pedido.senha());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieDeSessao.criar(login.token()).toString())
                .body(UsuarioResponse.de(login.usuario()));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> sair() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookieDeSessao.apagar().toString())
                .build();
    }

    /**
     * {@code @AuthenticationPrincipal}: o Spring entrega o token já validado de quem chamou.
     * O "subject" do token é o id do usuário.
     */
    @GetMapping("/me")
    UsuarioResponse quemSouEu(@AuthenticationPrincipal Jwt token) {
        return UsuarioResponse.de(autenticacao.buscarAtivo(Long.valueOf(token.getSubject())));
    }
}
