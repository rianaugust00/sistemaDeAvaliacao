package br.com.sistemaavaliacao.usuario;

/**
 * Papéis do painel administrativo (docs/arquitetura.md, "Segurança").
 * Fica no pacote raiz do módulo porque faz parte da API pública: outros módulos podem
 * precisar saber o papel de quem está logado.
 */
public enum Papel {
    /** Acesso total, inclusive gestão de usuários. */
    ADMIN,
    /** Acesso a tudo, exceto gestão de usuários. */
    GERENTE
}
