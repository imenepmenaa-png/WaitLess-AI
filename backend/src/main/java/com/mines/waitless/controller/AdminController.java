package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.entity.Organisation;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.repository.OrganisationRepository;
import com.mines.waitless.repository.UtilisateurRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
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

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return utilisateurRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/users/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return UserResponse.from(findUser(id));
    }

    @DeleteMapping("/users/{id}")
    public MessageResponse deleteUser(
            @AuthenticationPrincipal Utilisateur admin,
            @PathVariable Long id) {
        Utilisateur user = findUser(id);
        if (user.getId().equals(admin.getId())) {
            throw ApiException.badRequest("You cannot delete your own account");
        }
        utilisateurRepository.delete(user);
        return new MessageResponse("User deleted successfully");
    }

    @GetMapping("/organisations")
    public List<OrganisationResponse> getAllOrganisations() {
        return organisationRepository.findAll().stream().map(OrganisationResponse::from).toList();
    }

    @PostMapping("/organisations")
    public ResponseEntity<OrganisationSavedResponse> createOrganisation(
            @Valid @RequestBody OrganisationRequest request) {
        Organisation saved = save(new Organisation(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new OrganisationSavedResponse(
                "Organisation created successfully", saved.getIdOrganisation(), saved.getNom()));
    }

    @PutMapping("/organisations/{id}")
    public OrganisationSavedResponse updateOrganisation(
            @PathVariable Integer id,
            @Valid @RequestBody OrganisationRequest request) {
        Organisation organisation = organisationRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Organisation not found"));
        Organisation updated = save(organisation, request);
        return new OrganisationSavedResponse(
                "Organisation updated successfully", updated.getIdOrganisation(), updated.getNom());
    }

    @GetMapping("/guichets")
    public List<GuichetResponse> getAllGuichets() {
        return guichetRepository.findAll().stream().map(GuichetResponse::from).toList();
    }

    private Utilisateur findUser(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found"));
    }

    private Organisation save(Organisation organisation, OrganisationRequest request) {
        organisation.setNom(request.nom());
        organisation.setAdresse(request.adresse());
        organisation.setTelephone(request.telephone());
        return organisationRepository.save(organisation);
    }
}
