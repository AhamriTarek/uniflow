package com.uniflow.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "formation", uniqueConstraints = @UniqueConstraint(name = "uk_formation_titre", columnNames = "titre"))
public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Column(name = "duree_heures", nullable = false)
    private int dureeHeures;

    @Column(name = "capacite_max", nullable = false)
    private int capaciteMax;

    public Formation() {
    }

    public Formation(String titre, String description, int dureeHeures, int capaciteMax) {
        this.titre = titre;
        this.description = description;
        this.dureeHeures = dureeHeures;
        this.capaciteMax = capaciteMax;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getDureeHeures() { return dureeHeures; }
    public void setDureeHeures(int dureeHeures) { this.dureeHeures = dureeHeures; }
    public int getCapaciteMax() { return capaciteMax; }
    public void setCapaciteMax(int capaciteMax) { this.capaciteMax = capaciteMax; }
}
