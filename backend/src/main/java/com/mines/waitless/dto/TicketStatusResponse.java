package com.mines.waitless.dto;

import com.mines.waitless.entity.TicketStatus;
public record TicketStatusResponse(String message, String numero, TicketStatus statut) {
}
