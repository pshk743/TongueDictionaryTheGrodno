package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.entity.Tag;
import com.autopay.tonguedictionarythegrodno.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TagController {
    private final TagRepository tagRepository;

    @GetMapping
    public ResponseEntity<List<Tag>> getAllTags() {
        return ResponseEntity.ok(tagRepository.findAll());
    }

    @GetMapping("/language/{languageId}")
    public ResponseEntity<List<Tag>> getTagsByLanguage(@PathVariable Integer languageId) {
        return ResponseEntity.ok(tagRepository.findByLanguageId(languageId));
    }

    @PostMapping
    public ResponseEntity<Tag> createTag(@RequestBody Tag tag) {
        return ResponseEntity.ok(tagRepository.save(tag));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Integer id) {
        tagRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
