package org.example.final1.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.final1.Service.AdelchanovDiasAsyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports (Async)", description = "Asynchronous report generation endpoints")
public class AdelchanovDiasAsyncController {

    private final AdelchanovDiasAsyncService asyncService;

    @GetMapping("/task-statistics")
    @Operation(summary = "Generate task statistics asynchronously")
    public CompletableFuture<ResponseEntity<Map<String, Long>>> getTaskStatistics() {
        return asyncService.generateTaskStatisticsAsync()
                .thenApply(ResponseEntity::ok);
    }

    @GetMapping("/project-report")
    @Operation(summary = "Generate project report asynchronously")
    public CompletableFuture<ResponseEntity<List<String>>> getProjectReport() {
        return asyncService.generateProjectReportAsync()
                .thenApply(ResponseEntity::ok);
    }

    @GetMapping("/user-activity")
    @Operation(summary = "Generate user activity report asynchronously")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> getUserActivityReport() {
        return asyncService.generateUserActivityReportAsync()
                .thenApply(ResponseEntity::ok);
    }
}
