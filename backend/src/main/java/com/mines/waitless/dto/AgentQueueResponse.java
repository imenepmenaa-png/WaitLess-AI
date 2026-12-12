package com.mines.waitless.dto;

import com.mines.waitless.entity.Ticket;
import com.mines.waitless.entity.TicketStatus;

import java.time.LocalDateTime;
import java.util.List;

public record AgentQueueResponse(List<Item> enCours, List<Item> enAttente) {

    public record Item(String numero, TicketStatus statut, String service,
                       boolean transfere, LocalDateTime heureEntree) {

        public static Item from(Ticket ticket) {
            return new Item(ticket.getNumero(), ticket.getStatut(), ticket.getService().getNomService(),
                    ticket.getEtapeCourante().isPrioritaire(), ticket.getEtapeCourante().getHeureEntree());
        }
    }
}
