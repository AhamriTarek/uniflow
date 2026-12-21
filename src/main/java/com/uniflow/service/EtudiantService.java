package com.uniflow.service;

import com.uniflow.dto.EtudiantRequest;
import com.uniflow.entity.Etudiant;
import com.uniflow.exception.ConflitException;
import com.uniflow.exception.RessourceIntrouvableException;
import com.uniflow.entity.StatutInscription;
import com.uniflow.repository.EtudiantRepository;
import com.uniflow.repository.InscriptionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository repository;
    private final InscriptionRepository inscriptions;

    public EtudiantService(EtudiantRepository repository, InscriptionRepository inscriptions) {
        this.repository = repository;
        this.inscriptions = inscriptions;
    }

    @Transactional(readOnly = true)
    public List<Etudiant> lister(String nom, String formation) {
        boolean avecNom = nom != null && !nom.isBlank();
        if (formation != null && !formation.isBlank()) {
            return inscriptions.findEtudiantsByTitreFormation(formation.trim(), StatutInscription.ANNULEE).stream()
                    .filter(e -> !avecNom || e.getNom().toLowerCase().contains(nom.trim().toLowerCase()))
                    .toList();
        }
        if (!avecNom) {
            return repository.findAll();
        }
        return repository.findByNomContainingIgnoreCaseOrderByNomAscPrenomAsc(nom.trim());
    }

    @Transactional(readOnly = true)
    public Etudiant trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable : id " + id));
    }

    public Etudiant creer(EtudiantRequest req) {
        if (repository.existsByEmailIgnoreCase(req.email())) {
            throw new ConflitException("Un étudiant avec l'email " + req.email() + " existe déjà");
        }
        return repository.save(new Etudiant(req.nom(), req.prenom(), req.email(), req.dateNaissance()));
    }

    public Etudiant modifier(Long id, EtudiantRequest req) {
        Etudiant e = trouver(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(req.email(), id)) {
            throw new ConflitException("Un étudiant avec l'email " + req.email() + " existe déjà");
        }
        e.setNom(req.nom());
        e.setPrenom(req.prenom());
        e.setEmail(req.email());
        e.setDateNaissance(req.dateNaissance());
        return repository.save(e);
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
        repository.flush();
    }
}
