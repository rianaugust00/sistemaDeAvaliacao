package br.com.sistemaavaliacao.quarto.web;

import java.util.UUID;

import br.com.sistemaavaliacao.quarto.interno.Quarto;

/** Formato {@code Quarto} de docs/api.md, seção 3. */
public record QuartoResponse(
        Long id,
        String numero,
        String descricao,
        boolean ativo,
        UUID token,
        String urlTablet,
        String urlQrcode) {

    static QuartoResponse de(Quarto quarto, String urlPublica) {
        return new QuartoResponse(
                quarto.getId(),
                quarto.getNumero(),
                quarto.getDescricao(),
                quarto.isAtivo(),
                quarto.getTokenAcesso(),
                urlPublica + "/t/" + quarto.getTokenAcesso(),
                urlPublica + "/q/" + quarto.getTokenAcesso());
    }
}
