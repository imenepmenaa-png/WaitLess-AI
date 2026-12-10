
package com.mines.waitless.controller;

import java.util.Map;
 
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mines.waitless.entity.Citoyen;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.repository.UtilisateurRepository;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UtilisateurRepository utilisateurRepository;

    public UserController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    // GET MY PROFILE
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        String type = utilisateur.getClass()
                .getSimpleName()
                .toUpperCase();

        String telephone = "";

        if (utilisateur instanceof Citoyen citoyen) {
            telephone = citoyen.getTelephone() == null
                    ? "" : citoyen.getTelephone();
        }

        return ResponseEntity.ok(Map.of(
                "id", utilisateur.getId(),
                "nomComplet", utilisateur.getNomComplet(),
                "email", utilisateur.getEmail(),
                "type", type,
                "telephone", telephone
        ));
    }

    // UPDATE MY PROFILE
    @PutMapping("/me")
    public ResponseEntity<?> updateMyProfile(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        String nomComplet = request.get("nomComplet");
        String email = request.get("email");

        if (nomComplet == null || nomComplet.isBlank()
                || email == null || email.isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Name and email are required"
                    ));
        }

        boolean emailUsed =
                utilisateurRepository.existsByEmail(email);

        if (emailUsed && !email.equals(utilisateur.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already exists"));
        }

        utilisateur.setNomComplet(nomComplet);
        utilisateur.setEmail(email);

        if (utilisateur instanceof Citoyen citoyen) {
            String telephone = request.get("telephone");
            citoyen.setTelephone(telephone);
        }

        Utilisateur updatedUser =
                utilisateurRepository.save(utilisateur);

        String telephone = "";

        if (updatedUser instanceof Citoyen citoyen
                && citoyen.getTelephone() != null) {
            telephone = citoyen.getTelephone();
        }

        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully",
                "nomComplet", updatedUser.getNomComplet(),
                "email", updatedUser.getEmail(),
                "telephone", telephone
        ));
    }

    // GET AUTHENTICATED USER
    private Utilisateur getAuthenticatedUser(
            Authentication authentication) {

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Utilisateur)) {
            return null;
        }

        return (Utilisateur) authentication.getPrincipal();
    }
}
