package br.com.sistemaavaliacao.usuario.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.com.sistemaavaliacao.compartilhado.erro.TratadorGlobalDeErros;
import br.com.sistemaavaliacao.compartilhado.seguranca.ConfiguracaoSeguranca;
import br.com.sistemaavaliacao.compartilhado.seguranca.CookieDeSessao;
import br.com.sistemaavaliacao.compartilhado.seguranca.ServicoDeToken;
import br.com.sistemaavaliacao.compartilhado.seguranca.UsuarioDoToken;
import br.com.sistemaavaliacao.usuario.Papel;
import br.com.sistemaavaliacao.usuario.interno.AutenticacaoService;
import br.com.sistemaavaliacao.usuario.interno.Usuario;
import br.com.sistemaavaliacao.usuario.interno.UsuarioRepository;
import jakarta.servlet.http.Cookie;

/**
 * Login, logout, /me e regras de acesso por papel (critérios de aceite da T-11).
 *
 * <p><b>Conceito — @MockitoBean:</b> troca o {@link UsuarioRepository} real por um "dublê"
 * controlado pelo teste. Assim testamos controller + service + segurança sem banco de dados.
 */
@WebMvcTest(AutenticacaoController.class)
@Import({ ConfiguracaoSeguranca.class, ServicoDeToken.class, CookieDeSessao.class,
        TratadorGlobalDeErros.class, AutenticacaoService.class })
class AutenticacaoControllerTest {

    private static final String SENHA = "senha-super-secreta";

    @Autowired
    MockMvc mvc;

    @Autowired
    PasswordEncoder codificadorDeSenha;

    @Autowired
    ServicoDeToken servicoDeToken;

    @MockitoBean
    UsuarioRepository usuarios;

    Usuario ana;

    @BeforeEach
    void prepararUsuario() {
        ana = new Usuario("Ana", "ana@motel.com", codificadorDeSenha.encode(SENHA), Papel.ADMIN);
        ReflectionTestUtils.setField(ana, "id", 1L); // o id normalmente viria do banco
        given(usuarios.findByEmail(anyString())).willReturn(Optional.empty());
        given(usuarios.findByEmail("ana@motel.com")).willReturn(Optional.of(ana));
        given(usuarios.findById(1L)).willReturn(Optional.of(ana));
    }

    @Test
    void loginValidoDevolveUsuarioECookieSeguro() throws Exception {
        var resultado = mvc.perform(login("ANA@Motel.com", SENHA)) // maiúsculas não importam
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.papel").value("ADMIN"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist())
                .andReturn();

        String cookie = resultado.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertThat(cookie).startsWith("sessao=").contains("HttpOnly", "SameSite=Strict", "Path=/api/admin");
    }

    @Test
    void senhaErradaEEmailInexistenteDevolvemAMesmaResposta401() throws Exception {
        mvc.perform(login("ana@motel.com", "errada"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos."));

        mvc.perform(login("ninguem@motel.com", SENHA))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos."));
    }

    @Test
    void usuarioInativoNaoEntra() throws Exception {
        ReflectionTestUtils.setField(ana, "ativo", false);

        mvc.perform(login("ana@motel.com", SENHA)).andExpect(status().isUnauthorized());
    }

    @Test
    void emailMalFormadoDevolve400() throws Exception {
        mvc.perform(login("nao-e-email", SENHA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("email"));
    }

    @Test
    void requisicaoQueAlteraDadosSemCabecalhoAjaxDevolve403() throws Exception {
        mvc.perform(post("/api/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoLogin("ana@motel.com", SENHA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void meComSessaoValidaDevolveOUsuario() throws Exception {
        mvc.perform(get("/api/admin/auth/me").cookie(sessaoDe(1L, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@motel.com"));
    }

    @Test
    void meSemSessaoDevolve401() throws Exception {
        mvc.perform(get("/api/admin/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenAdulteradoDevolve401() throws Exception {
        Cookie original = sessaoDe(1L, "ADMIN");
        Cookie adulterado = new Cookie(CookieDeSessao.NOME, original.getValue() + "x");

        mvc.perform(get("/api/admin/auth/me").cookie(adulterado)).andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioDesativadoDepoisDoLoginPerdeOAcesso() throws Exception {
        Cookie sessao = sessaoDe(1L, "ADMIN");
        ReflectionTestUtils.setField(ana, "ativo", false);

        mvc.perform(get("/api/admin/auth/me").cookie(sessao)).andExpect(status().isUnauthorized());
    }

    @Test
    void gerenteNaoAcessaGestaoDeUsuarios() throws Exception {
        mvc.perform(get("/api/admin/usuarios").cookie(sessaoDe(2L, "GERENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPassaPelaSegurancaDaGestaoDeUsuarios() throws Exception {
        // A rota ainda não existe (T-35): 404 prova que a segurança deixou passar.
        mvc.perform(get("/api/admin/usuarios").cookie(sessaoDe(1L, "ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void logoutApagaOCookie() throws Exception {
        var resultado = mvc.perform(post("/api/admin/auth/logout").header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isNoContent())
                .andReturn();

        assertThat(resultado.getResponse().getHeader(HttpHeaders.SET_COOKIE)).contains("sessao=", "Max-Age=0");
    }

    @Test
    void cookieVencidoOuInvalidoNaoAtrapalhaOTotem() throws Exception {
        // O totem é público: um cookie ruim não pode gerar 401 ali (404 = rota ainda não existe).
        mvc.perform(get("/api/totem/qualquer").cookie(new Cookie(CookieDeSessao.NOME, "lixo")))
                .andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder login(String email, String senha) {
        return post("/api/admin/auth/login")
                .header("X-Requested-With", "XMLHttpRequest")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpoLogin(email, senha));
    }

    private static String corpoLogin(String email, String senha) {
        return "{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}";
    }

    private Cookie sessaoDe(Long id, String papel) {
        String token = servicoDeToken.gerar(new UsuarioDoToken(id, "Teste", "teste@motel.com", papel)).valor();
        return new Cookie(CookieDeSessao.NOME, token);
    }
}
