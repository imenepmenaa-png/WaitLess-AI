package com.mines.waitless.dto;

import com.mines.waitless.entity.Service;

public record AdminServiceResponse(String idService, String nomService, String description,
                                   Integer dureeMoyenneMinutes, Integer priorite,
                                   Integer organisationId, boolean actif) {

    public static AdminServiceResponse from(Service service) {
        return new AdminServiceResponse(service.getIdService(), service.getNomService(),
                service.getDescription(), service.getDureeMoyenneMinutes(), service.getPriorite(),
                service.getOrganisation() == null ? null : service.getOrganisation().getIdOrganisation(),
                service.isActif());
    }
}
