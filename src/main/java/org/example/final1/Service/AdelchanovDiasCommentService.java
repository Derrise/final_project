package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasCommentDTO;
import org.example.final1.Entity.AdelchanovDiasComment;
import org.example.final1.Entity.AdelchanovDiasTask;
import org.example.final1.Entity.AdelchanovDiasUser;
import org.example.final1.Exception.AdelchanovDiasResourceNotFoundException;
import org.example.final1.Repository.AdelchanovDiasCommentRepository;
import org.example.final1.Repository.AdelchanovDiasTaskRepository;
import org.example.final1.Repository.AdelchanovDiasUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasCommentService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasCommentService.class);

    private final AdelchanovDiasCommentRepository commentRepository;
    private final AdelchanovDiasTaskRepository taskRepository;
    private final AdelchanovDiasUserRepository userRepository;

    public List<AdelchanovDiasCommentDTO> getCommentsByTask(Long taskId) {
        return commentRepository.findByTaskIdOrderByCreatedAtDesc(taskId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public AdelchanovDiasCommentDTO createComment(AdelchanovDiasCommentDTO dto, String username) {
        AdelchanovDiasTask task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Task not found with id: " + dto.getTaskId()));

        AdelchanovDiasUser author = userRepository.findByUsername(username)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found: " + username));

        AdelchanovDiasComment comment = AdelchanovDiasComment.builder()
                .content(dto.getContent())
                .task(task)
                .author(author)
                .build();

        AdelchanovDiasComment saved = commentRepository.save(comment);
        logger.info("Comment created on task {} by user {}", task.getId(), username);
        return mapToDTO(saved);
    }

    public AdelchanovDiasCommentDTO updateComment(Long id, AdelchanovDiasCommentDTO dto) {
        AdelchanovDiasComment comment = commentRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Comment not found with id: " + id));

        comment.setContent(dto.getContent());
        AdelchanovDiasComment saved = commentRepository.save(comment);
        logger.info("Comment updated: {}", saved.getId());
        return mapToDTO(saved);
    }

    public void deleteComment(Long id) {
        if (!commentRepository.existsById(id)) {
            throw new AdelchanovDiasResourceNotFoundException("Comment not found with id: " + id);
        }
        commentRepository.deleteById(id);
        logger.info("Comment deleted with id: {}", id);
    }

    private AdelchanovDiasCommentDTO mapToDTO(AdelchanovDiasComment comment) {
        return AdelchanovDiasCommentDTO.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .taskId(comment.getTask().getId())
                .authorId(comment.getAuthor().getId())
                .authorUsername(comment.getAuthor().getUsername())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
