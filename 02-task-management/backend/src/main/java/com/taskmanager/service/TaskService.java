package com.taskmanager.service;

import com.taskmanager.dto.request.TaskRequest;
import com.taskmanager.dto.response.TaskResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.CommentRepository;
import com.taskmanager.repository.ProjectRepository;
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
public class TaskService {
    
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    
    @Transactional
    public TaskResponse createTask(TaskRequest request, Long reporterId) {
        log.info("Creating new task: {}", request.getTitle());
        
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", request.getProjectId()));
        
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", reporterId));
        
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setProject(project);
        task.setReporter(reporter);
        task.setPriority(request.getPriority());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
        task.setEstimatedHours(request.getEstimatedHours());
        task.setActualHours(request.getActualHours());
        
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssigneeId()));
            task.setAssignee(assignee);
        }
        
        task = taskRepository.save(task);
        log.info("Task created successfully with id: {}", task.getId());
        
        return mapToTaskResponse(task);
    }
    
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        log.debug("Fetching task by id: {}", id);
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        return mapToTaskResponse(task);
    }
    
    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks() {
        log.debug("Fetching all tasks");
        return taskRepository.findAll().stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProjectId(Long projectId) {
        log.debug("Fetching tasks for project id: {}", projectId);
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByAssigneeId(Long assigneeId) {
        log.debug("Fetching tasks assigned to user id: {}", assigneeId);
        return taskRepository.findByAssigneeId(assigneeId).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByStatus(Task.TaskStatus status) {
        log.debug("Fetching tasks by status: {}", status);
        return taskRepository.findByStatus(status).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByPriority(Task.TaskPriority priority) {
        log.debug("Fetching tasks by priority: {}", priority);
        return taskRepository.findByPriority(priority).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdueTasks() {
        log.debug("Fetching overdue tasks");
        return taskRepository.findOverdueTasks(LocalDateTime.now()).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TaskResponse> searchTasks(String searchTerm) {
        log.debug("Searching tasks with term: {}", searchTerm);
        return taskRepository.searchTasks(searchTerm).stream()
                .map(this::mapToTaskResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        log.info("Updating task with id: {}", id);
        
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
        task.setEstimatedHours(request.getEstimatedHours());
        task.setActualHours(request.getActualHours());
        
        if (request.getProjectId() != null && !task.getProject().getId().equals(request.getProjectId())) {
            Project project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project", "id", request.getProjectId()));
            task.setProject(project);
        }
        
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssigneeId()));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }
        
        task = taskRepository.save(task);
        log.info("Task updated successfully: {}", id);
        
        return mapToTaskResponse(task);
    }
    
    @Transactional
    public TaskResponse updateTaskStatus(Long id, Task.TaskStatus status) {
        log.info("Updating task {} status to: {}", id, status);
        
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        
        task.setStatus(status);
        task = taskRepository.save(task);
        
        log.info("Task status updated successfully");
        return mapToTaskResponse(task);
    }
    
    @Transactional
    public TaskResponse assignTask(Long taskId, Long assigneeId) {
        log.info("Assigning task {} to user {}", taskId, assigneeId);
        
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));
        
        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", assigneeId));
        
        task.setAssignee(assignee);
        task = taskRepository.save(task);
        
        log.info("Task assigned successfully");
        return mapToTaskResponse(task);
    }
    
    @Transactional
    public void deleteTask(Long id) {
        log.info("Deleting task with id: {}", id);
        
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        
        taskRepository.delete(task);
        log.info("Task deleted successfully: {}", id);
    }
    
    private TaskResponse mapToTaskResponse(Task task) {
        long commentCount = commentRepository.countByTaskId(task.getId());
        
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .estimatedHours(task.getEstimatedHours())
                .actualHours(task.getActualHours())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .assignee(task.getAssignee() != null ? mapToUserResponse(task.getAssignee()) : null)
                .reporter(mapToUserResponse(task.getReporter()))
                .commentCount(commentCount)
                .attachmentCount(0L)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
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
    
    public Long getActiveTaskCountByAssignee(Long userId) {
        return taskRepository.countActiveTasksByAssigneeId(userId);
    }
}
