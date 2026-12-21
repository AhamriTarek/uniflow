package com.uniflow.repository;

import com.uniflow.entity.Etudiant;
import com.uniflow.entity.Inscription;
import com.uniflow.entity.StatutInscription;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByEtudiantIdAndFormationId(Long etudiantId, Long formationId);

    long countByFormationIdAndStatutNot(Long formationId, StatutInscription statut);

    @Query("select distinct i.etudiant from Inscription i "
            + "where i.formation.id = :formationId and i.statut <> :exclu "
            + "order by i.etudiant.nom, i.etudiant.prenom")
    List<Etudiant> findEtudiantsByFormationId(@Param("formationId") Long formationId,
                                              @Param("exclu") StatutInscription exclu);

    @Query("select distinct i.etudiant from Inscription i "
            + "where lower(i.formation.titre) like lower(concat('%', :titre, '%')) and i.statut <> :exclu")
    List<Etudiant> findEtudiantsByTitreFormation(@Param("titre") String titre,
                                                 @Param("exclu") StatutInscription exclu);
}
