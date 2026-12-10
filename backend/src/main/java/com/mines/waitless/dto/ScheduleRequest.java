package com.mines.waitless.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

// Une pause se représente par deux plages le même jour (ex. 08:00-12:00 et 13:00-17:00)
public record ScheduleRequest(
        @NotBlank(message = "Service ID is required") String serviceId,
        @NotNull(message = "Day is required (MONDAY to SUNDAY)") DayOfWeek jour,
        @NotNull(message = "Start time is required") LocalTime heureDebut,
        @NotNull(message = "End time is required") LocalTime heureFin) {
}
