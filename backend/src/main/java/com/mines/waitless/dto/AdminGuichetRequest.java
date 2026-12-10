package com.mines.waitless.dto;

import com.mines.waitless.entity.GuichetStatus;
import jakarta.validation.constraints.*;

import java.util.Set;

public record AdminGuichetRequest(
        @NotBlank(message = "Counter number is required") @Size(max = 30, message = "Number is too long")
        String numero,
        @NotNull(message = "Organisation is required") Integer organisationId,
        GuichetStatus statut,
        Set<@NotBlank String> serviceIds,
        Boolean actif) {
}
