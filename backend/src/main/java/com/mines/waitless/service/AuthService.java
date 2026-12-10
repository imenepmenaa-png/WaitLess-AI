
package com.mines.waitless.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mines.waitless.dto.AuthResponse;
import com.mines.waitless.dto.LoginRequest;
import com.mines.waitless.dto.RegisterRequest;
import com.mines.waitless.entity.Citoyen;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.repository.UtilisateurRepository;
import com.mines.waitless.security.JwtService;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {

        System.out.println("========== REGISTER DIAGNOSTIC ==========");
        System.out.println("1. Registration method reached");

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        System.out.println("2. Checking email: " + request.getEmail());

        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            System.out.println("ERROR: Email already exists");
            throw new RuntimeException("Email already exists");
        }

        System.out.println("3. Email is available");

        Citoyen citoyen = new Citoyen();

        citoyen.setNomComplet(request.getNomComplet());
        citoyen.setEmail(request.getEmail());
        citoyen.setMotDePasse(
                passwordEncoder.encode(request.getMotDePasse())
        );
        citoyen.setTelephone(request.getTelephone());

        System.out.println("4. Citizen object created");
        System.out.println("5. Saving citizen to MySQL");

        Utilisateur savedUser = utilisateurRepository.save(citoyen);

        System.out.println("6. Citizen saved with ID: " + savedUser.getId());

        String token = jwtService.generateToken(savedUser);

        System.out.println("7. JWT token generated");
        System.out.println("========== REGISTER SUCCESS ==========");

        return new AuthResponse(
                token,
                "CITOYEN",
                savedUser.getId(),
                savedUser.getNomComplet(),
                savedUser.getEmail()
        );
    }

    public AuthResponse login(LoginRequest request) {

        System.out.println("========== LOGIN DIAGNOSTIC ==========");
        System.out.println("1. Login method reached");

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    System.out.println("ERROR: Email not found");
                    return new RuntimeException("Invalid email or password");
                });

        System.out.println("2. User found");

        if (!passwordEncoder.matches(
                request.getMotDePasse(),
                utilisateur.getMotDePasse())) {

            System.out.println("ERROR: Incorrect password");
            throw new RuntimeException("Invalid email or password");
        }

        System.out.println("3. Password is correct");

        String token = jwtService.generateToken(utilisateur);

        System.out.println("4. JWT token generated");
        System.out.println("========== LOGIN SUCCESS ==========");

        String type = utilisateur.getClass()
                .getSimpleName()
                .toUpperCase();

        return new AuthResponse(
                token,
                type,
                utilisateur.getId(),
                utilisateur.getNomComplet(),
                utilisateur.getEmail()
        );
    }
}
