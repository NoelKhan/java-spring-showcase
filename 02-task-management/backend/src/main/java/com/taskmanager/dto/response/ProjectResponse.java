package com.taskmanager.dto.response;

import com.taskmanager.entity.Project;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {
    
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Project.ProjectStatus status;
    private UserResponse owner;
    private List<UserResponse> members;
    private Long taskCount;
    private Long completedTaskCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
