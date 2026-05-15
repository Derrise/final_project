package org.example.final1.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasCommentDTO;
import org.example.final1.Service.AdelchanovDiasCommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Comment management endpoints")
public class AdelchanovDiasCommentController {

    private final AdelchanovDiasCommentService commentService;

    @GetMapping("/task/{taskId}")
    @Operation(summary = "Get all comments for a task")
    public ResponseEntity<List<AdelchanovDiasCommentDTO>> getCommentsByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(commentService.getCommentsByTask(taskId));
    }

    @PostMapping
    @Operation(summary = "Create a comment")
    public ResponseEntity<AdelchanovDiasCommentDTO> createComment(
            @Valid @RequestBody AdelchanovDiasCommentDTO dto,
            Authentication authentication) {
        AdelchanovDiasCommentDTO created = commentService.createComment(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a comment")
    public ResponseEntity<AdelchanovDiasCommentDTO> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody AdelchanovDiasCommentDTO dto) {
        return ResponseEntity.ok(commentService.updateComment(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a comment")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }
}
