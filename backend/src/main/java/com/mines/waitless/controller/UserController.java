package com.mines.waitless.controller;

import com.mines.waitless.dto.ProfileUpdateRequest;
import com.mines.waitless.dto.ProfileUpdateResponse;
import com.mines.waitless.dto.UserResponse;
import com.mines.waitless.entity.Citoyen;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.UtilisateurRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("isAuthenticated()")
public class UserController {

    private final UtilisateurRepository utilisateurRepository;

    public UserController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/me")
    public UserResponse getMyProfile(@AuthenticationPrincipal Utilisateur utilisateur) {
        return UserResponse.from(utilisateur);
    }

    @PutMapping("/me")
    public ProfileUpdateResponse updateMyProfile(
            @AuthenticationPrincipal Utilisateur utilisateur,
            @Valid @RequestBody ProfileUpdateRequest request) {

        if (!request.email().equals(utilisateur.getEmail())
                && utilisateurRepository.existsByEmail(request.email())) {
            throw ApiException.badRequest("Email already exists");
        }

        utilisateur.setNomComplet(request.nomComplet());
        utilisateur.setEmail(request.email());

        if (utilisateur instanceof Citoyen citoyen) {
            citoyen.setTelephone(request.telephone());
        }

        return ProfileUpdateResponse.from(utilisateurRepository.save(utilisateur));
    }
}
