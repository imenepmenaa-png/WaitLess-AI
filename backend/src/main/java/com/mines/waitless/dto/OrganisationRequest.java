package com.mines.waitless.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrganisationRequest(
        @NotBlank(message = "Organisation name is required") @Size(max = 150, message = "Name is too long")
        String nom,
        @Size(max = 255, message = "Address is too long") String adresse,
        @Size(max = 30, message = "Phone number is too long") String telephone) {
}
