package com.mines.waitless.dto;

public record QueueResponse(String numero, String statut, long position,
                            long personnesDevant, long tempsAttenteEstimee) {
}
