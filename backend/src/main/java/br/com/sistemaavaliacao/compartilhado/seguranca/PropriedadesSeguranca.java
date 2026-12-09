package br.com.sistemaavaliacao.compartilhado.seguranca;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurações de segurança lidas do application.yml (prefixo {@code app.seguranca}).
 *
 * <p><b>Conceito — @ConfigurationProperties:</b> o Spring preenche este record com os
 * valores do YAML/variáveis de ambiente. Ex.: {@code app.seguranca.jwt-expiracao: 12h}
 * vira {@code Duration.ofHours(12)}. É mais seguro que espalhar {@code @Value} pelo código.
 *
 * @param jwtSegredo   chave secreta que assina o token (mín. 32 caracteres = 256 bits)
 * @param jwtExpiracao quanto tempo a sessão do admin dura
 * @param cookieSeguro se o cookie exige HTTPS ({@code true} em produção)
 * @param corsOrigens  origens liberadas para chamar a API de outro endereço (só dev)
 */
@ConfigurationProperties(prefix = "app.seguranca")
public record PropriedadesSeguranca(
        String jwtSegredo,
        Duration jwtExpiracao,
        boolean cookieSeguro,
        List<String> corsOrigens) {

    /** HS256 exige uma chave de pelo menos 256 bits (32 bytes). */
    static final int TAMANHO_MINIMO_SEGREDO = 32;

    public PropriedadesSeguranca {
        // Construtor compacto do record: valida os dados assim que são carregados.
        // Falhar no startup é melhor do que descobrir o problema em produção.
        if (jwtSegredo == null || jwtSegredo.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < TAMANHO_MINIMO_SEGREDO) {
            throw new IllegalStateException(
                    "Defina JWT_SEGREDO com pelo menos " + TAMANHO_MINIMO_SEGREDO + " caracteres (veja .env.example).");
        }
        if (jwtExpiracao == null) {
            jwtExpiracao = Duration.ofHours(12);
        }
        corsOrigens = corsOrigens == null ? List.of() : List.copyOf(corsOrigens);
    }
}
