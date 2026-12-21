package com.uniflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.uniflow.dto.EtudiantRequest;
import com.uniflow.entity.Etudiant;
import com.uniflow.entity.StatutInscription;
import com.uniflow.exception.ConflitException;
import com.uniflow.exception.RessourceIntrouvableException;
import com.uniflow.repository.EtudiantRepository;
import com.uniflow.repository.InscriptionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceTest {

    @Mock EtudiantRepository repository;
    @Mock InscriptionRepository inscriptions;
    @InjectMocks EtudiantService service;

    private final EtudiantRequest req = new EtudiantRequest("Dupont", "Jean", "jean@x.fr", LocalDate.of(2000, 1, 1));

    @Test
    void creerRefuseUnEmailExistant() {
        when(repository.existsByEmailIgnoreCase("jean@x.fr")).thenReturn(true);
        assertThatThrownBy(() -> service.creer(req)).isInstanceOf(ConflitException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void creerEnregistreLEtudiant() {
        when(repository.existsByEmailIgnoreCase("jean@x.fr")).thenReturn(false);
        when(repository.save(any(Etudiant.class))).thenAnswer(i -> i.getArgument(0));
        Etudiant e = service.creer(req);
        assertThat(e.getNom()).isEqualTo("Dupont");
        assertThat(e.getEmail()).isEqualTo("jean@x.fr");
    }

    @Test
    void trouverLeveUneExceptionSiAbsent() {
        when(repository.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.trouver(5L)).isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("5");
    }

    @Test
    void modifierRefuseLEmailDUnAutreEtudiant() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Etudiant()));
        when(repository.existsByEmailIgnoreCaseAndIdNot("jean@x.fr", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.modifier(1L, req)).isInstanceOf(ConflitException.class);
    }

    @Test
    void modifierMetAJourLesChamps() {
        Etudiant existant = new Etudiant("A", "B", "a@x.fr", LocalDate.of(1990, 1, 1));
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.existsByEmailIgnoreCaseAndIdNot("jean@x.fr", 1L)).thenReturn(false);
        when(repository.save(existant)).thenReturn(existant);
        Etudiant e = service.modifier(1L, req);
        assertThat(e.getNom()).isEqualTo("Dupont");
        assertThat(e.getPrenom()).isEqualTo("Jean");
    }

    @Test
    void supprimerEffaceLEtudiant() {
        Etudiant e = new Etudiant();
        when(repository.findById(1L)).thenReturn(Optional.of(e));
        service.supprimer(1L);
        verify(repository).delete(e);
    }

    @Test
    void listerSansFiltreRenvoieTout() {
        when(repository.findAll()).thenReturn(List.of(new Etudiant()));
        assertThat(service.lister(null, " ")).hasSize(1);
    }

    @Test
    void listerParNom() {
        service.lister("dup", null);
        verify(repository).findByNomContainingIgnoreCaseOrderByNomAscPrenomAsc("dup");
    }

    @Test
    void listerParFormationFiltreAussiParNom() {
        Etudiant a = new Etudiant("Dupont", "Jean", "a@x.fr", LocalDate.of(2000, 1, 1));
        Etudiant b = new Etudiant("Martin", "Lea", "b@x.fr", LocalDate.of(2000, 1, 1));
        when(inscriptions.findEtudiantsByTitreFormation("devops", StatutInscription.ANNULEE)).thenReturn(List.of(a, b));
        assertThat(service.lister("mart", "devops")).containsExactly(b);
        assertThat(service.lister(null, "devops")).hasSize(2);
    }
}
