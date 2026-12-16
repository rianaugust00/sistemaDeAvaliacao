package br.com.sistemaavaliacao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Teste de integração: sobe a aplicação inteira com um PostgreSQL real (Testcontainers).
 *
 * <p>{@code disabledWithoutDocker = true}: se o Docker não estiver disponível, o teste é
 * <b>pulado</b> (aparece como "skipped") em vez de falhar.
 */
@Testcontainers(disabledWithoutDocker = true)
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SistemaAvaliacaoApplicationTests {

    @LocalServerPort
    int porta;

    @Test
    void healthRespondeUp() {
        String corpo = RestClient.create("http://localhost:" + porta)
                .get().uri("/actuator/health")
                .retrieve()
                .body(String.class);

        assertThat(corpo).contains("\"status\":\"UP\"");
    }
}
