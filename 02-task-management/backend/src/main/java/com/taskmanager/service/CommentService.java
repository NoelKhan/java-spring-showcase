package com.taskmanager.service;

import com.taskmanager.dto.request.CommentRequest;
import com.taskmanager.dto.response.CommentResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.Comment;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.CommentRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public CommentResponse createComment(CommentRequest request, Long authorId) {
        log.info("Creating new comment on task: {}", request.getTaskId());
        
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", request.getTaskId()));
        
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", authorId));
        
        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setTask(task);
        comment.setUser(author);
        
        comment = commentRepository.save(comment);
        log.info("Comment created successfully with id: {}", comment.getId());
        
        return mapToCommentResponse(comment);
    }
    
    @Transactional(readOnly = true)
    public CommentResponse getCommentById(Long id) {
        log.debug("Fetching comment by id: {}", id);
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        return mapToCommentResponse(comment);
    }
    
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByTaskId(Long taskId) {
        log.debug("Fetching comments for task id: {}", taskId);
        return commentRepository.findByTaskId(taskId).stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByAuthorId(Long authorId) {
        log.debug("Fetching comments by author id: {}", authorId);
        return commentRepository.findByAuthorId(authorId).stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<CommentResponse> getRecentCommentsByTaskId(Long taskId, int hours) {
        log.debug("Fetching recent comments for task id: {} since {} hours", taskId, hours);
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return commentRepository.findRecentCommentsByTaskId(taskId, since).stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public CommentResponse updateComment(Long id, String content) {
        log.info("Updating comment with id: {}", id);
        
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        
        comment.setContent(content);
        comment = commentRepository.save(comment);
        
        log.info("Comment updated successfully: {}", id);
        return mapToCommentResponse(comment);
    }
    
    @Transactional
    public void deleteComment(Long id) {
        log.info("Deleting comment with id: {}", id);
        
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        
        commentRepository.delete(comment);
        log.info("Comment deleted successfully: {}", id);
    }
    
    private CommentResponse mapToCommentResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .taskId(comment.getTask().getId())
                .author(mapToUserResponse(comment.getUser()))
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
    
    private UserResponse mapToUserResponse(User user) {
        String fullName = (user.getFirstName() != null ? user.getFirstName() : "") + 
                         (user.getLastName() != null ? " " + user.getLastName() : "");
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(fullName.trim().isEmpty() ? null : fullName.trim())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .build();
    }
}
