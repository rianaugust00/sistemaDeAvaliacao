package br.com.sistemaavaliacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

/**
 * Ponto de entrada da aplicação.
 *
 * <p><b>Conceito — @SpringBootApplication:</b> liga três coisas de uma vez:
 * <ul>
 *   <li><i>component scan</i>: o Spring procura classes anotadas (@Service, @RestController…)
 *       neste pacote e nos subpacotes e cria os objetos ("beans") sozinho;</li>
 *   <li><i>auto-configuração</i>: com base nas bibliotecas do pom.xml, o Spring Boot já
 *       configura banco, servidor web, segurança etc.;</li>
 *   <li>permite declarar configurações extras nesta classe.</li>
 * </ul>
 *
 * <p><b>Conceito — módulos:</b> cada subpacote direto deste (usuario, quarto, questionario,
 * avaliacao, recompensa, painel, compartilhado) é um <i>módulo</i> do Spring Modulith.
 * Veja {@code ModularityTests} e docs/arquitetura.md.
 *
 * <p>Excluímos {@link UserDetailsServiceAutoConfiguration} porque ela criaria um usuário
 * em memória com senha aleatória. Os usuários reais vêm do banco (tarefa T-11).
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class SistemaAvaliacaoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SistemaAvaliacaoApplication.class, args);
    }
}
