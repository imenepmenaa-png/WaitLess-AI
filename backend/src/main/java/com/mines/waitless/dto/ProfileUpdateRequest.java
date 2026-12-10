package com.mines.waitless.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name is too long")
        String nomComplet,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email address")
        @Size(max = 150, message = "Email is too long")
        String email,
        @Size(max = 30, message = "Phone number is too long")
        String telephone) {
}
