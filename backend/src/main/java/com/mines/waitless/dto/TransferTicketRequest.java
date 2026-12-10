package com.mines.waitless.dto;

import jakarta.validation.constraints.NotBlank;

public record TransferTicketRequest(
        @NotBlank(message = "New service ID is required") String idService) {
}
