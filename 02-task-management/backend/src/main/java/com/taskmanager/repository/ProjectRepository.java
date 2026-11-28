package com.taskmanager.repository;

import com.taskmanager.entity.Project;
import com.taskmanager.entity.Project.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    List<Project> findByStatus(ProjectStatus status);
    
    @Query("SELECT p FROM Project p WHERE p.owner.id = :userId")
    List<Project> findByOwnerId(@Param("userId") Long userId);
    
    @Query("SELECT p FROM Project p JOIN p.members m WHERE m.id = :userId")
    List<Project> findProjectsByMemberId(@Param("userId") Long userId);
    
    @Query("SELECT p FROM Project p WHERE p.owner.id = :userId OR :userId IN (SELECT m.id FROM p.members m)")
    List<Project> findAllUserProjects(@Param("userId") Long userId);
    
    @Query("SELECT p FROM Project p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Project> searchProjects(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT p FROM Project p WHERE p.dueDate BETWEEN :startDate AND :endDate")
    List<Project> findProjectsDueBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT p FROM Project p WHERE p.status = :status AND p.owner.id = :userId")
    List<Project> findByStatusAndOwnerId(@Param("status") ProjectStatus status, 
                                         @Param("userId") Long userId);
    
    @Query("SELECT COUNT(p) FROM Project p WHERE p.status = :status")
    Long countByStatus(@Param("status") ProjectStatus status);
    
    @Query("SELECT p FROM Project p WHERE p.dueDate < :now AND p.status != 'COMPLETED'")
    List<Project> findOverdueProjects(@Param("now") LocalDateTime now);
}
