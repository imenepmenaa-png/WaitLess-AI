package com.mines.waitless.dto;

import jakarta.validation.constraints.*;

// motDePasse obligatoire à la création, facultatif en modification
public record AgentRequest(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name is too long")
        String nomComplet,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email address")
        @Size(max = 150, message = "Email is too long")
        String email,
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        String motDePasse,
        @Size(max = 50, message = "Matricule is too long") String matricule,
        Boolean actif) {
}
