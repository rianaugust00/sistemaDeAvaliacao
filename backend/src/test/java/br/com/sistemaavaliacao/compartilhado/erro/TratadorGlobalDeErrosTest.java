package br.com.sistemaavaliacao.compartilhado.erro;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import br.com.sistemaavaliacao.compartilhado.seguranca.ConfiguracaoSeguranca;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Confere que cada tipo de erro vira o status HTTP e o formato Problem Details de docs/api.md.
 *
 * <p><b>Conceito — @WebMvcTest:</b> sobe só a camada web (controllers, advices, segurança),
 * sem banco. É bem mais rápido que subir a aplicação inteira. O {@link MockMvc} simula
 * requisições HTTP sem abrir uma porta de rede.
 *
 * <p>Usamos um controller "de mentira" ({@link ControllerDeTeste}) que só lança exceções,
 * e o liberamos na segurança porque fica sob /api/totem (rota pública).
 */
@WebMvcTest(controllers = TratadorGlobalDeErrosTest.ControllerDeTeste.class)
@Import({ TratadorGlobalDeErros.class, ConfiguracaoSeguranca.class, TratadorGlobalDeErrosTest.ControllerDeTeste.class })
class TratadorGlobalDeErrosTest {

    @Autowired
    MockMvc mvc;

    @Test
    void naoEncontradoVira404() throws Exception {
        mvc.perform(get("/api/totem/teste/nao-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Não encontrado"))
                .andExpect(jsonPath("$.detail").value("Quarto não encontrado."));
    }

    @Test
    void conflitoVira409() throws Exception {
        mvc.perform(get("/api/totem/teste/conflito"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito"));
    }

    @Test
    void regraDeNegocioVira400ComListaDeErros() throws Exception {
        mvc.perform(get("/api/totem/teste/regra"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("respostas[0].valorNumerico"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("deve estar entre 1 e 5"));
    }

    @Test
    void validacaoDoDtoVira400ComCampo() throws Exception {
        mvc.perform(post("/api/totem/teste/validacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\": 11}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros[0].campo").value("nota"));
    }

    @Test
    void erroInesperadoVira500SemVazarDetalhes() throws Exception {
        mvc.perform(get("/api/totem/teste/inesperado"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Ocorreu um erro inesperado. Tente novamente."));
    }

    @Test
    void rotaDoAdminSemLoginVira401() throws Exception {
        mvc.perform(get("/api/admin/qualquer-coisa"))
                .andExpect(status().isUnauthorized());
    }

    /** DTO de exemplo para testar a validação com Bean Validation. */
    record PedidoDeTeste(@NotNull @Min(0) @Max(10) Integer nota) {
    }

    @RestController
    static class ControllerDeTeste {

        @GetMapping("/api/totem/teste/nao-encontrado")
        void naoEncontrado() {
            throw new RecursoNaoEncontradoException("Quarto não encontrado.");
        }

        @GetMapping("/api/totem/teste/conflito")
        void conflito() {
            throw new ConflitoException("Já existe.");
        }

        @GetMapping("/api/totem/teste/regra")
        void regra() {
            throw new RegraDeNegocioException("Uma ou mais respostas são inválidas.",
                    java.util.List.of(new ErroDeCampo("respostas[0].valorNumerico", "deve estar entre 1 e 5")));
        }

        @PostMapping("/api/totem/teste/validacao")
        void validacao(@Valid @RequestBody PedidoDeTeste pedido) {
        }

        @GetMapping("/api/totem/teste/inesperado")
        void inesperado() {
            throw new IllegalStateException("detalhe interno que não pode vazar");
        }
    }
}
