package com.uniflow.service;

import com.uniflow.dto.FormationRequest;
import com.uniflow.entity.Etudiant;
import com.uniflow.entity.Formation;
import com.uniflow.entity.StatutInscription;
import com.uniflow.exception.ConflitException;
import com.uniflow.exception.RessourceIntrouvableException;
import com.uniflow.repository.FormationRepository;
import com.uniflow.repository.InscriptionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FormationService {

    private final FormationRepository repository;
    private final InscriptionRepository inscriptions;

    public FormationService(FormationRepository repository, InscriptionRepository inscriptions) {
        this.repository = repository;
        this.inscriptions = inscriptions;
    }

    @Transactional(readOnly = true)
    public List<Formation> lister(String titre) {
        if (titre == null || titre.isBlank()) {
            return repository.findAll();
        }
        return repository.findByTitreContainingIgnoreCaseOrderByTitreAsc(titre.trim());
    }

    @Transactional(readOnly = true)
    public Formation trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Formation introuvable : id " + id));
    }

    public Formation creer(FormationRequest req) {
        if (repository.existsByTitreIgnoreCase(req.titre())) {
            throw new ConflitException("Une formation intitulée « " + req.titre() + " » existe déjà");
        }
        return repository.save(new Formation(req.titre(), req.description(), req.dureeHeures(), req.capaciteMax()));
    }

    public Formation modifier(Long id, FormationRequest req) {
        Formation f = trouver(id);
        if (repository.existsByTitreIgnoreCaseAndIdNot(req.titre(), id)) {
            throw new ConflitException("Une formation intitulée « " + req.titre() + " » existe déjà");
        }
        f.setTitre(req.titre());
        f.setDescription(req.description());
        f.setDureeHeures(req.dureeHeures());
        f.setCapaciteMax(req.capaciteMax());
        return repository.save(f);
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }

    @Transactional(readOnly = true)
    public List<Etudiant> etudiantsInscrits(Long id) {
        trouver(id);
        return inscriptions.findEtudiantsByFormationId(id, StatutInscription.ANNULEE);
    }
}
