package com.port.laayounebadge.repository;

import com.port.laayounebadge.entity.Personnel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonnelRepository extends JpaRepository<Personnel, Long> {
    boolean existsByCin(String cin);
    boolean existsByNumOrdre(String numOrdre);
    boolean existsByCinAndIdNot(String cin, Long id);
    boolean existsByNumOrdreAndIdNot(String numOrdre, Long id);
    Optional<Personnel> findByCin(String cin);
}
