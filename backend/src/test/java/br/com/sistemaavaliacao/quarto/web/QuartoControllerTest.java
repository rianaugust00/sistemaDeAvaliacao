package br.com.sistemaavaliacao.quarto.web;

import static br.com.sistemaavaliacao.suporte.SessaoDeTeste.AJAX;
import static br.com.sistemaavaliacao.suporte.SessaoDeTeste.AJAX_VALOR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import br.com.sistemaavaliacao.compartilhado.erro.TratadorGlobalDeErros;
import br.com.sistemaavaliacao.compartilhado.seguranca.ConfiguracaoSeguranca;
import br.com.sistemaavaliacao.compartilhado.seguranca.CookieDeSessao;
import br.com.sistemaavaliacao.compartilhado.seguranca.ServicoDeToken;
import br.com.sistemaavaliacao.quarto.interno.GeradorDeQrCode;
import br.com.sistemaavaliacao.quarto.interno.GestaoDeQuartosService;
import br.com.sistemaavaliacao.quarto.interno.Quarto;
import br.com.sistemaavaliacao.quarto.interno.QuartoRepository;
import br.com.sistemaavaliacao.suporte.SessaoDeTeste;
import jakarta.servlet.http.Cookie;

/** Endpoints de quartos (docs/api.md, seção 3) — critérios de aceite da T-12. */
@WebMvcTest(value = QuartoController.class, properties = "app.url-publica=https://avaliacao.exemplo.com/")
@Import({ ConfiguracaoSeguranca.class, ServicoDeToken.class, CookieDeSessao.class, TratadorGlobalDeErros.class,
        GestaoDeQuartosService.class, GeradorDeQrCode.class })
class QuartoControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ServicoDeToken servicoDeToken;

    @MockitoBean
    QuartoRepository quartos;

    Cookie sessao;
    Quarto quarto12;

    @BeforeEach
    void preparar() {
        sessao = SessaoDeTeste.gerente(servicoDeToken);
        quarto12 = comId(new Quarto("12", "Suíte com hidro"), 7L);
        given(quartos.findById(7L)).willReturn(Optional.of(quarto12));
        // save(...) devolve o próprio objeto, já com id, como o banco faria
        given(quartos.save(any(Quarto.class))).willAnswer(chamada -> comId(chamada.getArgument(0), 8L));
    }

    @Test
    void listaComUrlsDoTabletEDoQrcode() throws Exception {
        given(quartos.findAllByOrderByNumeroAsc()).willReturn(List.of(quarto12));
        UUID token = quarto12.getTokenAcesso();

        mvc.perform(get("/api/admin/quartos").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value("12"))
                .andExpect(jsonPath("$[0].ativo").value(true))
                .andExpect(jsonPath("$[0].token").value(token.toString()))
                .andExpect(jsonPath("$[0].urlTablet").value("https://avaliacao.exemplo.com/t/" + token))
                .andExpect(jsonPath("$[0].urlQrcode").value("https://avaliacao.exemplo.com/q/" + token));
    }

    @Test
    void criaQuartoE201ComLocation() throws Exception {
        mvc.perform(post("/api/admin/quartos").cookie(sessao).header(AJAX, AJAX_VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\" 15 \",\"descricao\":\"Standard\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/admin/quartos/8"))
                .andExpect(jsonPath("$.numero").value("15"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void numeroRepetidoDevolve409() throws Exception {
        given(quartos.existsByNumero("12")).willReturn(true);

        mvc.perform(post("/api/admin/quartos").cookie(sessao).header(AJAX, AJAX_VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"12\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void numeroVazioOuLongoDevolve400() throws Exception {
        mvc.perform(post("/api/admin/quartos").cookie(sessao).header(AJAX, AJAX_VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"12345678901\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("numero"));
    }

    @Test
    void atualizaEDesativa() throws Exception {
        mvc.perform(put("/api/admin/quartos/7").cookie(sessao).header(AJAX, AJAX_VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"12A\",\"descricao\":null,\"ativo\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("12A"))
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void editarParaNumeroDeOutroQuartoDevolve409() throws Exception {
        given(quartos.existsByNumeroAndIdNot("20", 7L)).willReturn(true);

        mvc.perform(put("/api/admin/quartos/7").cookie(sessao).header(AJAX, AJAX_VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":\"20\",\"ativo\":true}"))
                .andExpect(status().isConflict());
    }

    @Test
    void quartoInexistenteDevolve404() throws Exception {
        mvc.perform(get("/api/admin/quartos/999/qrcode").cookie(sessao))
                .andExpect(status().isNotFound());
    }

    @Test
    void novoTokenTrocaOToken() throws Exception {
        UUID antigo = quarto12.getTokenAcesso();

        mvc.perform(post("/api/admin/quartos/7/novo-token").cookie(sessao).header(AJAX, AJAX_VALOR))
                .andExpect(status().isOk());

        assertThat(quarto12.getTokenAcesso()).isNotEqualTo(antigo);
    }

    @Test
    void qrcodeEmPngESvg() throws Exception {
        byte[] png = mvc.perform(get("/api/admin/quartos/7/qrcode").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn().getResponse().getContentAsByteArray();
        // Todo arquivo PNG começa com estes bytes ("assinatura" do formato)
        assertThat(png).startsWith(0x89, 'P', 'N', 'G');

        mvc.perform(get("/api/admin/quartos/7/qrcode?formato=svg").cookie(sessao))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("image/svg+xml"))
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("<svg")));
    }

    @Test
    void formatoDeQrcodeInvalidoDevolve400() throws Exception {
        mvc.perform(get("/api/admin/quartos/7/qrcode?formato=gif").cookie(sessao))
                .andExpect(status().isBadRequest());
    }

    @Test
    void semLoginDevolve401() throws Exception {
        mvc.perform(get("/api/admin/quartos")).andExpect(status().isUnauthorized());
    }

    private static Quarto comId(Quarto quarto, Long id) {
        if (quarto.getId() == null) {
            ReflectionTestUtils.setField(quarto, "id", id);
        }
        return quarto;
    }
}
