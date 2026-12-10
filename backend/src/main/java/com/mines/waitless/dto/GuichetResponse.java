package com.mines.waitless.dto;

import com.mines.waitless.entity.Guichet;

public record GuichetResponse(Integer idGuichet, String numero, String statut, String organisation) {

    public static GuichetResponse from(Guichet guichet) {
        return new GuichetResponse(guichet.getIdGuichet(),
                guichet.getNumero() == null ? "" : guichet.getNumero(),
                guichet.getStatut() == null ? "" : guichet.getStatut().name(),
                guichet.getOrganisation() == null ? "Not assigned" : guichet.getOrganisation().getNom());
    }
}
