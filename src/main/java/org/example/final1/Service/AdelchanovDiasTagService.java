package org.example.final1.Service;

import lombok.RequiredArgsConstructor;
import org.example.final1.DTO.AdelchanovDiasTagDTO;
import org.example.final1.Entity.AdelchanovDiasTag;
import org.example.final1.Exception.AdelchanovDiasDuplicateResourceException;
import org.example.final1.Exception.AdelchanovDiasResourceNotFoundException;
import org.example.final1.Repository.AdelchanovDiasTagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdelchanovDiasTagService {

    private static final Logger logger = LoggerFactory.getLogger(AdelchanovDiasTagService.class);

    private final AdelchanovDiasTagRepository tagRepository;

    public List<AdelchanovDiasTagDTO> getAllTags() {
        return tagRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public AdelchanovDiasTagDTO getTagById(Long id) {
        AdelchanovDiasTag tag = tagRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Tag not found with id: " + id));
        return mapToDTO(tag);
    }

    public AdelchanovDiasTagDTO createTag(AdelchanovDiasTagDTO dto) {
        if (tagRepository.existsByName(dto.getName())) {
            throw new AdelchanovDiasDuplicateResourceException("Tag already exists: " + dto.getName());
        }

        AdelchanovDiasTag tag = AdelchanovDiasTag.builder()
                .name(dto.getName())
                .color(dto.getColor())
                .build();

        AdelchanovDiasTag saved = tagRepository.save(tag);
        logger.info("Tag created: {}", saved.getName());
        return mapToDTO(saved);
    }

    public AdelchanovDiasTagDTO updateTag(Long id, AdelchanovDiasTagDTO dto) {
        AdelchanovDiasTag tag = tagRepository.findById(id)
                .orElseThrow(() -> new AdelchanovDiasResourceNotFoundException("Tag not found with id: " + id));

        tag.setName(dto.getName());
        tag.setColor(dto.getColor());

        AdelchanovDiasTag saved = tagRepository.save(tag);
        logger.info("Tag updated: {}", saved.getId());
        return mapToDTO(saved);
    }

    public void deleteTag(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new AdelchanovDiasResourceNotFoundException("Tag not found with id: " + id);
        }
        tagRepository.deleteById(id);
        logger.info("Tag deleted with id: {}", id);
    }

    private AdelchanovDiasTagDTO mapToDTO(AdelchanovDiasTag tag) {
        return AdelchanovDiasTagDTO.builder()
                .id(tag.getId())
                .name(tag.getName())
                .color(tag.getColor())
                .build();
    }
}
