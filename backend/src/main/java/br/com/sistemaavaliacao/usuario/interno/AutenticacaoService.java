package br.com.sistemaavaliacao.usuario.interno;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.sistemaavaliacao.compartilhado.erro.NaoAutenticadoException;
import br.com.sistemaavaliacao.compartilhado.seguranca.ServicoDeToken;
import br.com.sistemaavaliacao.compartilhado.seguranca.UsuarioDoToken;

/**
 * Regras do login do admin.
 *
 * <p><b>Conceito — @Transactional(readOnly = true):</b> as consultas rodam numa transação
 * de leitura. O banco e o Hibernate otimizam, e fica claro que este método não altera dados.
 */
@Service
public class AutenticacaoService {

    static final String MENSAGEM_LOGIN_INVALIDO = "E-mail ou senha inválidos.";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder codificadorDeSenha;
    private final ServicoDeToken servicoDeToken;

    /**
     * Hash de uma senha qualquer, usado quando o e-mail não existe. Assim o tempo de resposta
     * é parecido nos dois casos e ninguém descobre e-mails cadastrados medindo o tempo.
     */
    private final String hashFalso;

    public AutenticacaoService(UsuarioRepository usuarios, PasswordEncoder codificadorDeSenha,
            ServicoDeToken servicoDeToken) {
        this.usuarios = usuarios;
        this.codificadorDeSenha = codificadorDeSenha;
        this.servicoDeToken = servicoDeToken;
        this.hashFalso = codificadorDeSenha.encode("senha-que-nao-existe");
    }

    /** Confere e-mail e senha e, se estiverem certos, devolve o usuário e o token de sessão. */
    @Transactional(readOnly = true)
    public LoginRealizado entrar(String email, String senha) {
        Usuario usuario = usuarios.findByEmail(Usuario.normalizarEmail(email)).orElse(null);

        String hashParaConferir = usuario != null ? usuario.getSenhaHash() : hashFalso;
        boolean senhaConfere = codificadorDeSenha.matches(senha, hashParaConferir);

        if (usuario == null || !senhaConfere || !usuario.isAtivo()) {
            throw new NaoAutenticadoException(MENSAGEM_LOGIN_INVALIDO);
        }

        ServicoDeToken.TokenEmitido token = servicoDeToken.gerar(new UsuarioDoToken(
                usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPapel().name()));
        return new LoginRealizado(usuario, token);
    }

    /**
     * Busca quem está logado a partir do id do token. Confere no banco porque o usuário
     * pode ter sido desativado depois de fazer login.
     */
    @Transactional(readOnly = true)
    public Usuario buscarAtivo(Long id) {
        return usuarios.findById(id)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new NaoAutenticadoException("Sessão inválida."));
    }

    public record LoginRealizado(Usuario usuario, ServicoDeToken.TokenEmitido token) {
    }
}
