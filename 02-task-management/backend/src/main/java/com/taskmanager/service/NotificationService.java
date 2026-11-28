package com.taskmanager.service;

import com.taskmanager.websocket.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    public void sendTaskAssignmentNotification(Long userId, Long taskId, String taskTitle, String assignedBy) {
        NotificationMessage notification = NotificationMessage.builder()
                .type("TASK_ASSIGNED")
                .title("New Task Assigned")
                .message("You have been assigned to task: %s by %s".formatted(taskTitle, assignedBy))
                .userId(userId)
                .entityId(taskId)
                .entityType("TASK")
                .timestamp(LocalDateTime.now())
                .build();
        
        sendNotificationToUser(userId, notification);
    }
    
    public void sendTaskUpdateNotification(Long userId, Long taskId, String taskTitle, String updateType) {
        NotificationMessage notification = NotificationMessage.builder()
                .type("TASK_UPDATED")
                .title("Task Updated")
                .message("Task '%s' has been %s".formatted(taskTitle, updateType))
                .userId(userId)
                .entityId(taskId)
                .entityType("TASK")
                .timestamp(LocalDateTime.now())
                .build();
        
        sendNotificationToUser(userId, notification);
    }
    
    public void sendCommentNotification(Long userId, Long taskId, String taskTitle, String commenterName) {
        NotificationMessage notification = NotificationMessage.builder()
                .type("COMMENT_ADDED")
                .title("New Comment")
                .message("%s commented on task: %s".formatted(commenterName, taskTitle))
                .userId(userId)
                .entityId(taskId)
                .entityType("TASK")
                .timestamp(LocalDateTime.now())
                .build();
        
        sendNotificationToUser(userId, notification);
    }
    
    public void sendProjectNotification(Long userId, Long projectId, String projectName, String notificationType) {
        NotificationMessage notification = NotificationMessage.builder()
                .type(notificationType)
                .title("Project Update")
                .message("Project '%s' has been updated".formatted(projectName))
                .userId(userId)
                .entityId(projectId)
                .entityType("PROJECT")
                .timestamp(LocalDateTime.now())
                .build();
        
        sendNotificationToUser(userId, notification);
    }
    
    private void sendNotificationToUser(Long userId, NotificationMessage notification) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/notifications/" + userId,
                    notification
            );
            log.info("Notification sent to user {}: {}", userId, notification.getType());
        } catch (Exception e) {
            log.error("Failed to send notification to user {}", userId, e);
        }
    }
    
    public void broadcastNotification(NotificationMessage notification) {
        try {
            messagingTemplate.convertAndSend("/topic/notifications/all", notification);
            log.info("Broadcast notification sent: {}", notification.getType());
        } catch (Exception e) {
            log.error("Failed to broadcast notification", e);
        }
    }
}
