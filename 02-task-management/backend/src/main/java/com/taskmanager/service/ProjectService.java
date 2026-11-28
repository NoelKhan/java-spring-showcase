package com.taskmanager.service;

import com.taskmanager.dto.request.ProjectRequest;
import com.taskmanager.dto.response.ProjectResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    
    @Transactional
    public ProjectResponse createProject(ProjectRequest request, Long ownerId) {
        log.info("Creating new project: {}", request.getName());
        
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", ownerId));
        
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setStatus(request.getStatus());
        project.setOwner(owner);
        
        // Add members
        if (request.getMemberIds() != null && !request.getMemberIds().isEmpty()) {
            List<User> members = new ArrayList<>(userRepository.findAllById(request.getMemberIds()));
            if (!members.contains(owner)) {
                members.add(owner); // Always include owner
            }
            project.setMembers(members);
        } else {
            List<User> members = new ArrayList<>();
            members.add(owner);
            project.setMembers(members);
        }
        
        project = projectRepository.save(project);
        log.info("Project created successfully with id: {}", project.getId());
        
        return mapToProjectResponse(project);
    }
    
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        log.debug("Fetching project by id: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        return mapToProjectResponse(project);
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        log.debug("Fetching all projects");
        return projectRepository.findAll().stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByUserId(Long userId) {
        log.debug("Fetching projects for user id: {}", userId);
        return projectRepository.findAllUserProjects(userId).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByOwnerId(Long ownerId) {
        log.debug("Fetching projects owned by user id: {}", ownerId);
        return projectRepository.findByOwnerId(ownerId).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByStatus(Project.ProjectStatus status) {
        log.debug("Fetching projects by status: {}", status);
        return projectRepository.findByStatus(status).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProjectResponse> searchProjects(String searchTerm) {
        log.debug("Searching projects with term: {}", searchTerm);
        return projectRepository.searchProjects(searchTerm).stream()
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ProjectResponse updateProject(Long id, ProjectRequest request) {
        log.info("Updating project with id: {}", id);
        
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setStatus(request.getStatus());
        
        // Update members if provided
        if (request.getMemberIds() != null) {
            List<User> members = new ArrayList<>(userRepository.findAllById(request.getMemberIds()));
            if (!members.contains(project.getOwner())) {
                members.add(project.getOwner()); // Always include owner
            }
            project.setMembers(members);
        }
        
        project = projectRepository.save(project);
        log.info("Project updated successfully: {}", id);
        
        return mapToProjectResponse(project);
    }
    
    @Transactional
    public void deleteProject(Long id) {
        log.info("Deleting project with id: {}", id);
        
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        
        projectRepository.delete(project);
        log.info("Project deleted successfully: {}", id);
    }
    
    @Transactional
    public ProjectResponse addMemberToProject(Long projectId, Long userId) {
        log.info("Adding user {} to project {}", userId, projectId);
        
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        project.getMembers().add(user);
        project = projectRepository.save(project);
        
        log.info("User added to project successfully");
        return mapToProjectResponse(project);
    }
    
    @Transactional
    public ProjectResponse removeMemberFromProject(Long projectId, Long userId) {
        log.info("Removing user {} from project {}", userId, projectId);
        
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        if (project.getOwner().getId().equals(userId)) {
            throw new IllegalArgumentException("Cannot remove project owner");
        }
        
        project.getMembers().remove(user);
        project = projectRepository.save(project);
        
        log.info("User removed from project successfully");
        return mapToProjectResponse(project);
    }
    
    private ProjectResponse mapToProjectResponse(Project project) {
        List<Task> tasks = taskRepository.findByProjectId(project.getId());
        long completedTasks = tasks.stream()
                .filter(task -> task.getStatus() == Task.TaskStatus.DONE)
                .count();
        
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .status(project.getStatus())
                .owner(mapToUserResponse(project.getOwner()))
                .members(project.getMembers().stream()
                        .map(this::mapToUserResponse)
                        .collect(Collectors.toList()))
                .taskCount((long) tasks.size())
                .completedTaskCount(completedTasks)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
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
                .isActive(user.isActive())
                .build();
    }
    
    public List<ProjectResponse> getOverdueProjects() {
        return projectRepository.findAll().stream()
                .filter(p -> p.getEndDate() != null && 
                            p.getEndDate().isBefore(java.time.LocalDate.now()) &&
                            p.getStatus() != Project.ProjectStatus.COMPLETED)
                .map(this::mapToProjectResponse)
                .collect(Collectors.toList());
    }
}
