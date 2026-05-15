package org.example.final1.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasProjectDTO;
import org.example.final1.Service.AdelchanovDiasProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management endpoints")
public class AdelchanovDiasProjectController {

    private final AdelchanovDiasProjectService projectService;

    @GetMapping
    @Operation(summary = "Get all projects")
    public ResponseEntity<List<AdelchanovDiasProjectDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID")
    public ResponseEntity<AdelchanovDiasProjectDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's projects")
    public ResponseEntity<List<AdelchanovDiasProjectDTO>> getMyProjects(Authentication authentication) {
        return ResponseEntity.ok(projectService.getProjectsByOwner(authentication.getName()));
    }

    @PostMapping
    @Operation(summary = "Create a new project")
    public ResponseEntity<AdelchanovDiasProjectDTO> createProject(
            @Valid @RequestBody AdelchanovDiasProjectDTO dto,
            Authentication authentication) {
        AdelchanovDiasProjectDTO created = projectService.createProject(dto, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a project")
    public ResponseEntity<AdelchanovDiasProjectDTO> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody AdelchanovDiasProjectDTO dto) {
        return ResponseEntity.ok(projectService.updateProject(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a project")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}
