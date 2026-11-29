package com.taskmanager.repository;

import com.taskmanager.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByTaskId(Long taskId);
    
    @Query("SELECT c FROM Comment c WHERE c.user.id = :authorId")
    List<Comment> findByAuthorId(@Param("authorId") Long authorId);
    
    @Query("SELECT c FROM Comment c WHERE c.task.id = :taskId ORDER BY c.createdAt DESC")
    List<Comment> findByTaskIdOrderByCreatedAtDesc(@Param("taskId") Long taskId);
    
    @Query("SELECT c FROM Comment c WHERE c.task.id = :taskId ORDER BY c.createdAt ASC")
    List<Comment> findByTaskIdOrderByCreatedAtAsc(@Param("taskId") Long taskId);
    
    @Query("SELECT c FROM Comment c WHERE c.user.id = :userId AND c.createdAt >= :since")
    List<Comment> findRecentCommentsByUser(@Param("userId") Long userId, 
                                           @Param("since") LocalDateTime since);
    
    @Query("SELECT c FROM Comment c WHERE c.task.id = :taskId AND c.createdAt >= :since ORDER BY c.createdAt DESC")
    List<Comment> findRecentCommentsByTaskId(@Param("taskId") Long taskId, 
                                             @Param("since") LocalDateTime since);
    
    @Query("SELECT c FROM Comment c WHERE c.task.project.id = :projectId")
    List<Comment> findByProjectId(@Param("projectId") Long projectId);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.task.id = :taskId")
    Long countByTaskId(@Param("taskId") Long taskId);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.task.id = :taskId")
    Long countCommentsByTaskId(@Param("taskId") Long taskId);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.user.id = :userId")
    Long countByAuthorId(@Param("userId") Long userId);
}
