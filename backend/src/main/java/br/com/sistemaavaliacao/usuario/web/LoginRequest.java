package br.com.sistemaavaliacao.usuario.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Corpo do {@code POST /api/admin/auth/login}.
 *
 * <p><b>Conceito — DTO (Data Transfer Object):</b> objeto só para transportar dados entre
 * o frontend e a API. Nunca expomos a entidade {@code Usuario} direto: ela tem o hash
 * da senha e mudaria o contrato da API toda vez que o banco mudasse.
 */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String senha) {

    /** Evita que a senha apareça em logs caso alguém imprima o objeto. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", senha=***]";
    }
}
