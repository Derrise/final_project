package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasProjectDTO;
import org.example.final1.Entity.AdelchanovDiasProject;
import org.example.final1.Entity.AdelchanovDiasUser;
import org.example.final1.Exception.AdelchanovDiasResourceNotFoundException;
import org.example.final1.Repository.AdelchanovDiasProjectRepository;
import org.example.final1.Repository.AdelchanovDiasUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasProjectService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasProjectService.class);

    private final AdelchanovDiasProjectRepository projectRepository;
    private final AdelchanovDiasUserRepository userRepository;

    public List<AdelchanovDiasProjectDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public AdelchanovDiasProjectDTO getProjectById(Long id) {
        AdelchanovDiasProject project = projectRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Project not found with id: " + id));
        return mapToDTO(project);
    }

    public List<AdelchanovDiasProjectDTO> getProjectsByOwner(String username) {
        AdelchanovDiasUser owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found: " + username));
        return projectRepository.findByOwnerId(owner.getId()).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public AdelchanovDiasProjectDTO createProject(AdelchanovDiasProjectDTO dto, String username) {
        AdelchanovDiasUser owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("User not found: " + username));

        AdelchanovDiasProject project = AdelchanovDiasProject.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .owner(owner)
                .build();

        AdelchanovDiasProject saved = projectRepository.save(project);
        logger.info("Project created: {} by user: {}", saved.getName(), username);
        return mapToDTO(saved);
    }

    public AdelchanovDiasProjectDTO updateProject(Long id, AdelchanovDiasProjectDTO dto) {
        AdelchanovDiasProject project = projectRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Project not found with id: " + id));

        project.setName(dto.getName());
        project.setDescription(dto.getDescription());

        AdelchanovDiasProject saved = projectRepository.save(project);
        logger.info("Project updated: {}", saved.getId());
        return mapToDTO(saved);
    }

    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new AdelchanovDiasResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
        logger.info("Project deleted with id: {}", id);
    }

    private AdelchanovDiasProjectDTO mapToDTO(AdelchanovDiasProject project) {
        return AdelchanovDiasProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .ownerId(project.getOwner().getId())
                .ownerUsername(project.getOwner().getUsername())
                .createdAt(project.getCreatedAt())
                .build();
    }
}
