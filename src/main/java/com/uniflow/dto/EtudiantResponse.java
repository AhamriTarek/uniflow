package com.uniflow.dto;

import com.uniflow.entity.Etudiant;
import java.time.LocalDate;

public record EtudiantResponse(Long id, String nom, String prenom, String email, LocalDate dateNaissance) {

    public static EtudiantResponse de(Etudiant e) {
        return new EtudiantResponse(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.getDateNaissance());
    }
}
