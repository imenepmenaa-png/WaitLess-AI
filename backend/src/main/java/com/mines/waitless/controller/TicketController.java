package com.mines.waitless.controller;

import com.mines.waitless.dto.CreateTicketRequest;
import com.mines.waitless.dto.TicketResponse;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.TicketRepository;
import com.mines.waitless.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@PreAuthorize("hasRole('CLIENT')")
public class TicketController {

    private final TicketRepository ticketRepository;
    private final TicketService ticketService;

    public TicketController(TicketRepository ticketRepository, TicketService ticketService) {
        this.ticketRepository = ticketRepository;
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @AuthenticationPrincipal Utilisateur utilisateur,
            @Valid @RequestBody CreateTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ticketService.create(utilisateur, request.idService()));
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
        return ticketService.cancel(utilisateur, numero);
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
