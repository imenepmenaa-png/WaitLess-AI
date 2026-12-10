package com.mines.waitless.dto;

import com.mines.waitless.entity.Service;

public record ServiceResponse(String idService, String nomService, String description,
                              int dureeMoyenneMinutes, int priorite) {

    public static ServiceResponse from(Service service) {
        return new ServiceResponse(service.getIdService(), service.getNomService(),
                service.getDescription() == null ? "" : service.getDescription(),
                service.getDureeMoyenneMinutes() == null ? 0 : service.getDureeMoyenneMinutes(),
                service.getPriorite() == null ? 0 : service.getPriorite());
    }
}
