
package com.mines.waitless.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.mines.waitless.entity.AgentGuichet;
import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.Service;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.repository.ServiceRepository;
import com.mines.waitless.repository.TicketRepository;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final GuichetRepository guichetRepository;
    private final TicketRepository ticketRepository;
    private final ServiceRepository serviceRepository;

    public AgentController(
            GuichetRepository guichetRepository,
            TicketRepository ticketRepository,
            ServiceRepository serviceRepository) {

        this.guichetRepository = guichetRepository;
        this.ticketRepository = ticketRepository;
        this.serviceRepository = serviceRepository;
    }

    private Guichet getAgentGuichet(Authentication authentication) {

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof AgentGuichet)) {
            return null;
        }

        AgentGuichet agent =
                (AgentGuichet) authentication.getPrincipal();

        return guichetRepository.findByAgent_Id(agent.getId())
                .orElse(null);
    }

    private ResponseEntity<?> error(String message, HttpStatus status) {
        return ResponseEntity.status(status)
                .body(Map.of("message", message));
    }

    private boolean ticketBelongsToGuichet(
            Ticket ticket, Guichet guichet) {

        return ticket.getGuichet() != null
                && ticket.getGuichet().getIdGuichet()
                .equals(guichet.getIdGuichet());
    }

    @PostMapping("/next/{idService}")
    public ResponseEntity<?> callNextTicket(
            Authentication authentication,
            @PathVariable String idService) {

        Guichet guichet = getAgentGuichet(authentication);

        if (guichet == null) {
            return error("Agent or assigned counter not found",
                    HttpStatus.FORBIDDEN);
        }

        if (!"OUVERT".equalsIgnoreCase(guichet.getStatut())) {
            return error("Counter is not open", HttpStatus.BAD_REQUEST);
        }

        if (!serviceRepository.existsById(idService)) {
            return error("Service not found", HttpStatus.NOT_FOUND);
        }

        Ticket ticket =
                ticketRepository
                .findFirstByService_IdServiceAndStatutOrderByHeureCreationAsc(
                        idService, "EN_ATTENTE");

        if (ticket == null) {
            return error("No waiting tickets", HttpStatus.NOT_FOUND);
        }

        ticket.setStatut("APPELE");
        ticket.setHeureAppel(LocalDateTime.now());
        ticket.setGuichet(guichet);

        ticketRepository.save(ticket);

        return ResponseEntity.ok(Map.of(
                "message", "Ticket called successfully",
                "numero", ticket.getNumero(),
                "statut", ticket.getStatut(),
                "heureAppel", ticket.getHeureAppel().toString(),
                "guichet", guichet.getNumero() == null
                        ? "" : guichet.getNumero()
        ));
    }

    @PutMapping("/tickets/{numero}/hold")
    public ResponseEntity<?> holdTicket(
            Authentication authentication,
            @PathVariable String numero) {

        Guichet guichet = getAgentGuichet(authentication);

        if (guichet == null) {
            return error("Agent or assigned counter not found",
                    HttpStatus.FORBIDDEN);
        }

        Ticket ticket = ticketRepository.findById(numero).orElse(null);

        if (ticket == null) {
            return error("Ticket not found", HttpStatus.NOT_FOUND);
        }

        if (!ticketBelongsToGuichet(ticket, guichet)) {
            return error("This ticket is not assigned to your counter",
                    HttpStatus.FORBIDDEN);
        }

        if (!"APPELE".equals(ticket.getStatut())) {
            return error("Only called tickets can be put on hold",
                    HttpStatus.BAD_REQUEST);
        }

        ticket.setStatut("EN_PAUSE");
        ticketRepository.save(ticket);

        return ResponseEntity.ok(Map.of(
                "message", "Ticket put on hold",
                "numero", ticket.getNumero(),
                "statut", ticket.getStatut()
        ));
    }

    @PutMapping("/tickets/{numero}/resume")
    public ResponseEntity<?> resumeTicket(
            Authentication authentication,
            @PathVariable String numero) {

        Guichet guichet = getAgentGuichet(authentication);

        if (guichet == null) {
            return error("Agent or assigned counter not found",
                    HttpStatus.FORBIDDEN);
        }

        Ticket ticket = ticketRepository.findById(numero).orElse(null);

        if (ticket == null) {
            return error("Ticket not found", HttpStatus.NOT_FOUND);
        }

        if (!ticketBelongsToGuichet(ticket, guichet)) {
            return error("This ticket is not assigned to your counter",
                    HttpStatus.FORBIDDEN);
        }

        if (!"EN_PAUSE".equals(ticket.getStatut())) {
            return error("Only tickets on hold can be resumed",
                    HttpStatus.BAD_REQUEST);
        }

        ticket.setStatut("APPELE");
        ticketRepository.save(ticket);

        return ResponseEntity.ok(Map.of(
                "message", "Ticket resumed",
                "numero", ticket.getNumero(),
                "statut", ticket.getStatut()
        ));
    }

    @PutMapping("/tickets/{numero}/complete")
    public ResponseEntity<?> completeTicket(
            Authentication authentication,
            @PathVariable String numero) {

        Guichet guichet = getAgentGuichet(authentication);

        if (guichet == null) {
            return error("Agent or assigned counter not found",
                    HttpStatus.FORBIDDEN);
        }

        Ticket ticket = ticketRepository.findById(numero).orElse(null);

        if (ticket == null) {
            return error("Ticket not found", HttpStatus.NOT_FOUND);
        }

        if (!ticketBelongsToGuichet(ticket, guichet)) {
            return error("This ticket is not assigned to your counter",
                    HttpStatus.FORBIDDEN);
        }

        if (!"APPELE".equals(ticket.getStatut())
                && !"EN_PAUSE".equals(ticket.getStatut())) {
            return error("Ticket cannot be completed",
                    HttpStatus.BAD_REQUEST);
        }

        ticket.setStatut("TERMINE");
        ticket.setHeureFin(LocalDateTime.now());

        ticketRepository.save(ticket);

        return ResponseEntity.ok(Map.of(
                "message", "Ticket completed successfully",
                "numero", ticket.getNumero(),
                "statut", ticket.getStatut()
        ));
    }

    @PutMapping("/tickets/{numero}/transfer")
    public ResponseEntity<?> transferTicket(
            Authentication authentication,
            @PathVariable String numero,
            @RequestBody Map<String, String> request) {

        Guichet guichet = getAgentGuichet(authentication);

        if (guichet == null) {
            return error("Agent or assigned counter not found",
                    HttpStatus.FORBIDDEN);
        }

        Ticket ticket = ticketRepository.findById(numero).orElse(null);

        if (ticket == null) {
            return error("Ticket not found", HttpStatus.NOT_FOUND);
        }

        if (!ticketBelongsToGuichet(ticket, guichet)) {
            return error("This ticket is not assigned to your counter",
                    HttpStatus.FORBIDDEN);
        }

        if (!"APPELE".equals(ticket.getStatut())
                && !"EN_PAUSE".equals(ticket.getStatut())) {
            return error("Ticket cannot be transferred",
                    HttpStatus.BAD_REQUEST);
        }

        String newServiceId = request.get("idService");

        if (newServiceId == null || newServiceId.isBlank()) {
            return error("New service ID is required",
                    HttpStatus.BAD_REQUEST);
        }

        Service newService =
                serviceRepository.findById(newServiceId).orElse(null);

        if (newService == null) {
            return error("New service not found", HttpStatus.NOT_FOUND);
        }

        ticket.setService(newService);
        ticket.setGuichet(null);
        ticket.setStatut("EN_ATTENTE");
        ticket.setHeureAppel(null);
        ticket.setHeureFin(null);
        ticket.setTempsAttenteEstimee(
                newService.getDureeMoyenneMinutes());

        ticketRepository.save(ticket);

        return ResponseEntity.ok(Map.of(
                "message", "Ticket transferred successfully",
                "numero", ticket.getNumero(),
                "newService", newService.getNomService(),
                "statut", ticket.getStatut()
        ));
    }
}
