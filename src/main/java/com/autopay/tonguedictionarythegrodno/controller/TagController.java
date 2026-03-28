package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.dto.TagDTO;
import com.autopay.tonguedictionarythegrodno.entity.Language;
import com.autopay.tonguedictionarythegrodno.entity.Tag;
import com.autopay.tonguedictionarythegrodno.repository.LanguageRepository;
import com.autopay.tonguedictionarythegrodno.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TagController {

    private final TagRepository tagRepository;
    private final LanguageRepository languageRepository;

    @GetMapping
    public ResponseEntity<List<TagDTO>> getAllTags() {
        return ResponseEntity.ok(
                tagRepository.findAll().stream()
                        .map(t -> new TagDTO(t.getId(), t.getName()))
                        .collect(Collectors.toList())
        );
    }

    @GetMapping("/language/{languageId}")
    public ResponseEntity<List<TagDTO>> getTagsByLanguage(@PathVariable Integer languageId) {
        return ResponseEntity.ok(
                tagRepository.findByLanguageId(languageId).stream()
                        .map(t -> new TagDTO(t.getId(), t.getName()))
                        .collect(Collectors.toList())
        );
    }

    @PostMapping
    public ResponseEntity<TagDTO> createTag(@RequestBody TagDTO dto) {
        // Язык по умолчанию — русский (id=1), если не указан
        Language language = languageRepository.findById(1)
                .orElseThrow(() -> new RuntimeException("Default language not found"));

        Tag tag = new Tag();
        tag.setName(dto.getName());
        tag.setLanguage(language);

        Tag saved = tagRepository.save(tag);
        return ResponseEntity.ok(new TagDTO(saved.getId(), saved.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Integer id) {
        tagRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
