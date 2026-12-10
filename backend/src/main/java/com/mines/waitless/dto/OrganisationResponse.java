package com.mines.waitless.dto;

import com.mines.waitless.entity.Organisation;

public record OrganisationResponse(Integer idOrganisation, String nom, String adresse, String telephone) {

    public static OrganisationResponse from(Organisation organisation) {
        return new OrganisationResponse(organisation.getIdOrganisation(), organisation.getNom(),
                organisation.getAdresse(), organisation.getTelephone());
    }
}
