package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Workflow;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    // Méthodes de base
    Optional<Workflow> findByEntityTypeAndIsActiveTrue(String entityType);
    Optional<Workflow> findByNameAndIsActiveTrue(String name);
    List<Workflow> findByIsActiveTrue();
    List<Workflow> findByIsSystemTrue();
    List<Workflow> findByEntityType(String entityType);

    // Méthodes pour les workflows personnalisés
    @Query("SELECT w FROM Workflow w WHERE w.entityType = :entityType AND w.isActive = true AND w.isSystem = false")
    Optional<Workflow> findCustomWorkflowByEntityType(@Param("entityType") String entityType);

    @Query("SELECT w FROM Workflow w WHERE w.name LIKE %:name% AND w.isActive = true")
    List<Workflow> findByNameContaining(@Param("name") String name);

    // Méthodes avec graphes d'entités
    @EntityGraph(attributePaths = {"steps"})
    Optional<Workflow> findWithStepsById(Long id);

    @EntityGraph(attributePaths = {"steps"})
    Optional<Workflow> findWithStepsByEntityTypeAndIsActiveTrue(String entityType);

    @EntityGraph(attributePaths = {"steps"})
    List<Workflow> findAllWithStepsByIsActiveTrue();

    // Méthodes pour les workflows système
    @Query("SELECT w FROM Workflow w WHERE w.isSystem = true AND w.isActive = true")
    List<Workflow> findActiveSystemWorkflows();

    // Méthodes pour les workflows par type d'entité
    @Query("SELECT w FROM Workflow w WHERE w.entityType IN :entityTypes AND w.isActive = true")
    List<Workflow> findByEntityTypes(@Param("entityTypes") List<String> entityTypes);

    // Méthodes de gestion
    @Modifying
    @Query("UPDATE Workflow w SET w.isActive = false WHERE w.id = :id")
    void deactivateWorkflow(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Workflow w SET w.isActive = true WHERE w.id = :id")
    void activateWorkflow(@Param("id") Long id);

    // Méthodes pour les statistiques
    @Query("SELECT COUNT(w) FROM Workflow w WHERE w.isActive = true AND w.isSystem = false")
    long countCustomActiveWorkflows();

    @Query("SELECT w.entityType as entityType, COUNT(w) as count FROM Workflow w WHERE w.isActive = true GROUP BY w.entityType")
    List<Object[]> countWorkflowsByEntityType();
}