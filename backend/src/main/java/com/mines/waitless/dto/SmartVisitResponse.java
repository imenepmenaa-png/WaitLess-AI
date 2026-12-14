package com.mines.waitless.dto;

// tempsAttenteEstime et source sont null quand aucun guichet ne peut recevoir le client maintenant
public record SmartVisitResponse(String affluence, long personnesEnAttente, long guichetsOuverts,
                                 Long tempsAttenteEstime, String source, String conseil) {
}
