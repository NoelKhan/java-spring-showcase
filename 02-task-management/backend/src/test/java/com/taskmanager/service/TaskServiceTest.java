package com.taskmanager.service;

import com.taskmanager.dto.request.TaskRequest;
import com.taskmanager.dto.response.TaskResponse;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    
    @Mock
    private TaskRepository taskRepository;
    
    @Mock
    private ProjectRepository projectRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private CommentRepository commentRepository;
    
    @InjectMocks
    private TaskService taskService;
    
    private Task testTask;
    private Project testProject;
    private User testUser;
    private TaskRequest taskRequest;
    
    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setRole(User.Role.USER);
        
        testProject = new Project();
        testProject.setId(1L);
        testProject.setName("Test Project");
        testProject.setOwner(testUser);
        
        testTask = new Task();
        testTask.setId(1L);
        testTask.setTitle("Test Task");
        testTask.setDescription("Test Description");
        testTask.setProject(testProject);
        testTask.setReporter(testUser);
        testTask.setStatus(Task.TaskStatus.TODO);
        testTask.setPriority(Task.TaskPriority.MEDIUM);
        
        taskRequest = new TaskRequest();
        taskRequest.setTitle("Test Task");
        taskRequest.setDescription("Test Description");
        taskRequest.setProjectId(1L);
        taskRequest.setPriority(Task.TaskPriority.MEDIUM);
        taskRequest.setStatus(Task.TaskStatus.TODO);
    }
    
    @Test
    void createTask_Success() {
        // Given
        when(projectRepository.findById(anyLong())).thenReturn(Optional.of(testProject));
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        when(commentRepository.countByTaskId(anyLong())).thenReturn(0L);
        
        // When
        TaskResponse response = taskService.createTask(taskRequest, 1L);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("Test Task");
        assertThat(response.getProjectId()).isEqualTo(1L);
        
        verify(taskRepository).save(any(Task.class));
    }
    
    @Test
    void createTask_ProjectNotFound_ThrowsException() {
        // Given
        when(projectRepository.findById(anyLong())).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> taskService.createTask(taskRequest, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
        
        verify(taskRepository, never()).save(any(Task.class));
    }
    
    @Test
    void getTaskById_Success() {
        // Given
        when(taskRepository.findById(anyLong())).thenReturn(Optional.of(testTask));
        when(commentRepository.countByTaskId(anyLong())).thenReturn(2L);
        
        // When
        TaskResponse response = taskService.getTaskById(1L);
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCommentCount()).isEqualTo(2L);
    }
    
    @Test
    void getTaskById_NotFound_ThrowsException() {
        // Given
        when(taskRepository.findById(anyLong())).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> taskService.getTaskById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
    
    @Test
    void updateTaskStatus_Success() {
        // Given
        when(taskRepository.findById(anyLong())).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        when(commentRepository.countByTaskId(anyLong())).thenReturn(0L);
        
        // When
        TaskResponse response = taskService.updateTaskStatus(1L, Task.TaskStatus.DONE);
        
        // Then
        assertThat(response).isNotNull();
        verify(taskRepository).save(any(Task.class));
    }
    
    @Test
    void deleteTask_Success() {
        // Given
        when(taskRepository.findById(anyLong())).thenReturn(Optional.of(testTask));
        
        // When
        taskService.deleteTask(1L);
        
        // Then
        verify(taskRepository).delete(testTask);
    }
    
    @Test
    void getTasksByProjectId_Success() {
        // Given
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByProjectId(anyLong())).thenReturn(tasks);
        when(commentRepository.countByTaskId(anyLong())).thenReturn(0L);
        
        // When
        List<TaskResponse> responses = taskService.getTasksByProjectId(1L);
        
        // Then
        assertThat(responses).hasSize(1);
        assertThat(responses.getFirst().getTitle()).isEqualTo("Test Task");
    }
}
