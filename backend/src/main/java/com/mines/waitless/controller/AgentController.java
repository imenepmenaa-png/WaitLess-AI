package com.mines.waitless.controller;

import com.mines.waitless.dto.*;
import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.GuichetStatus;
import com.mines.waitless.entity.Service;
import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.TicketStatus;
import com.mines.waitless.entity.Utilisateur;
import com.mines.waitless.exception.ApiException;
import com.mines.waitless.repository.GuichetRepository;
import com.mines.waitless.repository.ServiceRepository;
import com.mines.waitless.repository.TicketRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.EnumSet;

@RestController
@RequestMapping("/api/agent")
@PreAuthorize("hasRole('AGENT')")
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

    @PostMapping("/next/{idService}")
    public TicketCalledResponse callNextTicket(
            @AuthenticationPrincipal Utilisateur agent,
            @PathVariable String idService) {

        Guichet guichet = getAgentGuichet(agent);

        if (guichet.getStatut() != GuichetStatus.OPEN) {
            throw ApiException.badRequest("Counter is not open");
        }
        if (!serviceRepository.existsById(idService)) {
            throw ApiException.notFound("Service not found");
        }

        Ticket ticket = ticketRepository
                .findFirstByService_IdServiceAndStatutOrderByHeureCreationAsc(idService, TicketStatus.WAITING);
        if (ticket == null) {
            throw ApiException.notFound("No waiting tickets");
        }

        ticket.setStatut(TicketStatus.CALLED);
        ticket.setHeureAppel(LocalDateTime.now());
        ticket.setGuichet(guichet);
        ticketRepository.save(ticket);

        return new TicketCalledResponse("Ticket called successfully", ticket.getNumero(),
                ticket.getStatut(), ticket.getHeureAppel().toString(),
                guichet.getNumero() == null ? "" : guichet.getNumero());
    }

    @PutMapping("/tickets/{numero}/hold")
    public TicketStatusResponse holdTicket(
            @AuthenticationPrincipal Utilisateur agent,
            @PathVariable String numero) {

        Ticket ticket = findCounterTicket(getAgentGuichet(agent), numero);
        if (ticket.getStatut() != TicketStatus.CALLED && ticket.getStatut() != TicketStatus.IN_PROGRESS) {
            throw ApiException.badRequest("Only called tickets can be put on hold");
        }

        return changeStatus(ticket, TicketStatus.ON_HOLD, "Ticket put on hold");
    }

    @PutMapping("/tickets/{numero}/resume")
    public TicketStatusResponse resumeTicket(
            @AuthenticationPrincipal Utilisateur agent,
            @PathVariable String numero) {

        Ticket ticket = findCounterTicket(getAgentGuichet(agent), numero);
        if (ticket.getStatut() != TicketStatus.ON_HOLD) {
            throw ApiException.badRequest("Only tickets on hold can be resumed");
        }

        return changeStatus(ticket, TicketStatus.CALLED, "Ticket resumed");
    }

    @PutMapping("/tickets/{numero}/complete")
    public TicketStatusResponse completeTicket(
            @AuthenticationPrincipal Utilisateur agent,
            @PathVariable String numero) {

        Ticket ticket = findCounterTicket(getAgentGuichet(agent), numero);
        if (!isInService(ticket)) {
            throw ApiException.badRequest("Ticket cannot be completed");
        }

        ticket.setHeureFin(LocalDateTime.now());
        return changeStatus(ticket, TicketStatus.COMPLETED, "Ticket completed successfully");
    }

    @PutMapping("/tickets/{numero}/transfer")
    public TicketTransferResponse transferTicket(
            @AuthenticationPrincipal Utilisateur agent,
            @PathVariable String numero,
            @Valid @RequestBody TransferTicketRequest request) {

        Ticket ticket = findCounterTicket(getAgentGuichet(agent), numero);
        if (!isInService(ticket)) {
            throw ApiException.badRequest("Ticket cannot be transferred");
        }

        Service newService = serviceRepository.findById(request.idService())
                .filter(Service::isActif)
                .orElseThrow(() -> ApiException.notFound("New service not found"));

        ticket.setService(newService);
        ticket.setGuichet(null);
        ticket.setStatut(TicketStatus.WAITING);
        ticket.setHeureAppel(null);
        ticket.setHeureFin(null);
        ticket.setTempsAttenteEstimee(newService.getDureeMoyenneMinutes());
        ticketRepository.save(ticket);

        return new TicketTransferResponse("Ticket transferred successfully",
                ticket.getNumero(), newService.getNomService(), ticket.getStatut());
    }

    private Guichet getAgentGuichet(Utilisateur agent) {
        return guichetRepository.findByAgent_Id(agent.getId())
                .orElseThrow(() -> ApiException.forbidden("Agent or assigned counter not found"));
    }

    // Le ticket doit être affecté au guichet de l'agent
    private Ticket findCounterTicket(Guichet guichet, String numero) {
        Ticket ticket = ticketRepository.findByNumero(numero)
                .orElseThrow(() -> ApiException.notFound("Ticket not found"));
        if (ticket.getGuichet() == null
                || !ticket.getGuichet().getIdGuichet().equals(guichet.getIdGuichet())) {
            throw ApiException.forbidden("This ticket is not assigned to your counter");
        }
        return ticket;
    }

    private boolean isInService(Ticket ticket) {
        return EnumSet.of(TicketStatus.CALLED, TicketStatus.IN_PROGRESS, TicketStatus.ON_HOLD)
                .contains(ticket.getStatut());
    }

    private TicketStatusResponse changeStatus(Ticket ticket, TicketStatus statut, String message) {
        ticket.setStatut(statut);
        ticketRepository.save(ticket);
        return new TicketStatusResponse(message, ticket.getNumero(), statut);
    }
}
