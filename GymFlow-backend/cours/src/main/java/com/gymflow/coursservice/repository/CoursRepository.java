package com.gymflow.coursservice.repository;

import com.gymflow.coursservice.entity.Cours;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CoursRepository extends JpaRepository<Cours, Long> {

    List<Cours> findByDateHeureDebutGreaterThanEqualAndDateHeureDebutLessThanOrderByDateHeureDebutAscIdAsc(
            LocalDateTime debut, LocalDateTime fin);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select cours from Cours cours where cours.id = :id")
    Optional<Cours> verrouiller(Long id);
}
