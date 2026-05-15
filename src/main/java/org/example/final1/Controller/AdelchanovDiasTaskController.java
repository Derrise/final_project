package org.example.final1.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasPageResponse;
import org.example.final1.DTO.AdelchanovDiasTaskDTO;
import org.example.final1.Service.AdelchanovDiasTaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management with pagination, sorting, filtering")
public class AdelchanovDiasTaskController {

    private final AdelchanovDiasTaskService taskService;

    @GetMapping
    @Operation(summary = "Get tasks with pagination, sorting, filtering and search")
    public ResponseEntity<AdelchanovDiasPageResponse<AdelchanovDiasTaskDTO>> getTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        AdelchanovDiasPageResponse<AdelchanovDiasTaskDTO> response =
                taskService.getTasks(status, priority, projectId, assigneeId, search, page, size, sortBy, sortDir);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<AdelchanovDiasTaskDTO> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<AdelchanovDiasTaskDTO> createTask(@Valid @RequestBody AdelchanovDiasTaskDTO dto) {
        AdelchanovDiasTaskDTO created = taskService.createTask(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public ResponseEntity<AdelchanovDiasTaskDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody AdelchanovDiasTaskDTO dto) {
        return ResponseEntity.ok(taskService.updateTask(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
