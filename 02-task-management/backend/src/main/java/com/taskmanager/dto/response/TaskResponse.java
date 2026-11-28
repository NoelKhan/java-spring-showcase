package com.taskmanager.dto.response;

import com.taskmanager.entity.Task;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    
    private Long id;
    private String title;
    private String description;
    private Task.TaskStatus status;
    private Task.TaskPriority priority;
    private LocalDateTime dueDate;
    private BigDecimal estimatedHours;
    private BigDecimal actualHours;
    private Long projectId;
    private String projectName;
    private UserResponse assignee;
    private UserResponse reporter;
    private Long commentCount;
    private Long attachmentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
