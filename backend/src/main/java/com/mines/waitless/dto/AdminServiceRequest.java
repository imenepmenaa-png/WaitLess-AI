package com.mines.waitless.dto;

import jakarta.validation.constraints.*;

// idService facultatif à la création (généré si absent), ignoré en modification
public record AdminServiceRequest(
        @Pattern(regexp = "[A-Za-z0-9_-]{1,50}", message = "Service ID must be 1-50 letters, digits, - or _")
        String idService,
        @NotBlank(message = "Service name is required") @Size(max = 150, message = "Name is too long")
        String nomService,
        @Size(max = 255, message = "Description is too long") String description,
        @Positive(message = "Duration must be positive") Integer dureeMoyenneMinutes,
        Integer priorite,
        Integer organisationId,
        Boolean actif) {
}
