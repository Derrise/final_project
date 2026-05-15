package org.example.final1.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdelchanovDiasTagDTO {
    private Long id;

    @NotBlank(message = "Tag name is required")
    private String name;

    private String color;
}
