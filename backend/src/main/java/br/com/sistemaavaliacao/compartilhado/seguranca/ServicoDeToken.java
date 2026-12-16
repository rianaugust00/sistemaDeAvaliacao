package br.com.sistemaavaliacao.compartilhado.seguranca;

import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Gera o token de sessão (JWT) do admin após o login.
 *
 * <p><b>Conceito — JWT (JSON Web Token):</b> um texto assinado com dados do usuário
 * ("claims"). O servidor não precisa guardar sessões: a cada requisição ele confere a
 * assinatura com a chave secreta. Se alguém alterar o conteúdo, a assinatura não bate.
 * Atenção: o JWT é <i>assinado</i>, não <i>criptografado</i> — nunca coloque senha nele.
 *
 * <p>A <b>validação</b> do token em cada requisição é feita pelo Spring Security
 * (ver {@link ConfiguracaoSeguranca#decodificadorJwt}).
 */
@Service
public class ServicoDeToken {

    static final String CLAIM_NOME = "nome";
    static final String CLAIM_EMAIL = "email";
    static final String CLAIM_PAPEL = "papel";

    private final JwtEncoder codificador;
    private final PropriedadesSeguranca propriedades;

    /**
     * <b>Conceito — injeção de dependência:</b> não damos {@code new} nas dependências.
     * O Spring vê o construtor, encontra os beans dos tipos pedidos e os entrega prontos.
     * Isso facilita os testes (podemos passar versões falsas) e desacopla as classes.
     */
    public ServicoDeToken(JwtEncoder codificador, PropriedadesSeguranca propriedades) {
        this.codificador = codificador;
        this.propriedades = propriedades;
    }

    public TokenEmitido gerar(UsuarioDoToken usuario) {
        Instant agora = Instant.now();
        Instant expiraEm = agora.plus(propriedades.jwtExpiracao());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(String.valueOf(usuario.id()))   // "sub": quem é o usuário
                .issuedAt(agora)                         // "iat": quando foi emitido
                .expiresAt(expiraEm)                     // "exp": depois disso é recusado
                .claim(CLAIM_NOME, usuario.nome())
                .claim(CLAIM_EMAIL, usuario.email())
                .claim(CLAIM_PAPEL, usuario.papel())
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();

        String valor = codificador.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new TokenEmitido(valor, expiraEm);
    }

    /** O token gerado e o instante em que expira. */
    public record TokenEmitido(String valor, Instant expiraEm) {
    }
}
