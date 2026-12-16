package br.com.sistemaavaliacao;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Sobe um PostgreSQL de verdade num container Docker para os testes.
 *
 * <p><b>Conceito — @ServiceConnection:</b> o Spring Boot lê o endereço, usuário e senha do
 * container e configura o datasource sozinho. Não é preciso escrever URL nos testes.
 * Mesma versão do banco de produção (docker-compose.yml).
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"));
    }
}
