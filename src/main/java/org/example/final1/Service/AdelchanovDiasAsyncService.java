package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.Entity.AdelchanovDiasTask;
import org.example.final1.Repository.AdelchanovDiasTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasAsyncService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasAsyncService.class);

    private final AdelchanovDiasTaskRepository taskRepository;

    @Async("asyncExecutor")
    public CompletableFuture<Map<String, Long>> generateTaskStatisticsAsync() {
        logger.info("Async: Generating task statistics on thread: {}", Thread.currentThread().getName());

        try {
            // Simulate heavy computation
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        List<AdelchanovDiasTask> allTasks = taskRepository.findAll();

        Map<String, Long> stats = new HashMap<>();
        stats.put("total", (long) allTasks.size());
        stats.put("todo", allTasks.stream().filter(t -> "TODO".equals(t.getStatus())).count());
        stats.put("in_progress", allTasks.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count());
        stats.put("done", allTasks.stream().filter(t -> "DONE".equals(t.getStatus())).count());
        stats.put("high_priority", allTasks.stream().filter(t -> "HIGH".equals(t.getPriority())).count());

        logger.info("Async: Task statistics generated successfully");
        return CompletableFuture.completedFuture(stats);
    }

    @Async("asyncExecutor")
    public CompletableFuture<List<String>> generateProjectReportAsync() {
        logger.info("Async: Generating project report on thread: {}", Thread.currentThread().getName());

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        List<AdelchanovDiasTask> allTasks = taskRepository.findAll();

        Map<String, List<AdelchanovDiasTask>> tasksByProject = allTasks.stream()
                .collect(Collectors.groupingBy(t -> t.getProject().getName()));

        List<String> report = tasksByProject.entrySet().stream()
                .map(entry -> String.format("Project '%s': %d tasks (%d done)",
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().filter(t -> "DONE".equals(t.getStatus())).count()))
                .collect(Collectors.toList());

        logger.info("Async: Project report generated successfully");
        return CompletableFuture.completedFuture(report);
    }

    @Async("asyncExecutor")
    public CompletableFuture<Map<String, Object>> generateUserActivityReportAsync() {
        logger.info("Async: Generating user activity report on thread: {}", Thread.currentThread().getName());

        try {
            Thread.sleep(2500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        List<AdelchanovDiasTask> allTasks = taskRepository.findAll();

        Map<String, Long> tasksByAssignee = allTasks.stream()
                .filter(t -> t.getAssignee() != null)
                .collect(Collectors.groupingBy(t -> t.getAssignee().getUsername(), Collectors.counting()));

        Map<String, Object> report = new HashMap<>();
        report.put("tasksByAssignee", tasksByAssignee);
        report.put("unassignedTasks", allTasks.stream().filter(t -> t.getAssignee() == null).count());
        report.put("generatedAt", java.time.LocalDateTime.now().toString());

        logger.info("Async: User activity report generated successfully");
        return CompletableFuture.completedFuture(report);
    }
}
