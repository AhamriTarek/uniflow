package com.uniflow.dto;

import com.uniflow.entity.Inscription;
import com.uniflow.entity.StatutInscription;
import java.time.LocalDate;

public record InscriptionResponse(Long id, Long etudiantId, String etudiantNom, Long formationId,
                                  String formationTitre, LocalDate dateInscription, StatutInscription statut) {

    public static InscriptionResponse de(Inscription i) {
        return new InscriptionResponse(i.getId(), i.getEtudiant().getId(),
                i.getEtudiant().getPrenom() + " " + i.getEtudiant().getNom(),
                i.getFormation().getId(), i.getFormation().getTitre(), i.getDateInscription(), i.getStatut());
    }
}
