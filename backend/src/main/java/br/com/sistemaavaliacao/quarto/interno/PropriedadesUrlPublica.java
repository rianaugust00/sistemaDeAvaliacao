package br.com.sistemaavaliacao.quarto.interno;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Endereço público do frontend (variável APP_URL_PUBLICA), base das URLs do tablet e do QR.
 */
@ConfigurationProperties(prefix = "app")
public record PropriedadesUrlPublica(String urlPublica) {

    public PropriedadesUrlPublica {
        if (urlPublica == null || urlPublica.isBlank()) {
            urlPublica = "http://localhost:5173";
        }
        // Remove a barra final para não gerar "//t/..."
        urlPublica = urlPublica.endsWith("/") ? urlPublica.substring(0, urlPublica.length() - 1) : urlPublica;
    }
}
