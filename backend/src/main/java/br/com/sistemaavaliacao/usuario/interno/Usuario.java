package br.com.sistemaavaliacao.usuario.interno;

import java.time.Instant;
import java.util.Locale;

import br.com.sistemaavaliacao.usuario.Papel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Usuário do painel administrativo (tabela {@code usuario_admin}).
 *
 * <p><b>Conceito — entidade JPA:</b> uma classe Java que representa uma tabela.
 * Cada objeto é uma linha. O Hibernate converte os nomes automaticamente:
 * {@code senhaHash} → coluna {@code senha_hash}, {@code criadoEm} → {@code criado_em}.
 *
 * <p>Fica em {@code interno}: nenhum outro módulo deve manipular a entidade diretamente.
 */
@Entity
@Table(name = "usuario_admin")
public class Usuario {

    /** {@code IDENTITY}: o próprio PostgreSQL gera o id (coluna BIGSERIAL). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(nullable = false, length = 100)
    private String senhaHash;

    /** {@code STRING}: grava "ADMIN"/"GERENTE" no banco (e não 0/1, que quebraria ao reordenar o enum). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Papel papel;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(nullable = false, updatable = false)
    private Instant criadoEm;

    /** O JPA exige um construtor sem argumentos; {@code protected} evita uso fora do JPA. */
    protected Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash, Papel papel) {
        this.nome = nome;
        this.email = normalizarEmail(email);
        this.senhaHash = senhaHash;
        this.papel = papel;
        this.criadoEm = Instant.now();
    }

    /** E-mails são comparados sem diferenciar maiúsculas e sem espaços nas pontas. */
    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Papel getPapel() {
        return papel;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
