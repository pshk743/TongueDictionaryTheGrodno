package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.entity.SectionType;
import com.autopay.tonguedictionarythegrodno.repository.SectionTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/section-types")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SectionTypeController {
    private final SectionTypeRepository sectionTypeRepository;

    @GetMapping
    public ResponseEntity<List<SectionType>> getSectionTypes(@RequestParam Integer languageId) {
        return ResponseEntity.ok(sectionTypeRepository.findByLanguageId(languageId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<SectionType>> getAllSectionTypes() {
        return ResponseEntity.ok(sectionTypeRepository.findAll());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSectionType(@PathVariable Integer id) {
        sectionTypeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
