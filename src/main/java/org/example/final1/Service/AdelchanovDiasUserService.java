package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasUserDTO;
import org.example.final1.Entity.AdelchanovDiasUser;
import org.example.final1.Exception.AdelchanovDiasResourceNotFoundException;
import org.example.final1.Repository.AdelchanovDiasUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasUserService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasUserService.class);

    private final AdelchanovDiasUserRepository userRepository;

    public List<AdelchanovDiasUserDTO> getAllUsers() {
        logger.debug("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public AdelchanovDiasUserDTO getUserById(Long id) {
        AdelchanovDiasUser user = userRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found with id: " + id));
        return mapToDTO(user);
    }

    public AdelchanovDiasUserDTO getUserByUsername(String username) {
        AdelchanovDiasUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found: " + username));
        return mapToDTO(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new AdelchanovDiasResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        logger.info("User deleted with id: {}", id);
    }

    public AdelchanovDiasUser getEntityByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found: " + username));
    }

    private AdelchanovDiasUserDTO mapToDTO(AdelchanovDiasUser user) {
        return AdelchanovDiasUserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
