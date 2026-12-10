
package com.mines.waitless.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

import com.mines.waitless.entity.Service;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.repository.ServiceRepository;
import com.mines.waitless.repository.TicketRepository;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final ServiceRepository serviceRepository;

    public TicketController(
            TicketRepository ticketRepository,
            ServiceRepository serviceRepository) {

        this.ticketRepository = ticketRepository;
        this.serviceRepository = serviceRepository;
    }

    // CREATE A TICKET
    @PostMapping
    public ResponseEntity<?> createTicket(
            Authentication authentication,
            @RequestBody Map<String, String> request) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        String idService = request.get("idService");

        if (idService == null || idService.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Service ID is required"));
        }

        Service service = serviceRepository.findById(idService)
                .orElse(null);

        if (service == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Service not found"));
        }

        Ticket ticket = new Ticket();

        ticket.setNumero("TCK-" +
                UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase());

        ticket.setStatut("EN_ATTENTE");
        ticket.setHeureCreation(LocalDateTime.now());
        ticket.setTempsAttenteEstimee(
                service.getDureeMoyenneMinutes() == null
                        ? 0 : service.getDureeMoyenneMinutes()
        );

        ticket.setUtilisateur(utilisateur);
        ticket.setService(service);

        Ticket savedTicket = ticketRepository.save(ticket);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertTicketToMap(savedTicket));
    }

    // GET ALL MY TICKETS
    @GetMapping("/my")
    public ResponseEntity<?> getMyTickets(
            Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        List<Map<String, Object>> tickets =
                ticketRepository
                        .findByUtilisateur_IdOrderByHeureCreationDesc(
                                utilisateur.getId())
                        .stream()
                        .map(this::convertTicketToMap)
                        .toList();

        return ResponseEntity.ok(tickets);
    }

    // GET ONE TICKET BY NUMBER
    @GetMapping("/{numero}")
    public ResponseEntity<?> getTicketByNumero(
            @PathVariable String numero,
            Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        Ticket ticket = ticketRepository.findById(numero)
                .orElse(null);

        if (ticket == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Ticket not found"));
        }

        if (!ticket.getUtilisateur().getId()
                .equals(utilisateur.getId())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "You cannot access this ticket"));
        }

        return ResponseEntity.ok(convertTicketToMap(ticket));
    }

    // CANCEL MY TICKET
    @PutMapping("/{numero}/cancel")
    public ResponseEntity<?> cancelTicket(
            @PathVariable String numero,
            Authentication authentication) {

        Utilisateur utilisateur = getAuthenticatedUser(authentication);

        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "User not authenticated"));
        }

        Ticket ticket = ticketRepository.findById(numero)
                .orElse(null);

        if (ticket == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Ticket not found"));
        }

        if (!ticket.getUtilisateur().getId()
                .equals(utilisateur.getId())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "You cannot cancel this ticket"));
        }

        if ("APPELE".equals(ticket.getStatut())
                || "TERMINE".equals(ticket.getStatut())) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "This ticket can no longer be cancelled"
                    ));
        }

        ticket.setStatut("ANNULE");

        Ticket updatedTicket = ticketRepository.save(ticket);

        return ResponseEntity.ok(convertTicketToMap(updatedTicket));
    }

    // CONVERT TICKET TO JSON
    private Map<String, Object> convertTicketToMap(Ticket ticket) {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("numero", ticket.getNumero());
        result.put("statut", ticket.getStatut());
        result.put("heureCreation", ticket.getHeureCreation());
        result.put("heureAppel", ticket.getHeureAppel());
        result.put("heureFin", ticket.getHeureFin());
        result.put("tempsAttenteEstimee",
                ticket.getTempsAttenteEstimee());

        Map<String, Object> service = new LinkedHashMap<>();

        service.put("idService", ticket.getService().getIdService());
        service.put("nomService", ticket.getService().getNomService());

        result.put("service", service);

        return result;
    }

    // GET AUTHENTICATED USER FROM JWT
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
