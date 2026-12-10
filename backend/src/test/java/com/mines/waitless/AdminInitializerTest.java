package com.mines.waitless;

import com.mines.waitless.config.AdminInitializer;
import com.mines.waitless.entity.Administrateur;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminInitializerTest {

    private final UtilisateurRepository repository = mock(UtilisateurRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final String password = UUID.randomUUID().toString();

    private void run(String email, String motDePasse) {
        new AdminInitializer(repository, encoder, email, motDePasse).run(null);
    }

    @Test
    void createsAdminWithHashedPassword() {
        run("admin@example.test", password);

        ArgumentCaptor<Utilisateur> saved = ArgumentCaptor.forClass(Utilisateur.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue()).isInstanceOf(Administrateur.class);
        assertThat(saved.getValue().getMotDePasse()).isNotEqualTo(password);
        assertThat(encoder.matches(password, saved.getValue().getMotDePasse())).isTrue();
    }

    @Test
    void doesNothingWhenAnAdminExists() {
        when(repository.existsAdministrateur()).thenReturn(true);
        run("admin@example.test", password);
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsMissingOrWeakValuesAndExistingEmail() {
        run("", password);
        run("admin@example.test", "");
        run("admin@example.test", "court");
        when(repository.existsByEmail("client@example.test")).thenReturn(true);
        run("client@example.test", password);
        verify(repository, never()).save(any());
    }
}
