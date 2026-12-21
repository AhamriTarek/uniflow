package com.uniflow.dto;

import com.uniflow.entity.Formation;

public record FormationResponse(Long id, String titre, String description, int dureeHeures, int capaciteMax) {

    public static FormationResponse de(Formation f) {
        return new FormationResponse(f.getId(), f.getTitre(), f.getDescription(), f.getDureeHeures(), f.getCapaciteMax());
    }
}
