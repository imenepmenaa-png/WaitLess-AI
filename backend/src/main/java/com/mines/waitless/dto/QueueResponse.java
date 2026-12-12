package com.mines.waitless.dto;

import com.mines.waitless.entity.TicketStatus;

// guichet : numéro du guichet où se rendre (null tant que le client n'est affecté à aucun)
public record QueueResponse(String numero, TicketStatus statut, long position,
                            long personnesDevant, long tempsAttenteEstimee, String guichet) {
}
