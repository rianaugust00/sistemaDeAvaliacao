package br.com.sistemaavaliacao.compartilhado.seguranca;

import java.io.IOException;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Proteção extra contra CSRF (docs/api.md, seção 2): requisições do admin que ALTERAM dados
 * precisam do cabeçalho {@code X-Requested-With: XMLHttpRequest}.
 *
 * <p>Por quê? Um formulário HTML de outro site não consegue enviar cabeçalhos personalizados;
 * só JavaScript consegue, e o navegador bloqueia isso entre sites diferentes (CORS).
 * Junto com o cookie SameSite=Strict, fecha a porta para requisições forjadas.
 *
 * <p><b>Conceito — filtro:</b> código que roda antes do controller em toda requisição.
 * {@code OncePerRequestFilter} garante que rode uma única vez por requisição.
 */
class FiltroCabecalhoAjax extends OncePerRequestFilter {

    static final String CABECALHO = "X-Requested-With";
    static final String VALOR = "XMLHttpRequest";
    private static final Set<String> METODOS_SEGUROS = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest requisicao) {
        return !requisicao.getRequestURI().startsWith("/api/admin/")
                || METODOS_SEGUROS.contains(requisicao.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        if (VALOR.equals(requisicao.getHeader(CABECALHO))) {
            cadeia.doFilter(requisicao, resposta);
            return;
        }
        resposta.setStatus(HttpStatus.FORBIDDEN.value());
        resposta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        resposta.setCharacterEncoding("UTF-8");
        resposta.getWriter().write("""
                {"type":"about:blank","title":"Requisição recusada","status":403,\
                "detail":"Cabeçalho X-Requested-With ausente."}""");
    }
}
