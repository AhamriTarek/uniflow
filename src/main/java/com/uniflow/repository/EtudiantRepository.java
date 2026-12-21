package com.uniflow.repository;

import com.uniflow.entity.Etudiant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Etudiant> findByNomContainingIgnoreCaseOrderByNomAscPrenomAsc(String nom);
}
