package br.com.sistemaavaliacao.compartilhado.seguranca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class PropriedadesSegurancaTest {

    @Test
    void segredoCurtoOuAusenteImpedeOStartup() {
        assertThatThrownBy(() -> new PropriedadesSeguranca("curto", null, true, null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SEGREDO");
        assertThatThrownBy(() -> new PropriedadesSeguranca(null, null, true, null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void usaDozeHorasQuandoExpiracaoNaoInformada() {
        var propriedades = new PropriedadesSeguranca("x".repeat(32), null, true, null);

        assertThat(propriedades.jwtExpiracao()).isEqualTo(Duration.ofHours(12));
        assertThat(propriedades.corsOrigens()).isEmpty();
    }
}
