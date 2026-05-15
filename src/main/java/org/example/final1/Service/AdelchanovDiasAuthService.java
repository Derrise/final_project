package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasAuthRequest;
import org.example.final1.DTO.AdelchanovDiasAuthResponse;
import org.example.final1.DTO.AdelchanovDiasRegisterRequest;
import org.example.final1.Entity.AdelchanovDiasUser;
import org.example.final1.Exception.AdelchanovDiasDuplicateResourceException;
import org.example.final1.Repository.AdelchanovDiasUserRepository;
import org.example.final1.Security.AdelchanovDiasJwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasAuthService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasAuthService.class);

    private final AdelchanovDiasUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdelchanovDiasJwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AdelchanovDiasAuthResponse register(AdelchanovDiasRegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AdelchanovDiasDuplicateResourceException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AdelchanovDiasDuplicateResourceException("Email already exists: " + request.getEmail());
        }

        AdelchanovDiasUser user = AdelchanovDiasUser.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .build();

        userRepository.save(user);
        logger.info("User registered successfully: {}", user.getUsername());

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        return AdelchanovDiasAuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }

    public AdelchanovDiasAuthResponse login(AdelchanovDiasAuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        AdelchanovDiasUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        logger.info("User logged in: {}", user.getUsername());

        return AdelchanovDiasAuthResponse.builder()
                .token(token)
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }
}
