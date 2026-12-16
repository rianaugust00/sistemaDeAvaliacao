package br.com.sistemaavaliacao.quarto.interno;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Quarto do motel (tabela {@code quarto}).
 *
 * <p>O {@code tokenAcesso} é um UUID aleatório que vai na URL do tablet e do QR code.
 * Por ser impossível de adivinhar, ele identifica o quarto sem expor o id sequencial.
 * Gerar um novo token invalida o QR code antigo (útil se alguém fotografou e abusou).
 */
@Entity
public class Quarto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String numero;

    @Column(length = 120)
    private String descricao;

    @Column(nullable = false, unique = true)
    private UUID tokenAcesso;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(nullable = false, updatable = false)
    private Instant criadoEm;

    protected Quarto() {
    }

    public Quarto(String numero, String descricao) {
        this.numero = numero.trim();
        this.descricao = descricao;
        this.tokenAcesso = UUID.randomUUID();
        this.criadoEm = Instant.now();
    }

    /**
     * Regras de alteração ficam na própria entidade ("métodos com intenção"), em vez de
     * setters soltos. Assim fica claro o que pode mudar e como.
     */
    public void atualizar(String numero, String descricao, boolean ativo) {
        this.numero = numero.trim();
        this.descricao = descricao;
        this.ativo = ativo;
    }

    public void gerarNovoToken() {
        this.tokenAcesso = UUID.randomUUID();
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public String getDescricao() {
        return descricao;
    }

    public UUID getTokenAcesso() {
        return tokenAcesso;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
