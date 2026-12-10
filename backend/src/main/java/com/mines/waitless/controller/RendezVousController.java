
package com.mines.waitless.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mines.waitless.entity.RendezVous;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.repository.RendezVousRepository;

@RestController
@RequestMapping("/api/appointments")
public class RendezVousController {

    private final RendezVousRepository rendezVousRepository;

    public RendezVousController(
            RendezVousRepository rendezVousRepository) {
        this.rendezVousRepository = rendezVousRepository;
    }

    // CREATE APPOINTMENT
    @PostMapping
    public ResponseEntity<?> createAppointment(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        try {
            String date = request.get("dateRendezVous");
            String debut = request.get("heureDebut");
            String fin = request.get("heureFin");

            if (date == null || debut == null || fin == null
                    || date.isBlank() || debut.isBlank() || fin.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Date, start time and end time are required"));
            }

            LocalDate appointmentDate = LocalDate.parse(date);
            LocalTime startTime = LocalTime.parse(debut);
            LocalTime endTime = LocalTime.parse(fin);

            if (appointmentDate.isBefore(LocalDate.now())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Appointment date cannot be in the past"));
            }

            if (!startTime.isBefore(endTime)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "End time must be after start time"));
            }

            RendezVous rendezVous = new RendezVous();

            rendezVous.setDateRendezVous(appointmentDate);
            rendezVous.setHeureDebut(startTime);
            rendezVous.setHeureFin(endTime);
            rendezVous.setStatut("CONFIRME");
            rendezVous.setUtilisateur(utilisateur);

            RendezVous saved =
                    rendezVousRepository.save(rendezVous);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertToMap(saved));

        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Invalid date or time format. Use yyyy-MM-dd and HH:mm"
                    ));
        }
    }

    // GET MY APPOINTMENTS
    @GetMapping("/my")
    public ResponseEntity<?> getMyAppointments(
            Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        List<Map<String, Object>> appointments =
                rendezVousRepository
                        .findByUtilisateur_IdOrderByDateRendezVousDescHeureDebutDesc(
                                utilisateur.getId())
                        .stream()
                        .map(this::convertToMap)
                        .toList();

        return ResponseEntity.ok(appointments);
    }

    // GET APPOINTMENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointmentById(
            @PathVariable Integer id,
            Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        RendezVous rendezVous =
                rendezVousRepository.findById(id).orElse(null);

        if (rendezVous == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Appointment not found"));
        }

        if (!rendezVous.getUtilisateur().getId()
                .equals(utilisateur.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "You cannot access this appointment"));
        }

        return ResponseEntity.ok(convertToMap(rendezVous));
    }

    // CANCEL APPOINTMENT
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(
            @PathVariable Integer id,
            Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        RendezVous rendezVous =
                rendezVousRepository.findById(id).orElse(null);

        if (rendezVous == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Appointment not found"));
        }

        if (!rendezVous.getUtilisateur().getId()
                .equals(utilisateur.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "You cannot cancel this appointment"));
        }

        if ("ANNULE".equals(rendezVous.getStatut())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Appointment is already cancelled"));
        }

        rendezVous.setStatut("ANNULE");

        RendezVous updated =
                rendezVousRepository.save(rendezVous);

        return ResponseEntity.ok(convertToMap(updated));
    }

    // CONVERT APPOINTMENT TO JSON
    private Map<String, Object> convertToMap(RendezVous rendezVous) {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("idRdv", rendezVous.getIdRdv());
        result.put("dateRendezVous", rendezVous.getDateRendezVous());
        result.put("heureDebut", rendezVous.getHeureDebut());
        result.put("heureFin", rendezVous.getHeureFin());
        result.put("statut", rendezVous.getStatut());

        return result;
    }

    // GET AUTHENTICATED USER
    private Utilisateur getAuthenticatedUser(
            Authentication authentication) {

        if (authentication == null
                || !(authentication.getPrincipal()
                        instanceof Utilisateur)) {
            return null;
        }

        return (Utilisateur) authentication.getPrincipal();
    }
}
