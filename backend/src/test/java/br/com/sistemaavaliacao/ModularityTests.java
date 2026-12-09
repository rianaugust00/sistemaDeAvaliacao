package br.com.sistemaavaliacao;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Guarda da arquitetura: falha se algum módulo acessar o pacote {@code interno} de outro
 * ou se surgir dependência circular entre módulos.
 *
 * <p>Não sobe o Spring nem o banco — só analisa o código compilado, por isso é rápido.
 */
class ModularityTests {

    private final ApplicationModules modulos = ApplicationModules.of(SistemaAvaliacaoApplication.class);

    @Test
    void modulosRespeitamAsFronteiras() {
        modulos.verify();
    }

    /**
     * Gera diagramas dos módulos em target/spring-modulith-docs (formato PlantUML).
     * Útil para ver a arquitetura real conforme o código cresce.
     */
    @Test
    void geraDocumentacaoDosModulos() {
        new Documenter(modulos).writeDocumentation();
    }
}
