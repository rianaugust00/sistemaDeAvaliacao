package br.com.sistemaavaliacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Confere as migrações V1 e V2 num PostgreSQL real (critério de aceite da T-10).
 *
 * <p><b>Conceito — JdbcTemplate:</b> forma simples de rodar SQL direto pelo Spring, sem JPA.
 * Ideal para testes de banco: o que está sendo testado é o SQL, não as entidades.
 *
 * <p><b>Conceito — @Transactional em teste:</b> cada teste roda dentro de uma transação que
 * é desfeita (rollback) no final, então um teste não suja o banco do outro.
 */
@Testcontainers(disabledWithoutDocker = true)
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class MigracoesTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void seedCriaUmaVersaoPublicadaComDezessetePerguntas() {
        Integer publicadas = jdbc.queryForObject(
                "SELECT COUNT(*) FROM questionario_versao WHERE status = 'PUBLICADA'", Integer.class);
        Integer perguntas = jdbc.queryForObject("""
                SELECT COUNT(*) FROM pergunta p
                JOIN secao s ON s.id = p.secao_id
                JOIN questionario_versao v ON v.id = s.versao_id
                WHERE v.status = 'PUBLICADA'
                """, Integer.class);

        assertThat(publicadas).isEqualTo(1);
        assertThat(perguntas).isEqualTo(17);
    }

    @Test
    void seedCriaAsQuatroSecoesNaOrdem() {
        List<String> titulos = jdbc.queryForList("SELECT titulo FROM secao ORDER BY ordem", String.class);

        assertThat(titulos).containsExactly(
                "Avalie nossos serviços",
                "Gostaríamos de conhecer um pouco mais sobre você",
                "Sua opinião",
                "Identificação (opcional)");
    }

    @Test
    void apenasTvHidroERefeicoesPermitemNaoUtilizei() {
        List<String> codigos = jdbc.queryForList(
                "SELECT codigo FROM pergunta WHERE permite_nao_utilizei ORDER BY codigo", String.class);

        assertThat(codigos).containsExactly("HIDRO", "REFEICOES", "TV");
    }

    @Test
    void opcoesDoPerfilBatemComODocumento() {
        assertThat(rotulosDe("FREQUENCIA")).containsExactly(
                "Primeira vez", "Algumas vezes por ano", "1–3x por mês", "1x por semana ou mais");
        assertThat(rotulosDe("FIDELIDADE")).containsExactly("Sim", "Não", "Outros motéis — quais?");
        assertThat(rotulosDe("RELACIONAMENTO")).containsExactly(
                "Namorados", "Noivos", "Casados", "Amantes", "Solteiros");
        assertThat(rotulosDe("FAIXA_ETARIA_1")).hasSize(5);
        assertThat(rotulosDe("FAIXA_ETARIA_2")).hasSize(5);

        Boolean outroAbreTexto = jdbc.queryForObject(
                "SELECT abre_texto FROM opcao WHERE rotulo = 'Outros motéis — quais?'", Boolean.class);
        assertThat(outroAbreTexto).isTrue();
    }

    @Test
    void apenasNpsEObrigatoria() {
        List<String> obrigatorias = jdbc.queryForList(
                "SELECT codigo FROM pergunta WHERE obrigatoria", String.class);

        assertThat(obrigatorias).containsExactly("NPS");
    }

    @Test
    void recompensaComecaDesligada() {
        String modalidade = jdbc.queryForObject("SELECT modalidade FROM config_recompensa", String.class);

        assertThat(modalidade).isEqualTo("NENHUMA");
    }

    @Test
    void bancoImpedeSegundaVersaoPublicada() {
        // O índice único parcial ux_versao_publicada garante no máximo 1 versão PUBLICADA.
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO questionario_versao (questionario_id, numero, status)
                SELECT id, 2, 'PUBLICADA' FROM questionario
                """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void bancoImpedeTipoDePerguntaInvalido() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO pergunta (secao_id, codigo, texto, tipo, ordem)
                SELECT id, 'X', 'X', 'TIPO_INEXISTENTE', 99 FROM secao WHERE ordem = 1
                """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private List<String> rotulosDe(String codigo) {
        return jdbc.queryForList("""
                SELECT o.rotulo FROM opcao o
                JOIN pergunta p ON p.id = o.pergunta_id
                WHERE p.codigo = ?
                ORDER BY o.ordem
                """, String.class, codigo);
    }
}
