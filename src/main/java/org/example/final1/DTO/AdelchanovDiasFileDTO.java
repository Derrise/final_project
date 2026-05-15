package org.example.final1.DTO;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdelchanovDiasFileDTO {
    private Long id;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private Long taskId;
    private String uploadedByUsername;
    private LocalDateTime uploadedAt;
}
