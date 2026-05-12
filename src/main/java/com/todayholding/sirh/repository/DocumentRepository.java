package com.todayholding.sirh.repository;

import com.todayholding.sirh.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour la gestion des documents.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByEmployeeId(Long employeeId);

    List<Document> findByUserId(Long userId);

    List<Document> findByCategory(String category);

    @Query("SELECT d FROM Document d WHERE d.employee.id = :employeeId AND d.category = :category")
    List<Document> findByEmployeeIdAndCategory(@Param("employeeId") Long employeeId, @Param("category") String category);

    @Query("SELECT d FROM Document d WHERE d.user.id = :userId AND d.category = :category")
    List<Document> findByUserIdAndCategory(@Param("userId") Long userId, @Param("category") String category);

    @Query("SELECT d FROM Document d WHERE " +
            "(:employeeId IS NULL OR d.employee.id = :employeeId) AND " +
            "(:userId IS NULL OR d.user.id = :userId) AND " +
            "(:category IS NULL OR d.category = :category) AND " +
            "(:name IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')))")
    List<Document> searchDocuments(
            @Param("employeeId") Long employeeId,
            @Param("userId") Long userId,
            @Param("category") String category,
            @Param("name") String name);

    @Query("SELECT d FROM Document d WHERE d.isPublic = true AND d.expiryDate > CURRENT_TIMESTAMP")
    List<Document> findPublicAndNotExpired();

    @Query("SELECT d FROM Document d WHERE d.expiryDate < CURRENT_TIMESTAMP")
    List<Document> findExpired();

    @Modifying
    @Query("UPDATE Document d SET d.isPublic = :isPublic WHERE d.id = :id")
    void updateIsPublic(@Param("id") Long id, @Param("isPublic") boolean isPublic);

    @Modifying
    @Query("UPDATE Document d SET d.expiryDate = :expiryDate WHERE d.id = :id")
    void updateExpiryDate(@Param("id") Long id, @Param("expiryDate") LocalDateTime expiryDate);

    @Query("SELECT d FROM Document d WHERE d.storageType = :storageType")
    List<Document> findByStorageType(@Param("storageType") String storageType);

    @Query("SELECT d FROM Document d WHERE d.uploadedBy = :uploadedBy")
    List<Document> findByUploadedBy(@Param("uploadedBy") String uploadedBy);

    long deleteTempDocuments(LocalDateTime threshold);


    Object searchDocuments(String filePath);
}
