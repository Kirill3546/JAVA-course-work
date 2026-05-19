package org.example.repository;

import org.example.model.Exposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExpositionRepository extends JpaRepository<Exposition, Long> {

    List<Exposition> findByCategoryId(Long categoryId);

    /** Всі експозиції без категорії */
    List<Exposition> findByCategoryIsNull();

    /** Пошук за частиною назви (case-insensitive) */
    @Query("SELECT e FROM Exposition e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Exposition> findByNameContaining(@Param("name") String name);
}
