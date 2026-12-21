package com.uniflow.repository;

import com.uniflow.entity.Formation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    boolean existsByTitreIgnoreCase(String titre);

    boolean existsByTitreIgnoreCaseAndIdNot(String titre, Long id);

    List<Formation> findByTitreContainingIgnoreCaseOrderByTitreAsc(String titre);
}
