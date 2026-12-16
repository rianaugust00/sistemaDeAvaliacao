/**
 * Módulo <b>compartilhado</b> — infraestrutura usada por todos os módulos:
 * tratamento de erros ({@code erro}) e configuração de segurança ({@code seguranca}).
 *
 * <p><b>Conceito — módulo aberto (OPEN):</b> por padrão, os subpacotes de um módulo são
 * privados. Este módulo é marcado como {@code OPEN} para que os outros possam usar, por
 * exemplo, {@code compartilhado.erro.RecursoNaoEncontradoException}.
 * Regra: aqui só entra código técnico genérico, nunca regra de negócio.
 */
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package br.com.sistemaavaliacao.compartilhado;

import org.springframework.modulith.ApplicationModule;
