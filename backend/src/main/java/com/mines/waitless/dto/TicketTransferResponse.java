package com.mines.waitless.dto;

import com.mines.waitless.entity.TicketStatus;
public record TicketTransferResponse(String message, String numero, String newService, TicketStatus statut) {
}
