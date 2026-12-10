package com.mines.waitless.controller;

import com.mines.waitless.dto.AppointmentRequest;
import com.mines.waitless.dto.AppointmentResponse;
import com.mines.waitless.entity.AppointmentStatus;
import com.mines.waitless.entity.RendezVous;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.RendezVousRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@PreAuthorize("hasRole('CLIENT')")
public class RendezVousController {

    private final RendezVousRepository rendezVousRepository;

    public RendezVousController(RendezVousRepository rendezVousRepository) {
        this.rendezVousRepository = rendezVousRepository;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> createAppointment(
            @AuthenticationPrincipal Utilisateur utilisateur,
            @Valid @RequestBody AppointmentRequest request) {

        LocalDate date;
        LocalTime start;
        LocalTime end;
        try {
            date = LocalDate.parse(request.dateRendezVous());
            start = LocalTime.parse(request.heureDebut());
            end = LocalTime.parse(request.heureFin());
        } catch (DateTimeParseException e) {
            throw ApiException.badRequest("Invalid date or time format. Use yyyy-MM-dd and HH:mm");
        }

        if (date.isBefore(LocalDate.now())) {
            throw ApiException.badRequest("Appointment date cannot be in the past");
        }
        if (!start.isBefore(end)) {
            throw ApiException.badRequest("End time must be after start time");
        }

        RendezVous rendezVous = new RendezVous();
        rendezVous.setDateRendezVous(date);
        rendezVous.setHeureDebut(start);
        rendezVous.setHeureFin(end);
        rendezVous.setStatut(AppointmentStatus.CONFIRMED);
        rendezVous.setUtilisateur(utilisateur);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AppointmentResponse.from(rendezVousRepository.save(rendezVous)));
    }

    @GetMapping("/my")
    public List<AppointmentResponse> getMyAppointments(
            @AuthenticationPrincipal Utilisateur utilisateur) {
        return rendezVousRepository
                .findByUtilisateur_IdOrderByDateRendezVousDescHeureDebutDesc(utilisateur.getId())
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public AppointmentResponse getAppointmentById(
            @PathVariable Integer id,
            @AuthenticationPrincipal Utilisateur utilisateur) {
        return AppointmentResponse.from(
                findOwnAppointment(id, utilisateur, "You cannot access this appointment"));
    }

    @PutMapping("/{id}/cancel")
    public AppointmentResponse cancelAppointment(
            @PathVariable Integer id,
            @AuthenticationPrincipal Utilisateur utilisateur) {

        RendezVous rendezVous =
                findOwnAppointment(id, utilisateur, "You cannot cancel this appointment");

        if (rendezVous.getStatut() == AppointmentStatus.CANCELLED) {
            throw ApiException.badRequest("Appointment is already cancelled");
        }

        rendezVous.setStatut(AppointmentStatus.CANCELLED);
        return AppointmentResponse.from(rendezVousRepository.save(rendezVous));
    }

    private RendezVous findOwnAppointment(
            Integer id, Utilisateur utilisateur, String forbiddenMessage) {
        RendezVous rendezVous = rendezVousRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Appointment not found"));
        if (!rendezVous.getUtilisateur().getId().equals(utilisateur.getId())) {
            throw ApiException.forbidden(forbiddenMessage);
        }
        return rendezVous;
    }
}
