package com.mines.waitless.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssistantRequest(
        @NotBlank(message = "Text is required")
        @Size(max = 300, message = "Text must not exceed 300 characters") String texte) {
}
