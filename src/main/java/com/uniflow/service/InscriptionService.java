package com.uniflow.service;

import com.uniflow.dto.InscriptionRequest;
import com.uniflow.dto.InscriptionResponse;
import com.uniflow.entity.Etudiant;
import com.uniflow.entity.Formation;
import com.uniflow.entity.Inscription;
import com.uniflow.entity.StatutInscription;
import com.uniflow.exception.ConflitException;
import com.uniflow.exception.RessourceIntrouvableException;
import com.uniflow.repository.EtudiantRepository;
import com.uniflow.repository.FormationRepository;
import com.uniflow.repository.InscriptionRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InscriptionService {

    private final InscriptionRepository inscriptions;
    private final EtudiantRepository etudiants;
    private final FormationRepository formations;

    public InscriptionService(InscriptionRepository inscriptions, EtudiantRepository etudiants,
                              FormationRepository formations) {
        this.inscriptions = inscriptions;
        this.etudiants = etudiants;
        this.formations = formations;
    }

    @Transactional(readOnly = true)
    public List<InscriptionResponse> lister() {
        return inscriptions.findAll().stream().map(InscriptionResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public InscriptionResponse trouver(Long id) {
        return InscriptionResponse.de(chercher(id));
    }

    public InscriptionResponse creer(InscriptionRequest req) {
        Etudiant etudiant = etudiants.findById(req.etudiantId())
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable : id " + req.etudiantId()));
        Formation formation = formations.findById(req.formationId())
                .orElseThrow(() -> new RessourceIntrouvableException("Formation introuvable : id " + req.formationId()));
        if (inscriptions.existsByEtudiantIdAndFormationId(etudiant.getId(), formation.getId())) {
            throw new ConflitException("L'étudiant " + etudiant.getId() + " est déjà inscrit à la formation "
                    + formation.getId());
        }
        StatutInscription statut = req.statut() == null ? StatutInscription.EN_ATTENTE : req.statut();
        if (statut != StatutInscription.ANNULEE) {
            verifierPlaces(formation);
        }
        return InscriptionResponse.de(
                inscriptions.save(new Inscription(etudiant, formation, LocalDate.now(), statut)));
    }

    /** Modifie le statut (et éventuellement l'étudiant / la formation) d'une inscription. */
    public InscriptionResponse modifier(Long id, InscriptionRequest req) {
        Inscription ins = chercher(id);
        Etudiant etudiant = etudiants.findById(req.etudiantId())
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable : id " + req.etudiantId()));
        Formation formation = formations.findById(req.formationId())
                .orElseThrow(() -> new RessourceIntrouvableException("Formation introuvable : id " + req.formationId()));
        boolean couple = !ins.getEtudiant().getId().equals(etudiant.getId())
                || !ins.getFormation().getId().equals(formation.getId());
        if (couple && inscriptions.existsByEtudiantIdAndFormationId(etudiant.getId(), formation.getId())) {
            throw new ConflitException("L'étudiant " + etudiant.getId() + " est déjà inscrit à la formation "
                    + formation.getId());
        }
        StatutInscription statut = req.statut() == null ? ins.getStatut() : req.statut();
        boolean occupeUnePlace = statut != StatutInscription.ANNULEE;
        boolean occupaitUnePlace = ins.getStatut() != StatutInscription.ANNULEE
                && ins.getFormation().getId().equals(formation.getId());
        if (occupeUnePlace && !occupaitUnePlace) {
            verifierPlaces(formation);
        }
        ins.setEtudiant(etudiant);
        ins.setFormation(formation);
        ins.setStatut(statut);
        return InscriptionResponse.de(inscriptions.save(ins));
    }

    public void supprimer(Long id) {
        inscriptions.delete(chercher(id));
    }

    private Inscription chercher(Long id) {
        return inscriptions.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Inscription introuvable : id " + id));
    }

    private void verifierPlaces(Formation formation) {
        long occupees = inscriptions.countByFormationIdAndStatutNot(formation.getId(), StatutInscription.ANNULEE);
        if (occupees >= formation.getCapaciteMax()) {
            throw new ConflitException("La formation « " + formation.getTitre() + " » est pleine ("
                    + formation.getCapaciteMax() + " places)");
        }
    }
}
