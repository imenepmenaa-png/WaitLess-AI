package com.mines.waitless.dto;

public record TicketCalledResponse(String message, String numero, String statut,
                                   String heureAppel, String guichet) {
}
