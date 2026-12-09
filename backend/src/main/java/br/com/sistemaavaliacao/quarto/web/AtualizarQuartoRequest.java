package br.com.sistemaavaliacao.quarto.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corpo do {@code PUT /api/admin/quartos/{id}}. */
public record AtualizarQuartoRequest(
        @NotBlank @Size(max = 10) String numero,
        @Size(max = 120) String descricao,
        @NotNull Boolean ativo) {
}
