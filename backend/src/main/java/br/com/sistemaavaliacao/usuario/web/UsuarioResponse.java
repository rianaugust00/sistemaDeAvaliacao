package br.com.sistemaavaliacao.usuario.web;

import br.com.sistemaavaliacao.usuario.Papel;
import br.com.sistemaavaliacao.usuario.interno.Usuario;

/** Formato {@code Usuario} de docs/api.md, seção 2. */
public record UsuarioResponse(Long id, String nome, String email, Papel papel) {

    static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPapel());
    }
}
