package org.example.final1.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdelchanovDiasProjectDTO {
    private Long id;

    @NotBlank(message = "Project name is required")
    private String name;

    private String description;
    private Long ownerId;
    private String ownerUsername;
    private LocalDateTime createdAt;
}
