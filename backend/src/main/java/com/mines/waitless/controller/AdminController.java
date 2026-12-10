
package com.mines.waitless.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mines.waitless.entity.Administrateur;
import com.mines.waitless.entity.Citoyen;
import com.mines.waitless.entity.Organisation;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.repository.OrganisationRepository;
import com.mines.waitless.repository.UtilisateurRepository;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UtilisateurRepository utilisateurRepository;
    private final OrganisationRepository organisationRepository;
    private final GuichetRepository guichetRepository;

    public AdminController(
            UtilisateurRepository utilisateurRepository,
            OrganisationRepository organisationRepository,
            GuichetRepository guichetRepository) {

        this.utilisateurRepository = utilisateurRepository;
        this.organisationRepository = organisationRepository;
        this.guichetRepository = guichetRepository;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null
                && authentication.getPrincipal() instanceof Administrateur;
    }

    private ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Administrator access required"));
    }

    private Map<String, Object> userToMap(Utilisateur user) {

        String telephone = "";

        if (user instanceof Citoyen citoyen
                && citoyen.getTelephone() != null) {
            telephone = citoyen.getTelephone();
        }

        return Map.of(
                "id", user.getId(),
                "nomComplet", user.getNomComplet(),
                "email", user.getEmail(),
                "type", user.getClass().getSimpleName().toUpperCase(),
                "telephone", telephone
        );
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(Authentication authentication) {

        if (!isAdmin(authentication)) {
            return forbidden();
        }

        List<Map<String, Object>> users =
                utilisateurRepository.findAll()
                        .stream()
                        .map(this::userToMap)
                        .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(
            Authentication authentication,
            @PathVariable Long id) {

        if (!isAdmin(authentication)) {
            return forbidden();
        }

        Utilisateur user =
                utilisateurRepository.findById(id).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found"));
        }

        return ResponseEntity.ok(userToMap(user));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(
            Authentication authentication,
            @PathVariable Long id) {

        if (!isAdmin(authentication)) {
            return forbidden();
        }

        Utilisateur user =
                utilisateurRepository.findById(id).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "User not found"));
        }

        Administrateur admin =
                (Administrateur) authentication.getPrincipal();

        if (user.getId().equals(admin.getId())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "You cannot delete your own account"));
        }

        utilisateurRepository.delete(user);

        return ResponseEntity.ok(
                Map.of("message", "User deleted successfully"));
    }

    @GetMapping("/organisations")
    public ResponseEntity<?> getAllOrganisations(
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return forbidden();
        }

        return ResponseEntity.ok(organisationRepository.findAll());
    }

    @PostMapping("/organisations")
    public ResponseEntity<?> createOrganisation(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        if (!isAdmin(authentication)) {
            return forbidden();
        }

        String nom = request.get("nom");
        String adresse = request.get("adresse");
        String telephone = request.get("telephone");

        if (nom == null || nom.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Organisation name is required"));
        }

        Organisation organisation = new Organisation();
        organisation.setNom(nom);
        organisation.setAdresse(adresse);
        organisation.setTelephone(telephone);

        Organisation saved =
                organisationRepository.save(organisation);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "message", "Organisation created successfully",
                        "idOrganisation", saved.getIdOrganisation(),
                        "nom", saved.getNom()
                ));
    }

    @PutMapping("/organisations/{id}")
    public ResponseEntity<?> updateOrganisation(
            Authentication authentication,
            @PathVariable Integer id,
            @RequestBody Map<String, String> request) {

        if (!isAdmin(authentication)) {
            return forbidden();
        }

        Organisation organisation =
                organisationRepository.findById(id).orElse(null);

        if (organisation == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Organisation not found"));
        }

        String nom = request.get("nom");

        if (nom == null || nom.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Organisation name is required"));
        }

        organisation.setNom(nom);
        organisation.setAdresse(request.get("adresse"));
        organisation.setTelephone(request.get("telephone"));

        Organisation updated =
                organisationRepository.save(organisation);

        return ResponseEntity.ok(Map.of(
                "message", "Organisation updated successfully",
                "idOrganisation", updated.getIdOrganisation(),
                "nom", updated.getNom()
        ));
    }

    @GetMapping("/guichets")
    public ResponseEntity<?> getAllGuichets(
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return forbidden();
        }

        List<Map<String, Object>> guichets =
                guichetRepository.findAll().stream()
                        .map(guichet -> Map.<String, Object>of(
                                "idGuichet", guichet.getIdGuichet(),
                                "numero", guichet.getNumero() == null
                                        ? "" : guichet.getNumero(),
                                "statut", guichet.getStatut() == null
                                        ? "" : guichet.getStatut(),
                                "organisation",
                                guichet.getOrganisation() == null
                                        ? "Not assigned"
                                        : guichet.getOrganisation().getNom()
                        ))
                        .toList();

        return ResponseEntity.ok(guichets);
    }
}
