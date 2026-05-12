package com.todayholding.sirh.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository de base avec des méthodes communes à toutes les entités.
 */
@NoRepositoryBean
public interface BaseRepository<T, ID> extends JpaRepository<T, ID> {

    /**
     * Trouve une entité par son ID et la marque comme supprimée logiquement.
     */
    @Query("UPDATE #{#entityName} e SET e.isActive = false WHERE e.id = :id")
    void softDelete(@Param("id") ID id);

    /**
     * Trouve toutes les entités actives.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.isActive = true")
    List<T> findAllActive();

    /**
     * Trouve toutes les entités actives avec pagination.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.isActive = true")
    Page<T> findAllActive(Pageable pageable);

    /**
     * Trouve une entité active par son ID.
     */
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = :id AND e.isActive = true")
    Optional<T> findActiveById(@Param("id") ID id);

    /**
     * Compte le nombre d'entités actives.
     */
    @Query("SELECT COUNT(e) FROM #{#entityName} e WHERE e.isActive = true")
    long countActive();
}