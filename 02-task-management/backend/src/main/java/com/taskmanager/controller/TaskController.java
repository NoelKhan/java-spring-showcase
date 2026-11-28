package com.taskmanager.controller;

import com.taskmanager.dto.request.TaskRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.TaskResponse;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    
    private final TaskService taskService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal User user) {
        TaskResponse response = taskService.createTask(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created successfully", response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getTaskById(@PathVariable Long id) {
        TaskResponse response = taskService.getTaskById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAllTasks() {
        List<TaskResponse> response = taskService.getAllTasks();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/project/{projectId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByProjectId(@PathVariable Long projectId) {
        List<TaskResponse> response = taskService.getTasksByProjectId(projectId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/assignee/{assigneeId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByAssigneeId(@PathVariable Long assigneeId) {
        List<TaskResponse> response = taskService.getTasksByAssigneeId(assigneeId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/my-tasks")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getMyTasks(@AuthenticationPrincipal User user) {
        List<TaskResponse> response = taskService.getTasksByAssigneeId(user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByStatus(@PathVariable Task.TaskStatus status) {
        List<TaskResponse> response = taskService.getTasksByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/priority/{priority}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByPriority(
            @PathVariable Task.TaskPriority priority) {
        List<TaskResponse> response = taskService.getTasksByPriority(priority);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getOverdueTasks() {
        List<TaskResponse> response = taskService.getOverdueTasks();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> searchTasks(@RequestParam String query) {
        List<TaskResponse> response = taskService.searchTasks(query);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        TaskResponse response = taskService.updateTask(id, request);
        return ResponseEntity.ok(ApiResponse.success("Task updated successfully", response));
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTaskStatus(
            @PathVariable Long id,
            @RequestParam Task.TaskStatus status) {
        TaskResponse response = taskService.updateTaskStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Task status updated successfully", response));
    }
    
    @PatchMapping("/{taskId}/assign/{assigneeId}")
    public ResponseEntity<ApiResponse<TaskResponse>> assignTask(
            @PathVariable Long taskId,
            @PathVariable Long assigneeId) {
        TaskResponse response = taskService.assignTask(taskId, assigneeId);
        return ResponseEntity.ok(ApiResponse.success("Task assigned successfully", response));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponse.success("Task deleted successfully", null));
    }
    
    @GetMapping("/stats/active-count")
    public ResponseEntity<ApiResponse<Long>> getActiveTaskCount(
            @RequestParam(required = false) Long assigneeId) {
        if (assigneeId != null) {
            long count = taskService.getActiveTaskCountByAssignee(assigneeId);
            return ResponseEntity.ok(ApiResponse.success(count));
        }
        return ResponseEntity.ok(ApiResponse.success(0L));
    }
}
