package org.example.final1.DTO;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdelchanovDiasAuthResponse {
    private String token;
    private String username;
    private String role;
}
