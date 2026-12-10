package com.mines.waitless.config;

import com.mines.waitless.entity.Administrateur;
import com.mines.waitless.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Crée le premier compte ADMIN à partir de ADMIN_EMAIL et ADMIN_PASSWORD. Aucune donnée personnelle dans les logs.
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.existsAdministrateur()) {
            return;
        }
        if (email.isEmpty() || password.isBlank()) {
            log.warn("Aucun compte ADMIN : définir ADMIN_EMAIL et ADMIN_PASSWORD puis redémarrer.");
            return;
        }
        if (!email.contains("@") || password.length() < 8 || password.length() > 72) {
            log.warn("Compte ADMIN non créé : email invalide ou mot de passe hors de 8 à 72 caractères.");
            return;
        }
        if (utilisateurRepository.existsByEmail(email)) {
            log.warn("Compte ADMIN non créé : ADMIN_EMAIL appartient déjà à un autre compte.");
            return;
        }

        Administrateur admin = new Administrateur();
        admin.setNomComplet("Administrateur");
        admin.setEmail(email);
        admin.setMotDePasse(passwordEncoder.encode(password));
        utilisateurRepository.save(admin);
        log.info("Compte ADMIN initial créé.");
    }
}
