package com.mines.waitless.dto;

import com.mines.waitless.entity.TicketStatus;
import com.mines.waitless.entity.Ticket;

import java.time.LocalDateTime;

public record TicketResponse(String numero, TicketStatus statut, LocalDateTime heureCreation,
                             LocalDateTime heureAppel, LocalDateTime heureFin,
                             Integer tempsAttenteEstimee, ServiceSummary service) {

    public record ServiceSummary(String idService, String nomService) {
    }

    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(ticket.getNumero(), ticket.getStatut(), ticket.getHeureCreation(),
                ticket.getHeureAppel(), ticket.getHeureFin(), ticket.getTempsAttenteEstimee(),
                new ServiceSummary(ticket.getService().getIdService(),
                        ticket.getService().getNomService()));
    }
}
