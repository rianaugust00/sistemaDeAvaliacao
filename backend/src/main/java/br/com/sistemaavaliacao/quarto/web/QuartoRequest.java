package br.com.sistemaavaliacao.quarto.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo do {@code POST /api/admin/quartos}. */
public record QuartoRequest(
        @NotBlank @Size(max = 10) String numero,
        @Size(max = 120) String descricao) {
}
