package com.gerenciamento.biblioteca.blumenau.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.model.RoleUsuario;
import com.gerenciamento.biblioteca.blumenau.model.UsuarioModel;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminSeederTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void criaAdministradorQuandoEmailAindaNaoExiste() {
        when(repository.existsByEmail("admin@biblioteca.local")).thenReturn(false);
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash-admin");
        AdminSeeder seeder = new AdminSeeder(
                repository, passwordEncoder, "  Admin@Biblioteca.Local ", "senha-forte");

        seeder.run(null);

        ArgumentCaptor<UsuarioModel> captor = ArgumentCaptor.forClass(UsuarioModel.class);
        verify(repository).save(captor.capture());
        UsuarioModel salvo = captor.getValue();
        assertThat(salvo.getNome()).isEqualTo("Administrador");
        assertThat(salvo.getEmail()).isEqualTo("admin@biblioteca.local");
        assertThat(salvo.getSenhaHash()).isEqualTo("hash-admin");
        assertThat(salvo.getRole()).isEqualTo(RoleUsuario.ADMIN);
        assertThat(salvo.isAtivo()).isTrue();
    }

    @Test
    void naoRecriaAdministradorQuandoEmailJaExiste() {
        when(repository.existsByEmail("admin@biblioteca.local")).thenReturn(true);
        AdminSeeder seeder = new AdminSeeder(
                repository, passwordEncoder, "admin@biblioteca.local", "outra-senha");

        seeder.run(null);

        verify(repository, never()).save(any(UsuarioModel.class));
    }

    @Test
    void naoFazNadaQuandoCredenciaisNaoForamConfiguradas() {
        when(repository.count()).thenReturn(1L);
        AdminSeeder seeder = new AdminSeeder(repository, passwordEncoder, " ", "");

        seeder.run(null);

        verify(repository, never()).save(any(UsuarioModel.class));
    }
}
