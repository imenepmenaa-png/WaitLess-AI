package com.mines.waitless.service;

import com.mines.waitless.dto.AuthResponse;
import com.mines.waitless.dto.LoginRequest;
import com.mines.waitless.dto.RegisterRequest;
import com.mines.waitless.entity.Citoyen;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.UtilisateurRepository;
import com.mines.waitless.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

    // L'inscription publique ne crée que des comptes CLIENT
    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
        }

        Citoyen citoyen = new Citoyen();
        citoyen.setNomComplet(request.getNomComplet());
        citoyen.setEmail(request.getEmail());
        citoyen.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        citoyen.setTelephone(request.getTelephone());

        return toResponse(utilisateurRepository.save(citoyen));
    }

    public AuthResponse login(LoginRequest request) {
        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(request.getEmail())
                .filter(user -> passwordEncoder.matches(request.getMotDePasse(), user.getMotDePasse()))
                .filter(Utilisateur::isActif)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        return toResponse(utilisateur);
    }

    private AuthResponse toResponse(Utilisateur user) {
        return new AuthResponse(
                jwtService.generateToken(user),
                user.getRole().name(),
                user.getId(),
                user.getNomComplet(),
                user.getEmail());
    }
}
