package br.com.sistemaavaliacao.usuario.interno;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * E-mail e senha do primeiro admin (variáveis ADMIN_EMAIL e ADMIN_SENHA do .env).
 */
@ConfigurationProperties(prefix = "app.admin-inicial")
public record PropriedadesAdminInicial(String email, String senha) {

    boolean preenchido() {
        return email != null && !email.isBlank() && senha != null && !senha.isBlank();
    }
}
