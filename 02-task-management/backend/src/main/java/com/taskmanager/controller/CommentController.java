package com.taskmanager.controller;

import com.taskmanager.dto.request.CommentRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.CommentResponse;
import com.taskmanager.entity.User;
import com.taskmanager.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    
    private final CommentService commentService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal User user) {
        CommentResponse response = commentService.createComment(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment created successfully", response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CommentResponse>> getCommentById(@PathVariable Long id) {
        CommentResponse response = commentService.getCommentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/task/{taskId}")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getCommentsByTaskId(@PathVariable Long taskId) {
        List<CommentResponse> response = commentService.getCommentsByTaskId(taskId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/author/{authorId}")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getCommentsByAuthorId(@PathVariable Long authorId) {
        List<CommentResponse> response = commentService.getCommentsByAuthorId(authorId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/task/{taskId}/recent")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getRecentCommentsByTaskId(
            @PathVariable Long taskId,
            @RequestParam(defaultValue = "24") int hours) {
        List<CommentResponse> response = commentService.getRecentCommentsByTaskId(taskId, hours);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long id,
            @RequestParam String content) {
        CommentResponse response = commentService.updateComment(id, content);
        return ResponseEntity.ok(ApiResponse.success("Comment updated successfully", response));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully", null));
    }
}
