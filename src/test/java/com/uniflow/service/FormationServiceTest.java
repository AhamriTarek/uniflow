package com.uniflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.uniflow.dto.FormationRequest;
import com.uniflow.entity.Etudiant;
import com.uniflow.entity.Formation;
import com.uniflow.entity.StatutInscription;
import com.uniflow.exception.ConflitException;
import com.uniflow.exception.RessourceIntrouvableException;
import com.uniflow.repository.FormationRepository;
import com.uniflow.repository.InscriptionRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormationServiceTest {

    @Mock FormationRepository repository;
    @Mock InscriptionRepository inscriptions;
    @InjectMocks FormationService service;

    private final FormationRequest req = new FormationRequest("DevOps", "desc", 40, 10);

    @Test
    void creerRefuseUnTitreExistant() {
        when(repository.existsByTitreIgnoreCase("DevOps")).thenReturn(true);
        assertThatThrownBy(() -> service.creer(req)).isInstanceOf(ConflitException.class);
    }

    @Test
    void creerEnregistre() {
        when(repository.existsByTitreIgnoreCase("DevOps")).thenReturn(false);
        when(repository.save(any(Formation.class))).thenAnswer(i -> i.getArgument(0));
        Formation f = service.creer(req);
        assertThat(f.getCapaciteMax()).isEqualTo(10);
        assertThat(f.getDureeHeures()).isEqualTo(40);
    }

    @Test
    void trouverAbsent() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.trouver(9L)).isInstanceOf(RessourceIntrouvableException.class);
    }

    @Test
    void modifierRefuseUnTitreDejaPris() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Formation()));
        when(repository.existsByTitreIgnoreCaseAndIdNot("DevOps", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.modifier(1L, req)).isInstanceOf(ConflitException.class);
    }

    @Test
    void modifierMetAJour() {
        Formation f = new Formation("Ancien", null, 1, 1);
        when(repository.findById(1L)).thenReturn(Optional.of(f));
        when(repository.save(f)).thenReturn(f);
        assertThat(service.modifier(1L, req).getTitre()).isEqualTo("DevOps");
    }

    @Test
    void supprimer() {
        Formation f = new Formation();
        when(repository.findById(1L)).thenReturn(Optional.of(f));
        service.supprimer(1L);
        verify(repository).delete(f);
    }

    @Test
    void listerParTitre() {
        service.lister("dev");
        verify(repository).findByTitreContainingIgnoreCaseOrderByTitreAsc("dev");
        when(repository.findAll()).thenReturn(List.of());
        assertThat(service.lister(null)).isEmpty();
    }

    @Test
    void etudiantsInscritsVerifieLExistence() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Formation()));
        when(inscriptions.findEtudiantsByFormationId(1L, StatutInscription.ANNULEE)).thenReturn(List.of(new Etudiant()));
        assertThat(service.etudiantsInscrits(1L)).hasSize(1);
        when(repository.findById(2L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.etudiantsInscrits(2L)).isInstanceOf(RessourceIntrouvableException.class);
    }
}
