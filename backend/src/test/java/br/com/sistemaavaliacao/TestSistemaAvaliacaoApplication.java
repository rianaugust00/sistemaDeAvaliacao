package br.com.sistemaavaliacao;

import org.springframework.boot.SpringApplication;

/**
 * Atalho de desenvolvimento: roda a aplicação usando um PostgreSQL temporário em Docker,
 * sem precisar do docker compose. Comando: {@code ./mvnw spring-boot:test-run}
 */
public class TestSistemaAvaliacaoApplication {

    public static void main(String[] args) {
        SpringApplication.from(SistemaAvaliacaoApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
