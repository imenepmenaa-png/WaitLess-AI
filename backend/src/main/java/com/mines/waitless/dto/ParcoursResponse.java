package com.mines.waitless.dto;

import com.mines.waitless.entity.EtapeParcours;
import com.mines.waitless.entity.EtapeStatus;

// Une étape du parcours d'un ticket, vue par le client.
// guichet : null tant que le client attend dans la file du service
public record ParcoursResponse(Integer ordre, String guichet, EtapeStatus statut) {

    public static ParcoursResponse from(EtapeParcours etape) {
        return new ParcoursResponse(etape.getOrdre(),
                etape.getGuichet() == null ? null : etape.getGuichet().getNumero(),
                etape.getStatut());
    }
}
