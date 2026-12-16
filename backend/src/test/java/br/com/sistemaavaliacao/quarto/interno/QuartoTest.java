package br.com.sistemaavaliacao.quarto.interno;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class QuartoTest {

    @Test
    void novoQuartoNasceAtivoComTokenAleatorio() {
        Quarto a = new Quarto(" 10 ", null);
        Quarto b = new Quarto("11", null);

        assertThat(a.getNumero()).isEqualTo("10");
        assertThat(a.isAtivo()).isTrue();
        assertThat(a.getTokenAcesso()).isNotNull().isNotEqualTo(b.getTokenAcesso());
    }
}
