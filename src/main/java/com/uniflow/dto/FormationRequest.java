package com.uniflow.dto;

import jakarta.validation.constraints.*;

public record FormationRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String titre,

        @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
        String description,

        @NotNull(message = "La durée en heures est obligatoire")
        @Positive(message = "La durée en heures doit être strictement positive")
        Integer dureeHeures,

        @NotNull(message = "La capacité maximale est obligatoire")
        @Positive(message = "La capacité maximale doit être strictement positive")
        Integer capaciteMax) {
}
