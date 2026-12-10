package com.mines.waitless.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTicketRequest(
        @NotBlank(message = "Service ID is required") String idService) {
}
