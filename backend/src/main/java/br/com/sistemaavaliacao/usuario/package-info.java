/**
 * Módulo <b>usuario</b> — Usuários do painel administrativo e autenticação (login, logout, papéis ADMIN/GERENTE).
 *
 * <p>Implementado em: T-11 (docs/roadmap.md).
 * <br>Pode depender de: compartilhado (docs/arquitetura.md, seção 2).
 *
 * <p><b>Conceito — API pública x interno:</b> classes no pacote raiz do módulo
 * (ex.: um {@code *Service}) podem ser usadas por outros módulos. Classes em
 * {@code usuario.interno} são privadas do módulo: se outro módulo usá-las, o teste
 * {@code ModularityTests} falha.
 */
package br.com.sistemaavaliacao.usuario;
