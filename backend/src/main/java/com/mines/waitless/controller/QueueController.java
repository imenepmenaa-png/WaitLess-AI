package com.mines.waitless.controller;

import com.mines.waitless.dto.QueueResponse;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.TicketStatus;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.TicketRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/queue")
@PreAuthorize("hasRole('CLIENT')")
public class QueueController {

    private final TicketRepository ticketRepository;

    public QueueController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/{numero}")
    public QueueResponse getQueueInformation(
            @PathVariable String numero,
            @AuthenticationPrincipal Utilisateur utilisateur) {

        Ticket ticket = ticketRepository.findByNumero(numero)
                .orElseThrow(() -> ApiException.notFound("Ticket not found"));

        if (!ticket.getUtilisateur().getId().equals(utilisateur.getId())) {
            throw ApiException.forbidden("You cannot access this ticket");
        }

        TicketStatus statut = ticket.getStatut();

        if (statut != TicketStatus.WAITING) {
            return new QueueResponse(ticket.getNumero(), statut, 0, 0, 0);
        }

        long personnesDevant = ticketRepository
                .countByService_IdServiceAndStatutAndHeureCreationBefore(
                        ticket.getService().getIdService(),
                        TicketStatus.WAITING,
                        ticket.getHeureCreation());

        int dureeMoyenne = ticket.getService().getDureeMoyenneMinutes() == null
                ? 0 : ticket.getService().getDureeMoyenneMinutes();

        return new QueueResponse(ticket.getNumero(), statut,
                personnesDevant + 1, personnesDevant, personnesDevant * dureeMoyenne);
    }
}
