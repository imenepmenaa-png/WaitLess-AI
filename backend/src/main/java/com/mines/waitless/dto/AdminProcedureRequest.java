package com.mines.waitless.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

// L'ordre des étapes est celui de la liste. Un id existant modifie l'élément ; un élément absent est supprimé.
public record AdminProcedureRequest(
        @NotBlank(message = "Procedure name is required") @Size(max = 150, message = "Name is too long")
        String nom,
        @Size(max = 255, message = "Description is too long") String description,
        @Positive(message = "Duration must be positive") Integer dureeEstimee,
        @NotBlank(message = "Service ID is required") String serviceId,
        Boolean actif,
        List<@Valid @NotNull Step> etapes,
        List<@Valid @NotNull Document> documentsRequis) {

    public record Step(
            Integer id,
            @NotBlank(message = "Step label is required") @Size(max = 255, message = "Label is too long")
            String libelle,
            @Positive(message = "Duration must be positive") Integer dureeEstimee,
            Integer guichetId) {
    }

    public record Document(
            Integer id,
            @NotBlank(message = "Document name is required") @Size(max = 150, message = "Name is too long")
            String nom,
            @Size(max = 500, message = "Description is too long") String description,
            Boolean obligatoire,
            Boolean signatureRequise,
            Boolean cachetRequis) {
    }
}
