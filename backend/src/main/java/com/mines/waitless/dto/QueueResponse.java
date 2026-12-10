package com.mines.waitless.dto;

import com.mines.waitless.entity.TicketStatus;
public record QueueResponse(String numero, TicketStatus statut, long position,
                            long personnesDevant, long tempsAttenteEstimee) {
}
