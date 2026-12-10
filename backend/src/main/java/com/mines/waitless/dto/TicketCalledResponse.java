package com.mines.waitless.dto;

import com.mines.waitless.entity.TicketStatus;
public record TicketCalledResponse(String message, String numero, TicketStatus statut,
                                   String heureAppel, String guichet) {
}
