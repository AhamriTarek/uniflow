package com.uniflow.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.uniflow.entity.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class RepositoriesTest {

    @Autowired EtudiantRepository etudiants;
    @Autowired FormationRepository formations;
    @Autowired InscriptionRepository inscriptions;

    Etudiant jean, lea;
    Formation devops, java;

    @BeforeEach
    void donnees() {
        jean = etudiants.save(new Etudiant("Dupont", "Jean", "jean@x.fr", LocalDate.of(2000, 1, 1)));
        lea = etudiants.save(new Etudiant("Martin", "Léa", "lea@x.fr", LocalDate.of(2001, 2, 2)));
        devops = formations.save(new Formation("DevOps avancé", "d", 40, 5));
        java = formations.save(new Formation("Java", "j", 30, 5));
        inscriptions.save(new Inscription(jean, devops, LocalDate.now(), StatutInscription.VALIDEE));
        inscriptions.save(new Inscription(lea, devops, LocalDate.now(), StatutInscription.ANNULEE));
        inscriptions.save(new Inscription(lea, java, LocalDate.now(), StatutInscription.EN_ATTENTE));
    }

    @Test
    void rechercheEtudiantParNomSansCasse() {
        assertThat(etudiants.findByNomContainingIgnoreCaseOrderByNomAscPrenomAsc("DUP")).containsExactly(jean);
    }

    @Test
    void existenceParEmail() {
        assertThat(etudiants.existsByEmailIgnoreCase("JEAN@x.fr")).isTrue();
        assertThat(etudiants.existsByEmailIgnoreCaseAndIdNot("jean@x.fr", jean.getId())).isFalse();
        assertThat(etudiants.existsByEmailIgnoreCaseAndIdNot("jean@x.fr", lea.getId())).isTrue();
    }

    @Test
    void emailUnique() {
        assertThatThrownBy(() -> etudiants.saveAndFlush(new Etudiant("X", "Y", "jean@x.fr", LocalDate.of(1990, 1, 1))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void titreUnique() {
        assertThatThrownBy(() -> formations.saveAndFlush(new Formation("Java", null, 1, 1)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void coupleEtudiantFormationUnique() {
        assertThatThrownBy(() -> inscriptions.saveAndFlush(
                new Inscription(jean, devops, LocalDate.now(), StatutInscription.EN_ATTENTE)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechercheFormationParTitre() {
        List<Formation> r = formations.findByTitreContainingIgnoreCaseOrderByTitreAsc("devops");
        assertThat(r).containsExactly(devops);
    }

    @Test
    void etudiantsDUneFormationSansLesAnnules() {
        assertThat(inscriptions.findEtudiantsByFormationId(devops.getId(), StatutInscription.ANNULEE))
                .containsExactly(jean);
    }

    @Test
    void etudiantsParTitreDeFormation() {
        assertThat(inscriptions.findEtudiantsByTitreFormation("jav", StatutInscription.ANNULEE)).containsExactly(lea);
        assertThat(inscriptions.findEtudiantsByTitreFormation("DEVOPS", StatutInscription.ANNULEE)).containsExactly(jean);
    }

    @Test
    void comptagePlacesOccupees() {
        assertThat(inscriptions.countByFormationIdAndStatutNot(devops.getId(), StatutInscription.ANNULEE)).isEqualTo(1);
        assertThat(inscriptions.existsByEtudiantIdAndFormationId(lea.getId(), java.getId())).isTrue();
        assertThat(inscriptions.existsByEtudiantIdAndFormationId(jean.getId(), java.getId())).isFalse();
    }
}
