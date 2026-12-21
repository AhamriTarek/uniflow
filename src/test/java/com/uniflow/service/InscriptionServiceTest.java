package com.uniflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.uniflow.dto.InscriptionRequest;
import com.uniflow.dto.InscriptionResponse;
import com.uniflow.entity.*;
import com.uniflow.exception.ConflitException;
import com.uniflow.exception.RessourceIntrouvableException;
import com.uniflow.repository.EtudiantRepository;
import com.uniflow.repository.FormationRepository;
import com.uniflow.repository.InscriptionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InscriptionServiceTest {

    @Mock InscriptionRepository inscriptions;
    @Mock EtudiantRepository etudiants;
    @Mock FormationRepository formations;
    @InjectMocks InscriptionService service;

    Etudiant etudiant;
    Formation formation;

    @BeforeEach
    void init() {
        etudiant = new Etudiant("Dupont", "Jean", "j@x.fr", LocalDate.of(2000, 1, 1));
        etudiant.setId(1L);
        formation = new Formation("DevOps", "d", 40, 2);
        formation.setId(10L);
    }

    private void existent() {
        when(etudiants.findById(1L)).thenReturn(Optional.of(etudiant));
        when(formations.findById(10L)).thenReturn(Optional.of(formation));
    }

    @Test
    void creerParDefautEnAttente() {
        existent();
        when(inscriptions.existsByEtudiantIdAndFormationId(1L, 10L)).thenReturn(false);
        when(inscriptions.countByFormationIdAndStatutNot(10L, StatutInscription.ANNULEE)).thenReturn(1L);
        when(inscriptions.save(any(Inscription.class))).thenAnswer(i -> i.getArgument(0));
        InscriptionResponse r = service.creer(new InscriptionRequest(1L, 10L, null));
        assertThat(r.statut()).isEqualTo(StatutInscription.EN_ATTENTE);
        assertThat(r.formationTitre()).isEqualTo("DevOps");
    }

    @Test
    void creerRefuseSiFormationPleine() {
        existent();
        when(inscriptions.existsByEtudiantIdAndFormationId(1L, 10L)).thenReturn(false);
        when(inscriptions.countByFormationIdAndStatutNot(10L, StatutInscription.ANNULEE)).thenReturn(2L);
        assertThatThrownBy(() -> service.creer(new InscriptionRequest(1L, 10L, null)))
                .isInstanceOf(ConflitException.class).hasMessageContaining("pleine");
        verify(inscriptions, never()).save(any());
    }

    @Test
    void creerRefuseUnDoublon() {
        existent();
        when(inscriptions.existsByEtudiantIdAndFormationId(1L, 10L)).thenReturn(true);
        assertThatThrownBy(() -> service.creer(new InscriptionRequest(1L, 10L, null)))
                .isInstanceOf(ConflitException.class);
    }

    @Test
    void creerEtudiantInconnu() {
        when(etudiants.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.creer(new InscriptionRequest(1L, 10L, null)))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    @Test
    void creerFormationInconnue() {
        when(etudiants.findById(1L)).thenReturn(Optional.of(etudiant));
        when(formations.findById(10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.creer(new InscriptionRequest(1L, 10L, null)))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    @Test
    void creerAnnuleeNeVerifiePasLaCapacite() {
        existent();
        when(inscriptions.existsByEtudiantIdAndFormationId(1L, 10L)).thenReturn(false);
        when(inscriptions.save(any(Inscription.class))).thenAnswer(i -> i.getArgument(0));
        service.creer(new InscriptionRequest(1L, 10L, StatutInscription.ANNULEE));
        verify(inscriptions, never()).countByFormationIdAndStatutNot(any(), any());
    }

    @Test
    void modifierReactiverUneInscriptionAnnuleeDansUneFormationPleine() {
        Inscription ins = new Inscription(etudiant, formation, LocalDate.now(), StatutInscription.ANNULEE);
        when(inscriptions.findById(7L)).thenReturn(Optional.of(ins));
        existent();
        when(inscriptions.countByFormationIdAndStatutNot(10L, StatutInscription.ANNULEE)).thenReturn(2L);
        assertThatThrownBy(() -> service.modifier(7L, new InscriptionRequest(1L, 10L, StatutInscription.VALIDEE)))
                .isInstanceOf(ConflitException.class);
    }

    @Test
    void modifierValideUneInscriptionDeja() {
        Inscription ins = new Inscription(etudiant, formation, LocalDate.now(), StatutInscription.EN_ATTENTE);
        when(inscriptions.findById(7L)).thenReturn(Optional.of(ins));
        existent();
        when(inscriptions.save(ins)).thenReturn(ins);
        InscriptionResponse r = service.modifier(7L, new InscriptionRequest(1L, 10L, StatutInscription.VALIDEE));
        assertThat(r.statut()).isEqualTo(StatutInscription.VALIDEE);
        verify(inscriptions, never()).countByFormationIdAndStatutNot(any(), any());
    }

    @Test
    void supprimerEtTrouver() {
        Inscription ins = new Inscription(etudiant, formation, LocalDate.now(), StatutInscription.VALIDEE);
        when(inscriptions.findById(7L)).thenReturn(Optional.of(ins));
        assertThat(service.trouver(7L).formationId()).isEqualTo(10L);
        service.supprimer(7L);
        verify(inscriptions).delete(ins);
        when(inscriptions.findAll()).thenReturn(List.of(ins));
        assertThat(service.lister()).hasSize(1);
    }
}
