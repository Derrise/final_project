package org.example.final1.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasFileDTO;
import org.example.final1.Entity.AdelchanovDiasFileAttachment;
import org.example.final1.Service.AdelchanovDiasFileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "File upload and download endpoints")
public class AdelchanovDiasFileController {

    private final AdelchanovDiasFileService fileService;

    @PostMapping("/upload")
    @Operation(summary = "Upload a file to a task")
    public ResponseEntity<AdelchanovDiasFileDTO> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("taskId") Long taskId,
            Authentication authentication) {
        AdelchanovDiasFileDTO uploaded = fileService.uploadFile(file, taskId, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(uploaded);
    }

    @GetMapping("/download/{fileId}")
    @Operation(summary = "Download a file by ID")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) {
        Resource resource = fileService.downloadFile(fileId);
        AdelchanovDiasFileAttachment attachment = fileService.getFileEntity(fileId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(attachment.getContentType() != null
                        ? attachment.getContentType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + attachment.getFileName() + "\"")
                .body(resource);
    }

    @GetMapping("/task/{taskId}")
    @Operation(summary = "Get all files for a task")
    public ResponseEntity<List<AdelchanovDiasFileDTO>> getFilesByTask(@PathVariable Long taskId) {
        return ResponseEntity.ok(fileService.getFilesByTask(taskId));
    }

    @DeleteMapping("/{fileId}")
    @Operation(summary = "Delete a file")
    public ResponseEntity<Void> deleteFile(@PathVariable Long fileId) {
        fileService.deleteFile(fileId);
        return ResponseEntity.noContent().build();
    }
}
