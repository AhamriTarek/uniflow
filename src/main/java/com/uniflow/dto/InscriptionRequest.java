package com.uniflow.dto;

import com.uniflow.entity.StatutInscription;
import jakarta.validation.constraints.NotNull;

public record InscriptionRequest(
        @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
        Long etudiantId,

        @NotNull(message = "L'identifiant de la formation est obligatoire")
        Long formationId,

        StatutInscription statut) {
}
