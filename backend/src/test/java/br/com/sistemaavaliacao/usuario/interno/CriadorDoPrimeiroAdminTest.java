package br.com.sistemaavaliacao.usuario.interno;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.sistemaavaliacao.usuario.Papel;

/**
 * Teste de unidade puro (sem Spring): criamos o objeto com {@code new} e dublês do Mockito.
 * É o tipo de teste mais rápido — use sempre que a classe não depender do framework.
 */
class CriadorDoPrimeiroAdminTest {

    UsuarioRepository usuarios = mock(UsuarioRepository.class);
    PasswordEncoder codificador = new BCryptPasswordEncoder();

    @Test
    void criaAdminQuandoNaoHaUsuarios() {
        given(usuarios.count()).willReturn(0L);

        criador("Admin@Motel.com", "senha-forte-123").run(null);

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(salvo.capture());
        assertThat(salvo.getValue().getEmail()).isEqualTo("admin@motel.com");
        assertThat(salvo.getValue().getPapel()).isEqualTo(Papel.ADMIN);
        assertThat(salvo.getValue().getSenhaHash()).isNotEqualTo("senha-forte-123");
        assertThat(codificador.matches("senha-forte-123", salvo.getValue().getSenhaHash())).isTrue();
    }

    @Test
    void naoFazNadaSeJaExisteUsuario() {
        given(usuarios.count()).willReturn(3L);

        criador("admin@motel.com", "senha-forte-123").run(null);

        verify(usuarios, never()).save(any());
    }

    @Test
    void semVariaveisDeAmbienteSoAvisa() {
        given(usuarios.count()).willReturn(0L);

        criador("", "").run(null);

        verify(usuarios, never()).save(any());
    }

    @Test
    void senhaCurtaImpedeOStartup() {
        given(usuarios.count()).willReturn(0L);

        assertThatThrownBy(() -> criador("admin@motel.com", "curta").run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_SENHA");
    }

    private CriadorDoPrimeiroAdmin criador(String email, String senha) {
        return new CriadorDoPrimeiroAdmin(usuarios, codificador, new PropriedadesAdminInicial(email, senha));
    }
}
