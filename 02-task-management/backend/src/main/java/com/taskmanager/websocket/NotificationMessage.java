package com.taskmanager.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {
    
    private String type;  // TASK_CREATED, TASK_UPDATED, TASK_ASSIGNED, COMMENT_ADDED, etc.
    private String title;
    private String message;
    private Long userId;  // Recipient user ID
    private Long entityId;  // Task ID, Project ID, etc.
    private String entityType;  // TASK, PROJECT, COMMENT
    private LocalDateTime timestamp;
}
