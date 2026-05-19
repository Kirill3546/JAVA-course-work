package org.example.repository;

import org.example.model.Artifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArtifactRepository extends JpaRepository<Artifact, Long> {
    List<Artifact> findByCategoryId(Long categoryId);

    @Query("SELECT a FROM Artifact a WHERE (:year IS NULL OR a.creationYear = :year)")
    List<Artifact> findByFilters(@Param("year") Integer year);
}