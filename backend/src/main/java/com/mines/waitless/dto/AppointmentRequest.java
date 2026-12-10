package com.mines.waitless.dto;

import jakarta.validation.constraints.NotBlank;

public record AppointmentRequest(
        @NotBlank(message = "Date is required") String dateRendezVous,
        @NotBlank(message = "Start time is required") String heureDebut,
        @NotBlank(message = "End time is required") String heureFin) {
}
