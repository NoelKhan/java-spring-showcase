package com.taskmanager.repository;

import com.taskmanager.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    
    List<Attachment> findByTaskId(Long taskId);
    
    List<Attachment> findByUploadedById(Long userId);
    
    @Query("SELECT a FROM Attachment a WHERE a.task.id = :taskId ORDER BY a.createdAt DESC")
    List<Attachment> findByTaskIdOrderByCreatedAtDesc(@Param("taskId") Long taskId);
    
    @Query("SELECT a FROM Attachment a WHERE a.task.project.id = :projectId")
    List<Attachment> findByProjectId(@Param("projectId") Long projectId);
    
    @Query("SELECT a FROM Attachment a WHERE LOWER(a.filename) LIKE LOWER(CONCAT('%', :extension, '%'))")
    List<Attachment> findByFileExtension(@Param("extension") String extension);
    
    @Query("SELECT COUNT(a) FROM Attachment a WHERE a.task.id = :taskId")
    Long countByTaskId(@Param("taskId") Long taskId);
    
    @Query("SELECT COUNT(a) FROM Attachment a WHERE a.task.id = :taskId")
    Long countAttachmentsByTaskId(@Param("taskId") Long taskId);
    
    @Query("SELECT SUM(a.fileSize) FROM Attachment a WHERE a.uploadedBy.id = :userId")
    Long getTotalFileSizeByUser(@Param("userId") Long userId);
    
    @Query("SELECT SUM(a.fileSize) FROM Attachment a WHERE a.task.project.id = :projectId")
    Long getTotalFileSizeByProject(@Param("projectId") Long projectId);
}
