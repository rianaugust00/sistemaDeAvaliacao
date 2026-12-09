package br.com.sistemaavaliacao.usuario.interno;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.sistemaavaliacao.usuario.Papel;

/**
 * Cria o primeiro usuário ADMIN quando o sistema sobe pela primeira vez.
 *
 * <p><b>Conceito — ApplicationRunner:</b> o método {@code run} é chamado uma vez, logo depois
 * que a aplicação termina de iniciar. Bom para tarefas de preparação como esta.
 *
 * <p>Só age se não existir nenhum usuário. A senha nunca é escrita no log.
 */
@Component
@EnableConfigurationProperties(PropriedadesAdminInicial.class)
class CriadorDoPrimeiroAdmin implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CriadorDoPrimeiroAdmin.class);
    static final int TAMANHO_MINIMO_SENHA = 10;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificadorDeSenha;
    private final PropriedadesAdminInicial adminInicial;

    CriadorDoPrimeiroAdmin(UsuarioRepository usuarios, PasswordEncoder codificadorDeSenha,
            PropriedadesAdminInicial adminInicial) {
        this.usuarios = usuarios;
        this.codificadorDeSenha = codificadorDeSenha;
        this.adminInicial = adminInicial;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarios.count() > 0) {
            return;
        }
        if (!adminInicial.preenchido()) {
            log.warn("Nenhum usuário cadastrado e ADMIN_EMAIL/ADMIN_SENHA não definidos: "
                    + "não será possível entrar no painel.");
            return;
        }
        if (adminInicial.senha().length() < TAMANHO_MINIMO_SENHA) {
            throw new IllegalStateException(
                    "ADMIN_SENHA precisa ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        usuarios.save(new Usuario("Administrador", adminInicial.email(),
                codificadorDeSenha.encode(adminInicial.senha()), Papel.ADMIN));
        log.info("Primeiro usuário ADMIN criado.");
    }
}
