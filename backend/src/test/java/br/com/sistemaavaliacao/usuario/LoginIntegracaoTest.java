package br.com.sistemaavaliacao.usuario;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Testcontainers;

import br.com.sistemaavaliacao.TestcontainersConfiguration;

/**
 * Login de ponta a ponta com banco real: o admin inicial é criado no startup a partir das
 * propriedades abaixo, entra, e consulta /me usando o cookie recebido.
 * Confere também que a entidade {@code Usuario} bate com a tabela (ddl-auto=validate).
 */
@Testcontainers(disabledWithoutDocker = true)
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "app.admin-inicial.email=admin@teste.com",
        "app.admin-inicial.senha=senha-de-teste-123" })
class LoginIntegracaoTest {

    @LocalServerPort
    int porta;

    @Test
    void adminInicialEntraEConsultaQuemEle() {
        RestClient cliente = RestClient.create("http://localhost:" + porta);

        ResponseEntity<String> login = cliente.post().uri("/api/admin/auth/login")
                .header("X-Requested-With", "XMLHttpRequest")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"email\":\"admin@teste.com\",\"senha\":\"senha-de-teste-123\"}")
                .retrieve()
                .toEntity(String.class);

        assertThat(login.getStatusCode().is2xxSuccessful()).isTrue();
        String cookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE).split(";")[0];

        String eu = cliente.get().uri("/api/admin/auth/me")
                .header(HttpHeaders.COOKIE, cookie)
                .retrieve()
                .body(String.class);

        assertThat(eu).contains("\"email\":\"admin@teste.com\"", "\"papel\":\"ADMIN\"");
    }
}
