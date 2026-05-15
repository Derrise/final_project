package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasPageResponse;
import org.example.final1.DTO.AdelchanovDiasTaskDTO;
import org.example.final1.Entity.*;
import org.example.final1.Exception.AdelchanovDiasResourceNotFoundException;
import org.example.final1.Repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasTaskService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasTaskService.class);

    private final AdelchanovDiasTaskRepository taskRepository;
    private final AdelchanovDiasProjectRepository projectRepository;
    private final AdelchanovDiasUserRepository userRepository;
    private final AdelchanovDiasTagRepository tagRepository;

    public AdelchanovDiasPageResponse<AdelchanovDiasTaskDTO> getTasks(
            String status, String priority, Long projectId, Long assigneeId,
            String search, int page, int size, String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<AdelchanovDiasTask> taskPage = taskRepository.findWithFilters(
                status, priority, projectId, assigneeId, search, pageable);

        var content = taskPage.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return AdelchanovDiasPageResponse.<AdelchanovDiasTaskDTO>builder()
                .content(content)
                .page(taskPage.getNumber())
                .size(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .last(taskPage.isLast())
                .build();
    }

    public AdelchanovDiasTaskDTO getTaskById(Long id) {
        AdelchanovDiasTask task = taskRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Task not found with id: " + id));
        return mapToDTO(task);
    }

    public AdelchanovDiasTaskDTO createTask(AdelchanovDiasTaskDTO dto) {
        AdelchanovDiasProject project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Project not found with id: " + dto.getProjectId()));

        AdelchanovDiasTask task = AdelchanovDiasTask.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .priority(dto.getPriority())
                .dueDate(dto.getDueDate())
                .project(project)
                .build();

        if (dto.getAssigneeId() != null) {
            AdelchanovDiasUser assignee = userRepository.findById(dto.getAssigneeId())
                    .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found with id: " + dto.getAssigneeId()));
            task.setAssignee(assignee);
        }

        if (dto.getTagNames() != null && !dto.getTagNames().isEmpty()) {
            Set<AdelchanovDiasTag> tags = new HashSet<>();
            for (String tagName : dto.getTagNames()) {
                AdelchanovDiasTag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> tagRepository.save(AdelchanovDiasTag.builder().name(tagName).build()));
                tags.add(tag);
            }
            task.setTags(tags);
        }

        AdelchanovDiasTask saved = taskRepository.save(task);
        logger.info("Task created: {} in project: {}", saved.getTitle(), project.getName());
        return mapToDTO(saved);
    }

    public AdelchanovDiasTaskDTO updateTask(Long id, AdelchanovDiasTaskDTO dto) {
        AdelchanovDiasTask task = taskRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Task not found with id: " + id));

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());

        if (dto.getAssigneeId() != null) {
            AdelchanovDiasUser assignee = userRepository.findById(dto.getAssigneeId())
                    .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found with id: " + dto.getAssigneeId()));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        if (dto.getTagNames() != null) {
            Set<AdelchanovDiasTag> tags = new HashSet<>();
            for (String tagName : dto.getTagNames()) {
                AdelchanovDiasTag tag = tagRepository.findByName(tagName)
                        .orElseGet(() -> tagRepository.save(AdelchanovDiasTag.builder().name(tagName).build()));
                tags.add(tag);
            }
            task.setTags(tags);
        }

        AdelchanovDiasTask saved = taskRepository.save(task);
        logger.info("Task updated: {}", saved.getId());
        return mapToDTO(saved);
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new AdelchanovDiasResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
        logger.info("Task deleted with id: {}", id);
    }

    private AdelchanovDiasTaskDTO mapToDTO(AdelchanovDiasTask task) {
        return AdelchanovDiasTaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .assigneeUsername(task.getAssignee() != null ? task.getAssignee().getUsername() : null)
                .tagNames(task.getTags() != null
                        ? task.getTags().stream().map(AdelchanovDiasTag::getName).collect(Collectors.toSet())
                        : null)
                .createdAt(task.getCreatedAt())
                .build();
    }
}
