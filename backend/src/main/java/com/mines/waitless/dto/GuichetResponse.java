package com.mines.waitless.dto;

import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.Service;

import java.util.List;

public record GuichetResponse(Integer idGuichet, String numero, String statut, String organisation,
                              Integer organisationId, boolean actif, List<String> serviceIds, Agent agent) {

    public record Agent(Long id, String nomComplet) {
    }

    public static GuichetResponse from(Guichet guichet) {
        return new GuichetResponse(guichet.getIdGuichet(),
                guichet.getNumero() == null ? "" : guichet.getNumero(),
                guichet.getStatut() == null ? "" : guichet.getStatut().name(),
                guichet.getOrganisation() == null ? "Not assigned" : guichet.getOrganisation().getNom(),
                guichet.getOrganisation() == null ? null : guichet.getOrganisation().getIdOrganisation(),
                guichet.isActif(),
                guichet.getServices().stream().map(Service::getIdService).sorted().toList(),
                guichet.getAgent() == null ? null
                        : new Agent(guichet.getAgent().getId(), guichet.getAgent().getNomComplet()));
    }
}
