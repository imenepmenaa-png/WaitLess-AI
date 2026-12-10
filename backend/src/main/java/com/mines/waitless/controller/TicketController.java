package com.mines.waitless.controller;

import com.mines.waitless.dto.CreateTicketRequest;
import com.mines.waitless.dto.TicketResponse;
import com.mines.waitless.entity.Service;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.TicketStatus;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.ServiceRepository;
import com.mines.waitless.repository.TicketRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
@PreAuthorize("hasRole('CLIENT')")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final ServiceRepository serviceRepository;

    public TicketController(
            TicketRepository ticketRepository,
            ServiceRepository serviceRepository) {
        this.ticketRepository = ticketRepository;
        this.serviceRepository = serviceRepository;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @AuthenticationPrincipal Utilisateur utilisateur,
            @Valid @RequestBody CreateTicketRequest request) {

        Service service = serviceRepository.findById(request.idService())
                .filter(Service::isActif)
                .orElseThrow(() -> ApiException.notFound("Service not found"));

        Ticket ticket = new Ticket();
        ticket.setNumero("TCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        ticket.setStatut(TicketStatus.WAITING);
        ticket.setHeureCreation(LocalDateTime.now());
        ticket.setTempsAttenteEstimee(
                service.getDureeMoyenneMinutes() == null ? 0 : service.getDureeMoyenneMinutes());
        ticket.setUtilisateur(utilisateur);
        ticket.setService(service);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TicketResponse.from(ticketRepository.save(ticket)));
    }

    @GetMapping("/my")
    public List<TicketResponse> getMyTickets(@AuthenticationPrincipal Utilisateur utilisateur) {
        return ticketRepository
                .findByUtilisateur_IdOrderByHeureCreationDesc(utilisateur.getId())
                .stream()
                .map(TicketResponse::from)
                .toList();
    }

    @GetMapping("/{numero}")
    public TicketResponse getTicketByNumero(
            @PathVariable String numero,
            @AuthenticationPrincipal Utilisateur utilisateur) {
        return TicketResponse.from(
                findOwnTicket(numero, utilisateur, "You cannot access this ticket"));
    }

    @PutMapping("/{numero}/cancel")
    public TicketResponse cancelTicket(
            @PathVariable String numero,
            @AuthenticationPrincipal Utilisateur utilisateur) {

        Ticket ticket = findOwnTicket(numero, utilisateur, "You cannot cancel this ticket");

        if (EnumSet.of(TicketStatus.CALLED, TicketStatus.IN_PROGRESS, TicketStatus.COMPLETED)
                .contains(ticket.getStatut())) {
            throw ApiException.badRequest("This ticket can no longer be cancelled");
        }

        ticket.setStatut(TicketStatus.CANCELLED);
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    private Ticket findOwnTicket(String numero, Utilisateur utilisateur, String forbiddenMessage) {
        Ticket ticket = ticketRepository.findByNumero(numero)
                .orElseThrow(() -> ApiException.notFound("Ticket not found"));
        if (!ticket.getUtilisateur().getId().equals(utilisateur.getId())) {
            throw ApiException.forbidden(forbiddenMessage);
        }
        return ticket;
    }
}
