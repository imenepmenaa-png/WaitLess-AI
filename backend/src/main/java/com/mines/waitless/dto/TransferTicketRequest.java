package com.mines.waitless.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// obligatoire est facultatif (vrai par défaut)
public record TransferTicketRequest(
        @NotNull(message = "Destination counter is required") Integer guichetId,
        @NotBlank(message = "Reason is required")
        @Size(max = 500, message = "Reason must not exceed 500 characters") String motif,
        Boolean obligatoire) {
}
