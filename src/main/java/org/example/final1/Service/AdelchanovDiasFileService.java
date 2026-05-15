package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasFileDTO;
import org.example.final1.Entity.AdelchanovDiasFileAttachment;
import org.example.final1.Entity.AdelchanovDiasTask;
import org.example.final1.Entity.AdelchanovDiasUser;
import org.example.final1.Exception.AdelchanovDiasFileStorageException;
import org.example.final1.Exception.AdelchanovDiasResourceNotFoundException;
import org.example.final1.Repository.AdelchanovDiasFileAttachmentRepository;
import org.example.final1.Repository.AdelchanovDiasTaskRepository;
import org.example.final1.Repository.AdelchanovDiasUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasFileService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasFileService.class);

    private final AdelchanovDiasFileAttachmentRepository fileRepository;
    private final AdelchanovDiasTaskRepository taskRepository;
    private final AdelchanovDiasUserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new AdelchanovDiasFileStorageException("Could not create upload directory", e);
        }
    }

    public AdelchanovDiasFileDTO uploadFile(MultipartFile file, Long taskId, String username) {
        AdelchanovDiasTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Task not found with id: " + taskId));

        AdelchanovDiasUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found: " + username));

        String originalFileName = file.getOriginalFilename();
        String storedFileName = UUID.randomUUID().toString() + "_" + originalFileName;

        try {
            Path targetLocation = uploadPath.resolve(storedFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new AdelchanovDiasFileStorageException("Could not store file: " + originalFileName, e);
        }

        AdelchanovDiasFileAttachment attachment = AdelchanovDiasFileAttachment.builder()
                .fileName(originalFileName)
                .filePath(storedFileName)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .task(task)
                .uploadedBy(user)
                .build();

        AdelchanovDiasFileAttachment saved = fileRepository.save(attachment);
        logger.info("File uploaded: {} for task: {} by user: {}", originalFileName, taskId, username);
        return mapToDTO(saved);
    }

    public Resource downloadFile(Long fileId) {
        AdelchanovDiasFileAttachment attachment = fileRepository.findById(fileId)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("File not found with id: " + fileId));

        try {
            Path filePath = uploadPath.resolve(attachment.getFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new AdelchanovDiasResourceNotFoundException("File not found on disk: " + attachment.getFileName());
            }
        } catch (MalformedURLException e) {
            throw new AdelchanovDiasFileStorageException("File not found: " + attachment.getFileName(), e);
        }
    }

    public AdelchanovDiasFileAttachment getFileEntity(Long fileId) {
        return fileRepository.findById(fileId)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("File not found with id: " + fileId));
    }

    public List<AdelchanovDiasFileDTO> getFilesByTask(Long taskId) {
        return fileRepository.findByTaskId(taskId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public void deleteFile(Long fileId) {
        AdelchanovDiasFileAttachment attachment = fileRepository.findById(fileId)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("File not found with id: " + fileId));

        try {
            Path filePath = uploadPath.resolve(attachment.getFilePath()).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            logger.error("Could not delete file from disk: {}", attachment.getFilePath());
        }

        fileRepository.delete(attachment);
        logger.info("File deleted: {}", attachment.getFileName());
    }

    private AdelchanovDiasFileDTO mapToDTO(AdelchanovDiasFileAttachment attachment) {
        return AdelchanovDiasFileDTO.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .contentType(attachment.getContentType())
                .fileSize(attachment.getFileSize())
                .taskId(attachment.getTask().getId())
                .uploadedByUsername(attachment.getUploadedBy() != null ? attachment.getUploadedBy().getUsername() : null)
                .uploadedAt(attachment.getUploadedAt())
                .build();
    }
}
